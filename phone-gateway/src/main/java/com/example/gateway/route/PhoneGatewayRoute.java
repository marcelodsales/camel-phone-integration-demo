package com.example.gateway.route;

import com.example.gateway.aggregation.PhoneDataAggregationStrategy;
import com.example.gateway.model.ExternalPhoneOwner;
import com.example.gateway.model.PhoneUsageResponse;
import com.example.gateway.service.CurrentYearDateRangeEnricher;
import com.example.gateway.service.PhoneCallTransformer;
import com.example.gateway.service.PhoneOwnerTransformer;
import com.example.gateway.soap.PhoneChargeRequestBuilder;
import com.example.gateway.soap.PhoneChargeResponseParser;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.apache.camel.model.rest.RestBindingMode;

public class PhoneGatewayRoute extends RouteBuilder {

    private final PhoneDataAggregationStrategy aggregationStrategy = new PhoneDataAggregationStrategy();

    private final PhoneChargeRequestBuilder requestBuilder = new PhoneChargeRequestBuilder();

    private final PhoneChargeResponseParser responseParser = new PhoneChargeResponseParser();

    private final CurrentYearDateRangeEnricher dateRangeEnricher = new CurrentYearDateRangeEnricher();

    private final PhoneOwnerTransformer ownerTransformer = new PhoneOwnerTransformer();

    private final PhoneCallTransformer callTransformer = new PhoneCallTransformer();

    @Override
    public void configure() {
        restConfiguration()
                .component("platform-http")
                .bindingMode(RestBindingMode.json)
                .apiContextPath("/camel-openapi")
                .apiProperty("api.title", "Phone Gateway API")
                .apiProperty("api.version", "1.0.0")
                .apiProperty("api.description", "Service gateway for phone usage aggregation")
                .apiProperty("host", "localhost:8093")
                .apiProperty("schemes", "http");

        rest("/phone-usage")
                .description("Phone usage aggregation API")
                .produces("application/json")
                .get("/{phoneNumber}")
                .description("Get phone usage summary for a phone number")
                .param()
                    .name("phoneNumber")
                    .type(org.apache.camel.model.rest.RestParamType.path)
                    .dataType("string")
                    .description("Phone number in E.164 format")
                .endParam()
                .param()
                    .name("from")
                    .type(org.apache.camel.model.rest.RestParamType.query)
                    .dataType("string")
                    .description("Start datetime in ISO-8601 format")
                    .required(false)
                .endParam()
                .param()
                    .name("to")
                    .type(org.apache.camel.model.rest.RestParamType.query)
                    .dataType("string")
                    .description("End datetime in ISO-8601 format")
                    .required(false)
                .endParam()
                .outType(PhoneUsageResponse.class)
                .to("direct:phone-data");

        from("direct:phone-data")
                .routeId("phone-data-orchestration")
                .setHeader("phoneNumber", header("phoneNumber"))
                .process(dateRangeEnricher::enrich)
                .multicast(aggregationStrategy)
                .parallelProcessing()
                .to("direct:fetch-phone-owner", "direct:fetch-phone-charges")
                .end();

        from("direct:fetch-phone-owner")
                .routeId("phone-owner-call")
                .setHeader(Exchange.HTTP_METHOD, constant("GET"))
                .removeHeader(Exchange.HTTP_URI)
                .removeHeader(Exchange.HTTP_PATH)
                .toD("{{phone.owner.url}}/${header.phoneNumber}")
                .unmarshal()
                .json(JsonLibrary.Jackson, ExternalPhoneOwner.class)
                .process(ownerTransformer::transform);

        from("direct:fetch-phone-charges")
                .routeId("phone-charges-call")
                .process(requestBuilder::build)
                .log("SOAP request XML: ${body}")
                .removeHeader(Exchange.HTTP_URI)
                .removeHeader(Exchange.HTTP_PATH)
                .toD("{{phone.charge.url}}")
                .log("SOAP response XML: ${body}")
                .process(exchange -> {
                    String xml = exchange.getMessage().getBody(String.class);
                    exchange.getMessage().setBody(responseParser.parse(xml));
                })
                .process(callTransformer::transform);
    }
}



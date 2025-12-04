package com.example.gateway.soap;

import jakarta.enterprise.context.ApplicationScoped;
import org.apache.camel.Exchange;
import org.jboss.logging.Logger;

@ApplicationScoped
public class PhoneChargeRequestBuilder {

    private static final Logger LOG = Logger.getLogger(PhoneChargeRequestBuilder.class);

    public void build(Exchange exchange) {
        String phoneNumber = exchange.getMessage().getHeader("phoneNumber", String.class);
        String from = exchange.getMessage().getHeader("from", String.class);
        String to = exchange.getMessage().getHeader("to", String.class);
        LOG.infof("Building SOAP request for phoneNumber=%s, from=%s, to=%s", phoneNumber, from, to);
        
        StringBuilder xml = new StringBuilder();
        xml.append("<soap:Envelope xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\"");
        xml.append(" xmlns:ns=\"http://example.com/phone-charge\">");
        xml.append("<soap:Body><ns:getPhoneCharges><request>");
        xml.append("<phoneNumber>").append(phoneNumber != null ? phoneNumber : "").append("</phoneNumber>");
        if (from != null && !from.isEmpty()) {
            xml.append("<from>").append(from).append("</from>");
        }
        if (to != null && !to.isEmpty()) {
            xml.append("<to>").append(to).append("</to>");
        }
        xml.append("</request></ns:getPhoneCharges></soap:Body></soap:Envelope>");
        
        exchange.getMessage().setHeader(Exchange.HTTP_METHOD, "POST");
        exchange.getMessage().setHeader(Exchange.CONTENT_TYPE, "text/xml;charset=UTF-8");
        exchange.getMessage().setBody(xml.toString());
    }
}



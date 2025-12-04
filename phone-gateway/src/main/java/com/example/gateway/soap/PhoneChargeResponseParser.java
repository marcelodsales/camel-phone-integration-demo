package com.example.gateway.soap;

import java.io.StringReader;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.xml.parsers.DocumentBuilderFactory;

import com.example.gateway.model.PhoneCallDetails;
import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

@ApplicationScoped
public class PhoneChargeResponseParser {

    private static final Logger LOG = Logger.getLogger(PhoneChargeResponseParser.class);

    public List<PhoneCallDetails> parse(String xml) {
        try {
            LOG.infof("Parsing SOAP response XML (length: %d)", xml != null ? xml.length() : 0);
            if (xml == null || xml.trim().isEmpty()) {
                LOG.warn("Empty XML received");
                return new ArrayList<>();
            }
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            Document document = factory.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
            NodeList nodes = document.getElementsByTagNameNS("*", "return");
            LOG.infof("Found %d return elements in SOAP response", nodes.getLength());
            List<PhoneCallDetails> result = new ArrayList<>();
            for (int i = 0; i < nodes.getLength(); i++) {
                Node node = nodes.item(i);
                if (node instanceof Element element) {
                    PhoneCallDetails details = new PhoneCallDetails();
                    String idText = childText(element, "id");
                    if (idText != null && !idText.isBlank()) {
                        details.id = Long.parseLong(idText);
                    }
                    details.phoneNumber = childText(element, "phoneNumber");
                    details.startTime = childText(element, "startTime");
                    String durationText = childText(element, "durationSeconds");
                    if (durationText != null && !durationText.isBlank()) {
                        details.durationSeconds = Long.parseLong(durationText);
                    }
                    String costText = childText(element, "cost");
                    if (costText != null && !costText.isBlank()) {
                        details.cost = new BigDecimal(costText);
                    }
                    result.add(details);
                }
            }
            LOG.infof("Successfully parsed %d PhoneCall records", result.size());
            return result;
        } catch (Exception e) {
            LOG.errorf(e, "Error parsing SOAP response");
            return new ArrayList<>();
        }
    }

    private String childText(Element element, String localName) {
        NodeList children = element.getElementsByTagNameNS("*", localName);
        if (children.getLength() == 0) {
            return null;
        }
        Node node = children.item(0);
        String text = node.getTextContent();
        if (text == null) {
            return null;
        }
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        return trimmed;
    }
}



package com.example.phonecharge;

import jakarta.inject.Inject;
import jakarta.jws.WebService;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;
import org.jboss.logging.Logger;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import java.time.format.DateTimeFormatter;

@WebService(
        serviceName = "PhoneChargeService",
        portName = "PhoneChargePort",
        targetNamespace = "http://example.com/phone-charge",
        endpointInterface = "com.example.phonecharge.PhoneChargeService")
public class PhoneChargeServiceImpl implements PhoneChargeService {

    private static final Logger LOG = Logger.getLogger(PhoneChargeServiceImpl.class);

    @Inject
    PhoneCallRepository repository;

    @Override
    @Transactional
    public List<PhoneCall> getPhoneCharges(Object request) {
        LOG.infof("phone-charge-provider received SOAP request: %s", request != null ? request.getClass().getName() : "null");
        if (request == null) {
            return List.of();
        }
        try {
            if (request instanceof Element) {
                Element element = (Element) request;
                String phoneNumber = getTextContent(element, "phoneNumber");
                LOG.infof("phone-charge-provider processing phoneNumber: %s", phoneNumber);
                
                String fromText = getTextContent(element, "from");
                String toText = getTextContent(element, "to");
                
                LocalDateTime fromTime = null;
                LocalDateTime toTime = null;
                
                if (fromText != null && !fromText.isEmpty()) {
                    fromTime = LocalDateTime.parse(fromText, DateTimeFormatter.ISO_DATE_TIME);
                }
                if (toText != null && !toText.isEmpty()) {
                    toTime = LocalDateTime.parse(toText, DateTimeFormatter.ISO_DATE_TIME);
                }
                
                List<PhoneCall> calls;
                if (fromTime == null || toTime == null) {
                    calls = repository.findByPhoneNumber(phoneNumber);
                    LOG.infof("No date filter - found %d calls for %s", calls.size(), phoneNumber);
                } else {
                    final LocalDateTime finalFromTime = fromTime;
                    final LocalDateTime finalToTime = toTime;
                    LOG.infof("Date filter: from=%s to=%s", finalFromTime, finalToTime);
                    List<PhoneCall> allCalls = repository.findByPhoneNumber(phoneNumber);
                    LOG.infof("Total calls before filter: %d", allCalls.size());
                    calls = allCalls.stream()
                            .filter(c -> !c.getStartTime().isBefore(finalFromTime) && !c.getStartTime().isAfter(finalToTime))
                            .collect(Collectors.toList());
                    LOG.infof("Calls after date filter: %d", calls.size());
                }
                LOG.infof("Returning %d calls", calls.size());
                return calls;
            }
            LOG.warnf("Request is not an Element, returning empty list");
            return List.of();
        } catch (Exception e) {
            LOG.errorf(e, "Error processing SOAP request");
            return List.of();
        }
    }
    
    private String getTextContent(Element parent, String tagName) {
        NodeList nodes = parent.getElementsByTagName(tagName);
        if (nodes.getLength() == 0) {
            nodes = parent.getElementsByTagNameNS("*", tagName);
        }
        if (nodes.getLength() > 0) {
            Node node = nodes.item(0);
            String text = node.getTextContent();
            return text != null ? text.trim() : null;
        }
        return null;
    }
}

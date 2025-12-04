package com.example.phonecharge;

import jakarta.inject.Inject;
import jakarta.jws.WebService;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;

@WebService(
        serviceName = "PhoneChargeService",
        portName = "PhoneChargePort",
        targetNamespace = "http://example.com/phone-charge",
        endpointInterface = "com.example.phonecharge.PhoneChargeService")
public class PhoneChargeServiceImpl implements PhoneChargeService {

    @Inject
    PhoneCallRepository repository;

    @Override
    @Transactional
    public List<PhoneCall> getPhoneCharges(PhoneChargeRequest request) {
        LocalDateTime fromTime = request.getFrom() != null
                ? request.getFrom().toGregorianCalendar().toZonedDateTime().withZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime()
                : null;
        LocalDateTime toTime = request.getTo() != null
                ? request.getTo().toGregorianCalendar().toZonedDateTime().withZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime()
                : null;
        String phoneNumber = request.getPhoneNumber();
        if (fromTime == null || toTime == null) {
            return repository.findByPhoneNumber(phoneNumber);
        }
        return repository.findByPhoneNumber(phoneNumber).stream()
                .filter(c -> !c.getStartTime().isBefore(fromTime) && !c.getStartTime().isAfter(toTime))
                .collect(Collectors.toList());
    }
}



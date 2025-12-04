package com.example.phonecharge;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import jakarta.xml.bind.annotation.XmlSeeAlso;
import java.util.List;

@WebService(targetNamespace = "http://example.com/phone-charge", name = "PhoneChargeService")
@XmlSeeAlso({PhoneCall.class, PhoneChargeRequest.class})
public interface PhoneChargeService {

    @WebMethod
    List<PhoneCall> getPhoneCharges(
            @WebParam(name = "request") Object request);
}

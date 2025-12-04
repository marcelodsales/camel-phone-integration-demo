package com.example.phonecharge;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import java.util.List;

@WebService(targetNamespace = "http://example.com/phone-charge", name = "PhoneChargeService")
public interface PhoneChargeService {

    @WebMethod
    List<PhoneCall> getPhoneCharges(
            @WebParam(name = "request") PhoneChargeRequest request);
}



package com.example.phonecharge;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.util.ArrayList;
import java.util.List;

@XmlRootElement(name = "PhoneChargeResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class PhoneChargeResponse {

    @XmlElement(name = "PhoneCall")
    private List<PhoneCall> phoneCalls = new ArrayList<>();

    public List<PhoneCall> getPhoneCalls() {
        return phoneCalls;
    }

    public void setPhoneCalls(List<PhoneCall> phoneCalls) {
        this.phoneCalls = phoneCalls;
    }
}


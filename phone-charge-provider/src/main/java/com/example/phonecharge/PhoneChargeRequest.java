package com.example.phonecharge;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import javax.xml.datatype.XMLGregorianCalendar;

@XmlRootElement(name = "PhoneChargeRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class PhoneChargeRequest {

    @XmlElement(required = true)
    private String phoneNumber;

    @XmlElement(required = false, nillable = true)
    private XMLGregorianCalendar from;

    @XmlElement(required = false, nillable = true)
    private XMLGregorianCalendar to;

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public XMLGregorianCalendar getFrom() {
        return from;
    }

    public void setFrom(XMLGregorianCalendar from) {
        this.from = from;
    }

    public XMLGregorianCalendar getTo() {
        return to;
    }

    public void setTo(XMLGregorianCalendar to) {
        this.to = to;
    }
}



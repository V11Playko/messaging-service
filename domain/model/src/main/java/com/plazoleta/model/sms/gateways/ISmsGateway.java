package com.plazoleta.model.sms.gateways;

public interface ISmsGateway {

    void sendSms(String phone, String message);
}

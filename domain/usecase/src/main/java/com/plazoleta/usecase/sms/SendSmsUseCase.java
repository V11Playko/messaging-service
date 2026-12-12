package com.plazoleta.usecase.sms;

import com.plazoleta.model.exception.InvalidPhoneNumberException;
import com.plazoleta.model.sms.gateways.ISmsGateway;

import java.util.regex.Pattern;

public class SendSmsUseCase {

    private static final String COLOMBIA_PREFIX = "+57";
    private static final Pattern INTERNATIONAL_NUMBER = Pattern.compile("^\\+[1-9]\\d{7,14}$");
    private static final Pattern COLOMBIAN_MOBILE_NUMBER = Pattern.compile("^3\\d{9}$");

    private final ISmsGateway smsGateway;

    public SendSmsUseCase(ISmsGateway smsGateway) {
        this.smsGateway = smsGateway;
    }

    public void sendSms(String phone, String message) {
        smsGateway.sendSms(normalizePhone(phone), message);
    }

    private String normalizePhone(String phone) {
        String cleaned = phone == null ? "" : phone.replaceAll("[\\s-]", "");
        if (INTERNATIONAL_NUMBER.matcher(cleaned).matches()) {
            return cleaned;
        }
        if (COLOMBIAN_MOBILE_NUMBER.matcher(cleaned).matches()) {
            return COLOMBIA_PREFIX + cleaned;
        }
        throw new InvalidPhoneNumberException();
    }
}

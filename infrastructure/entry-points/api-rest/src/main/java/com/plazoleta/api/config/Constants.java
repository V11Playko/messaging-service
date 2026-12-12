package com.plazoleta.api.config;

public class Constants {

    private Constants() {
        throw new IllegalStateException("Utility class");
    }

    public static final String RESPONSE_MESSAGE_KEY = "message";
    public static final String RESPONSE_ERROR_MESSAGE_KEY = "error";
    public static final String SMS_SENT_MESSAGE = "SMS sent successfully";
    public static final String INVALID_PHONE_MESSAGE = "Invalid phone number";
    public static final String SMS_SEND_FAILED_MESSAGE = "SMS could not be sent";
    public static final String UNAUTHORIZED_MESSAGE = "Unauthorized";
    public static final String FORBIDDEN_MESSAGE = "Forbidden";
}

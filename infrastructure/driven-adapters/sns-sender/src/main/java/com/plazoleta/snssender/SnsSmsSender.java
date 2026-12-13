package com.plazoleta.snssender;

import com.plazoleta.model.exception.SmsSendFailedException;
import com.plazoleta.model.sms.gateways.ISmsGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.MessageAttributeValue;
import software.amazon.awssdk.services.sns.model.PublishRequest;

import java.util.HashMap;
import java.util.Map;

@Component
public class SnsSmsSender implements ISmsGateway {

    static final String SMS_TYPE_ATTRIBUTE = "AWS.SNS.SMS.SMSType";
    static final String SENDER_ID_ATTRIBUTE = "AWS.SNS.SMS.SenderID";
    static final String TRANSACTIONAL = "Transactional";

    private final SnsClient snsClient;
    private final String senderId;

    public SnsSmsSender(SnsClient snsClient, @Value("${sms.sender-id:}") String senderId) {
        this.snsClient = snsClient;
        this.senderId = senderId;
    }

    @Override
    public void sendSms(String phone, String message) {
        Map<String, MessageAttributeValue> attributes = new HashMap<>();
        attributes.put(SMS_TYPE_ATTRIBUTE, stringAttribute(TRANSACTIONAL));
        if (senderId != null && !senderId.isBlank()) {
            attributes.put(SENDER_ID_ATTRIBUTE, stringAttribute(senderId));
        }

        PublishRequest request = PublishRequest.builder()
                .phoneNumber(phone)
                .message(message)
                .messageAttributes(attributes)
                .build();
        try {
            snsClient.publish(request);
        } catch (SdkException e) {
            throw new SmsSendFailedException();
        }
    }

    private MessageAttributeValue stringAttribute(String value) {
        return MessageAttributeValue.builder().dataType("String").stringValue(value).build();
    }
}

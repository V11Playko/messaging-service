package com.plazoleta.snssender;

import com.plazoleta.model.exception.SmsSendFailedException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SnsSmsSenderTest {

    @Mock
    private SnsClient snsClient;

    private PublishRequest publishedRequest() {
        ArgumentCaptor<PublishRequest> captor = ArgumentCaptor.forClass(PublishRequest.class);
        verify(snsClient).publish(captor.capture());
        return captor.getValue();
    }

    @Test
    void sendSms_shouldPublishATransactionalMessageToThePhone() {
        new SnsSmsSender(snsClient, "").sendSms("+573001234567", "Your order is ready");

        PublishRequest request = publishedRequest();
        assertEquals("+573001234567", request.phoneNumber());
        assertEquals("Your order is ready", request.message());
        assertEquals("Transactional",
                request.messageAttributes().get("AWS.SNS.SMS.SMSType").stringValue());
    }

    @Test
    void sendSms_shouldNotSendSenderId_whenItIsNotConfigured() {
        new SnsSmsSender(snsClient, "").sendSms("+573001234567", "Your order is ready");

        assertFalse(publishedRequest().messageAttributes().containsKey("AWS.SNS.SMS.SenderID"));
    }

    @Test
    void sendSms_shouldSendSenderId_whenItIsConfigured() {
        new SnsSmsSender(snsClient, "PLAZOLETA11").sendSms("+573001234567", "Your order is ready");

        assertEquals("PLAZOLETA11",
                publishedRequest().messageAttributes().get("AWS.SNS.SMS.SenderID").stringValue());
    }

    @Test
    void sendSms_shouldThrowSmsSendFailedException_whenAwsFails() {
        when(snsClient.publish(any(PublishRequest.class))).thenThrow(SdkClientException.create("boom"));

        SnsSmsSender sender = new SnsSmsSender(snsClient, "");

        assertThrows(SmsSendFailedException.class,
                () -> sender.sendSms("+573001234567", "Your order is ready"));
    }
}

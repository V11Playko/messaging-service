package com.plazoleta.snssender;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.services.sns.SnsClient;

@Configuration
public class SnsConfig {

    // Region and credentials come from the default AWS chain:
    // AWS_REGION, AWS_ACCESS_KEY_ID and AWS_SECRET_ACCESS_KEY environment variables.
    @Bean
    SnsClient snsClient() {
        return SnsClient.create();
    }
}

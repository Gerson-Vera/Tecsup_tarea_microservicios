package com.tecsup.app.micro.enrollment.infrastructure.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Crea los topics si no existen
 */
@Configuration
public class KafkaTopicConfig {

    @Value("${app.kafka.topics.enrollment}")
    private String enrollmentTopic;

    @Value("${app.kafka.topics.payment}")
    private String paymentTopic;

    @Bean
    public NewTopic enrollmentEventsTopic() {
        return TopicBuilder.name(enrollmentTopic)
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic paymentEventsTopic() {
        return TopicBuilder.name(paymentTopic)
                .partitions(1)
                .replicas(1)
                .build();
    }
}

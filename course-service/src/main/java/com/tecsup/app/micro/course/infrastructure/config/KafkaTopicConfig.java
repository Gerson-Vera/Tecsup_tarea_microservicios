package com.tecsup.app.micro.course.infrastructure.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Crea el topic de cursos si no existe
 */
@Configuration
public class KafkaTopicConfig {

    @Value("${app.kafka.topics.course}")
    private String courseTopic;

    @Bean
    public NewTopic courseEventsTopic() {
        return TopicBuilder.name(courseTopic)
                .partitions(1)
                .replicas(1)
                .build();
    }
}

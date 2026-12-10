package com.santeplus.rendezvous_service.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Bean
    public TopicExchange rdvEvents() {
        return new TopicExchange("rdv.events", true, false);
    }
}
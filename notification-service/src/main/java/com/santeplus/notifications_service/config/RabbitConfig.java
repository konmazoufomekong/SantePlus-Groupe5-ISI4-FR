package com.santeplus.notifications_service.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Bean
    public TopicExchange rdvEvents() {
        return new TopicExchange("rdv.events", true, false);
    }

    @Bean
    public DirectExchange rdvEchecs() {
        return new DirectExchange("rdv.echecs", true, false);
    }

    @Bean
    public Queue notificationsQueue() {
        return QueueBuilder.durable("notifications.rdv")
                .withArgument("x-dead-letter-exchange", "rdv.echecs")
                .withArgument("x-dead-letter-routing-key", "notifications.rdv")
                .build();
    }

    @Bean
    public Queue notificationsEchecs() {
        return QueueBuilder.durable("notifications.rdv.dlq").build();
    }

    @Bean
    public Binding liaisonEvenements() {
        return BindingBuilder.bind(notificationsQueue()).to(rdvEvents()).with("rdv.*");
    }

    @Bean
    public Binding liaisonEchecs() {
        return BindingBuilder.bind(notificationsEchecs()).to(rdvEchecs()).with("notifications.rdv");
    }
}
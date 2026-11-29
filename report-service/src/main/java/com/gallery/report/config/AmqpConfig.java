package com.gallery.report.config;

import com.gallery.common.dto.GalleryEvent;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AmqpConfig {

    @Bean
    public MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public TopicExchange galleryExchange() {
        return new TopicExchange(GalleryEvent.EXCHANGE, true, false);
    }

    @Bean
    public Queue reportQueue() {
        return QueueBuilder.durable(GalleryEvent.QUEUE).build();
    }

    @Bean
    public Binding reportBinding(Queue reportQueue, TopicExchange galleryExchange) {
        return BindingBuilder.bind(reportQueue).to(galleryExchange).with("#");
    }
}

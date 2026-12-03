package com.gallery.event;

import com.gallery.common.dto.GalleryEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class EventPublisherTest {

    static class FakeTransactionManager extends AbstractPlatformTransactionManager {
        @Override
        protected Object doGetTransaction() {
            return new Object();
        }

        @Override
        protected void doBegin(Object transaction, TransactionDefinition definition) {
        }

        @Override
        protected void doCommit(DefaultTransactionStatus status) {
        }

        @Override
        protected void doRollback(DefaultTransactionStatus status) {
        }
    }

    @Configuration
    @EnableTransactionManagement
    static class Config {
        @Bean
        PlatformTransactionManager transactionManager() {
            return new FakeTransactionManager();
        }

        @Bean
        RabbitTemplate rabbitTemplate() {
            return mock(RabbitTemplate.class);
        }

        @Bean
        EventPublisher eventPublisher(RabbitTemplate rabbitTemplate) {
            return new EventPublisher(rabbitTemplate);
        }
    }

    private AnnotationConfigApplicationContext ctx;
    private RabbitTemplate rabbit;
    private TransactionTemplate tx;

    @BeforeEach
    void setUp() {
        ctx = new AnnotationConfigApplicationContext(Config.class);
        rabbit = ctx.getBean(RabbitTemplate.class);
        clearInvocations(rabbit);
        tx = new TransactionTemplate(ctx.getBean(PlatformTransactionManager.class));
    }

    @AfterEach
    void tearDown() {
        ctx.close();
    }

    @Test
    void eventIsPublishedAfterCommit() {
        GalleryEvent event = GalleryEvent.of(GalleryEvent.PHOTO_CREATED, "alice", "Sunset");

        tx.executeWithoutResult(status -> {
            ctx.publishEvent(event);
            verifyNoInteractions(rabbit);
        });

        verify(rabbit).convertAndSend(eq(GalleryEvent.EXCHANGE), eq("photo.created"), eq(event));
    }

    @Test
    void nothingIsPublishedOnRollback() {
        GalleryEvent event = GalleryEvent.of(GalleryEvent.PHOTO_CREATED, "alice", "Sunset");

        assertThrows(IllegalStateException.class, () -> tx.executeWithoutResult(status -> {
            ctx.publishEvent(event);
            throw new IllegalStateException("fail");
        }));

        verifyNoInteractions(rabbit);
    }
}

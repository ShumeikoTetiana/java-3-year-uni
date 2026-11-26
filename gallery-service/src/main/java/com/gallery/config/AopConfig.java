package com.gallery.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * Вмикає підтримку аспектів (@Aspect): Spring обгортає біни проксі-об'єктами, які виконують
 * advice до/після виклику методів. Саме через проксі працює AOP (і проблема self-invocation).
 */
@Configuration
@EnableAspectJAutoProxy
public class AopConfig {
}

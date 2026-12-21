package com.hmg.notification.infra.datasource.redis.aop.cache;

import com.hmg.notification.infra.datasource.redis.aop.cache.enumerate.EvictionMode;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RedisCacheable {

  String key() default "";

  Class<?> returnType() default Void.class;

  boolean allEntries() default false;

  EvictionMode eviction() default EvictionMode.DISABLE;

  boolean global() default false;

  boolean readThrough() default false;

  long ttl() default 0;
}

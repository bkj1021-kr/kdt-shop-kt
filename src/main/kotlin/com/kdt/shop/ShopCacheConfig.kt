package com.kdt.shop

import org.springframework.cache.annotation.EnableCaching
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.redis.cache.RedisCacheConfiguration
import org.springframework.data.redis.cache.RedisCacheManager
import org.springframework.data.redis.connection.RedisConnectionFactory
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer
import org.springframework.data.redis.serializer.RedisSerializationContext
import org.springframework.data.redis.serializer.StringRedisSerializer
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator
import tools.jackson.module.kotlin.KotlinModule
import java.time.Duration

// @Configuration이 붙은 클래스는 설정 클래스다. 안의 @Bean 메서드가 반환한 객체를 Spring이 만들어 보관한다.
@Configuration
// @Cacheable·@CacheEvict가 붙은 메서드를 Spring이 대신 호출해 캐시를 읽고 쓰게 한다.
// 이 애너테이션이 없으면 서비스에 캐시 애너테이션이 붙어 있어도 캐시를 사용하지 않는다.
@EnableCaching
class ShopCacheConfig {
    // Redis에 넣을 DTO를 JSON 글자로 바꾸고, 꺼낼 때 다시 DTO로 되돌리는 직렬화기다.
    // 아래 cacheManager()의 매개변수로 이 Bean이 전달된다.
    @Bean
    fun cacheValueSerializer(): GenericJacksonJsonRedisSerializer {
        // JSON에 적힌 타입 이름으로 클래스를 만들기 때문에, 허용할 클래스 이름의 범위를 정한다.
        // com.kdt.shop.은 이 앱의 DTO(PostPageResponse, PostItem), java.util.은 ArrayList 같은 컬렉션이다.
        val typeValidator = BasicPolymorphicTypeValidator.builder()
            .allowIfSubType("com.kdt.shop.")
            .allowIfSubType("java.util.")
            .build()
        return GenericJacksonJsonRedisSerializer.builder()
            // Redis용 JSON 변환기는 HTTP 응답에 쓰는 변환기와 별개의 객체다.
            // customize로 그 변환기의 설정을 꺼내 KotlinModule을 추가하면 data class 생성자에 JSON 값을 넣을 수 있다.
            .customize { builder -> builder.addModule(KotlinModule.Builder().build()) }
            // 저장할 때 JSON에 타입 이름(@class)을 함께 적어, 읽을 때 어떤 클래스로 되돌릴지 알 수 있게 한다.
            // 위 typeValidator가 그 이름이 허용 범위에 있는지 확인한다.
            .enableDefaultTyping(typeValidator)
            // 캐시 대상 메서드가 null을 반환하면 Spring Cache는 NullValue라는 자리표시자를 저장한다.
            // 이 메서드를 켜야 그 NullValue도 JSON으로 저장할 수 있다.
            .enableSpringCacheNullValueSupport()
            .build()
    }

    // Spring Boot가 application.yaml의 spring.data.redis 설정으로 만들어 둔 연결 팩토리를 매개변수로 받는다.
    @Bean
    fun cacheManager(
        connectionFactory: RedisConnectionFactory,
        cacheValueSerializer: GenericJacksonJsonRedisSerializer,
    ): RedisCacheManager {
        // RedisCacheConfiguration은 캐시에 공통으로 적용할 규칙이다.
        // 기본 규칙에서 만료 시간과 값의 저장 형식을 바꾼다.
        val config = RedisCacheConfiguration.defaultCacheConfig()
            // 저장한 항목이 10분 뒤에 사라지게 한다. Duration.ofMinutes(10)은 10분을 나타내는 시간 값이다.
            .entryTtl(Duration.ofMinutes(10))
            // 키는 shopPosts::0-2처럼 문자열로 저장한다.
            // SerializationPair.fromSerializer는 직렬화기 하나를 키용 또는 값용 설정으로 감싼다.
            .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(StringRedisSerializer()))
            // 값은 위에서 만든 JSON 직렬화기로 저장한다.
            .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(cacheValueSerializer))
        // connectionFactory로 Redis에 연결하고, 위 규칙을 모든 캐시 이름의 기본값으로 쓰는 관리자를 만든다.
        return RedisCacheManager.builder(connectionFactory).cacheDefaults(config).build()
    }
}
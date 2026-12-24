package com.kdt.shop.querydsl

import com.querydsl.jpa.impl.JPAQueryFactory
import jakarta.persistence.EntityManager
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class QueryDslConfig {
    // Spring이 관리하는 EntityManager를 사용하도록 쿼리 팩터리를 빈으로 등록한다.
    @Bean
    fun queryFactory(entityManager: EntityManager): JPAQueryFactory = JPAQueryFactory(entityManager)
}

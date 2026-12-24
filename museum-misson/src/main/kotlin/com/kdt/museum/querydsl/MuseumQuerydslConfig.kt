package com.kdt.museum.querydsl

import com.querydsl.jpa.impl.JPAQueryFactory
import jakarta.persistence.EntityManager
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

// 이 모듈의 JPA 설정을 바탕으로 QueryDSL에서 사용할 객체를 Spring 빈으로 등록한다.
@Configuration
class MuseumQuerydslConfig {
    // EntityManager는 JPA가 엔티티를 조회·관리하는 객체다.
    // Spring이 주입한 EntityManager를 전달하여 같은 DB와 트랜잭션을 이용한다.
    @Bean
    fun museumQueryFactory(entityManager: EntityManager): JPAQueryFactory = JPAQueryFactory(entityManager)
}

package com.kdt.shop

import org.springdoc.core.models.GroupedOpenApi
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class ShopOpenApiConfig {
    // Swagger UI 목록에 보일 그룹 v1을 만든다.
    @Bean
    fun shopApi(): GroupedOpenApi =
        GroupedOpenApi.builder()
            .group("v1")
            // /api/v1/** 아래 주소만 이 그룹에 넣는다.
            .pathsToMatch("/api/v1/**")
            .build()
}

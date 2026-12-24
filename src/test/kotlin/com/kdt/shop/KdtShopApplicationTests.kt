package com.kdt.shop

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles

@ActiveProfiles("test")
@SpringBootTest(properties = ["spring.datasource.url=jdbc:h2:mem:kdt-shop-context;MODE=MySQL"])
class KdtShopApplicationTests {
    @Test
    fun contextLoads() {
        // 리포지토리와 QueryDSL 팩터리까지 스프링 빈으로 연결되는지 확인한다.
    }
}

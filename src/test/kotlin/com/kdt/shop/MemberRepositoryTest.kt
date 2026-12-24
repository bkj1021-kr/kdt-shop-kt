package com.kdt.shop

import com.kdt.shop.querydsl.QueryDslConfig
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.context.annotation.Import
import org.springframework.test.context.ActiveProfiles

@ActiveProfiles("test")
@DataJpaTest
@Import(QueryDslConfig::class)
class MemberRepositoryTest {
    @Autowired
    private lateinit var members: MemberRepository

    @Test
    fun saveAssignsId() {
        val saved = members.save(Member(loginId = "shop01", nickname = "판매자"))

        assertNotNull(saved.id)
        assertEquals("shop01", saved.loginId)
    }

    @Test
    fun findsMemberByLoginId() {
        members.save(Member(loginId = "shop01", nickname = "판매자"))

        assertEquals("판매자", members.findByLoginId("shop01")?.nickname)
    }

    @Test
    fun missingLoginIdReturnsNull() {
        assertNull(members.findByLoginId("nobody"))
    }
}

package com.kdt.shop.querydsl

import com.kdt.shop.Member
import com.kdt.shop.MemberRepository
import com.kdt.shop.Post
import jakarta.persistence.EntityManager
import org.hibernate.Hibernate
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.context.annotation.Import
import org.springframework.data.domain.PageRequest
import org.springframework.test.context.ActiveProfiles

@ActiveProfiles("test")
@DataJpaTest
@Import(QueryDslConfig::class)
class PostTempRepositoryTest {
    @Autowired
    private lateinit var posts: PostTempRepository

    @Autowired
    private lateinit var members: MemberRepository

    @Autowired
    private lateinit var entityManager: EntityManager

    private lateinit var author: Member

    @BeforeEach
    fun setUp() {
        author = members.save(Member("shop01", "판매자"))
    }

    @Test
    fun oneLoadsAuthorWithPost() {
        val id = checkNotNull(savePost("first").id)
        clearPersistenceContext()

        val found = checkNotNull(posts.findPostWithMember(id))

        assertEquals("first", found.title)
        assertTrue(Hibernate.isInitialized(found.member))
        assertEquals("shop01", found.member.loginId)
    }

    @Test
    fun listLoadsAllAuthors() {
        listOf("first", "second").forEach(::savePost)
        clearPersistenceContext()

        val found = posts.findAllWithMember()

        assertEquals(2, found.size)
        assertEquals(setOf("first", "second"), found.map { it.title }.toSet())
        assertTrue(found.all { Hibernate.isInitialized(it.member) })
    }

    @Test
    fun pageUsesDescendingIdAndCountsAllPosts() {
        listOf("first", "second", "third").forEach(::savePost)
        clearPersistenceContext()

        val found = posts.findPageWithMember(PageRequest.of(0, 2))

        assertEquals(listOf("third", "second"), found.content.map { it.title })
        assertEquals(3L, found.totalElements)
        assertTrue(found.content.all { Hibernate.isInitialized(it.member) })
    }

    private fun savePost(title: String): Post =
        posts.save(Post(member = author, title = title, body = "내용"))

    private fun clearPersistenceContext() {
        // 쓰기 SQL을 보낸 뒤 관리 중인 객체를 비워 쿼리 결과를 다시 읽는다.
        entityManager.flush()
        entityManager.clear()
    }
}

package com.kdt.shop

import com.kdt.shop.querydsl.QueryDslConfig
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.context.annotation.Import
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.test.context.ActiveProfiles

@ActiveProfiles("test")
@DataJpaTest
@Import(QueryDslConfig::class)
class PostRepositoryTest {
    @Autowired
    private lateinit var members: MemberRepository

    @Autowired
    private lateinit var posts: PostRepository

    private lateinit var author: Member

    @BeforeEach
    fun setUp() {
        author = members.save(Member("shop01", "판매자"))
    }

    @Test
    fun firstPageProjectsTitleAndAuthor() {
        savePost("delta")
        val firstAlpha = savePost("alpha")
        val secondAlpha = savePost("alpha")

        val page = posts.findPageItems(PageRequest.of(0, 2, Sort.by("title", "id")))

        assertEquals(listOf(firstAlpha, secondAlpha).map { it.id }, page.content.map { it.id })
        assertEquals(listOf("shop01", "shop01"), page.content.map { it.loginId })
        assertEquals(3L, page.totalElements)
    }

    @Test
    fun secondPageContainsRemainingPost() {
        listOf("charlie", "alpha", "bravo").forEach(::savePost)

        val page = posts.findPageItems(PageRequest.of(1, 2, Sort.by("title", "id")))

        assertEquals(listOf("charlie"), page.content.map { it.title })
        assertEquals(1, page.number)
        assertEquals(3L, page.totalElements)
    }

    @Test
    fun interfaceProjectionReadsAliases() {
        savePost("beta")
        savePost("alpha")

        val page = posts.findPageView(PageRequest.of(0, 2, Sort.by("id")))

        assertEquals(listOf("beta", "alpha"), page.content.map { it.title })
        assertEquals(listOf("shop01", "shop01"), page.content.map { it.loginId })
        assertEquals(2L, page.totalElements)
    }

    private fun savePost(title: String): Post =
        posts.save(Post(member = author, title = title, body = "내용"))
}

package com.kdt.shop

import com.jayway.jsonpath.JsonPath
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.given
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.jdbc.EmbeddedDatabaseConnection
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.cache.Cache
import org.springframework.cache.concurrent.ConcurrentMapCacheManager
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.context.annotation.Primary
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.MvcResult
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
// 실제 DB 주소가 설정돼 있어도 통합 테스트의 저장과 정리는 내장 H2에서 실행한다.
@AutoConfigureTestDatabase(
    replace = AutoConfigureTestDatabase.Replace.ANY,
    connection = EmbeddedDatabaseConnection.H2,
)
@Import(PostApiIntegrationTest.TestCacheConfig::class)
class PostApiIntegrationTest {
    @TestConfiguration(proxyBeanMethods = false)
    class TestCacheConfig {
        @Bean
        @Primary
        fun testCacheManager() = ConcurrentMapCacheManager("shopPosts")
    }

    @Autowired
    private lateinit var mvc: MockMvc

    @Autowired
    private lateinit var members: MemberRepository

    @Autowired
    private lateinit var posts: PostRepository

    @Autowired
    private lateinit var cacheManager: ConcurrentMapCacheManager

    @MockitoBean
    private lateinit var outside: OutsidePostClient

    private lateinit var author: Member

    private val listCache: Cache
        get() = checkNotNull(cacheManager.getCache("shopPosts"))

    @BeforeEach
    fun setUp() {
        // 테스트용 H2에서 먼저 게시글을 지우고 작성자를 지운다.
        posts.deleteAll()
        members.deleteAll()
        listCache.clear()
        author = members.save(Member("shop01", "판매자"))
    }

    @Test
    fun createReadListDeleteAndReadAgain() {
        val created = mvc.post("/api/v1/posts") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"title":"first","body":"hello"}"""
        }.andExpect {
            status { isCreated() }
            jsonPath("$.title") { value("first") }
            jsonPath("$.loginId") { value("shop01") }
        }.andReturn()
        val id = created.numberAt("$.id")
        assertTrue(id > 0)

        mvc.get("/api/v1/posts/{id}", id).andExpect {
            status { isOk() }
            jsonPath("$.id") { value(id) }
            jsonPath("$.title") { value("first") }
        }
        mvc.get("/api/v1/posts?page=0&size=10").andExpect {
            status { isOk() }
            jsonPath("$.content.length()") { value(1) }
            jsonPath("$.content[0].id") { value(id) }
            jsonPath("$.size") { value(10) }
            jsonPath("$.totalElements") { value(1) }
        }
        mvc.delete("/api/v1/posts/{id}", id).andExpect { status { isNoContent() } }
        mvc.get("/api/v1/posts/{id}", id).andExpect {
            status { isNotFound() }
            jsonPath("$.code") { value("NOT_FOUND") }
        }
    }

    @Test
    fun listIsSortedAndPaged() {
        listOf("delta", "alpha", "charlie").forEach(::savePost)
        mvc.get("/api/v1/posts?page=0&size=2").andExpect {
            status { isOk() }
            jsonPath("$.content.length()") { value(2) }
            jsonPath("$.content[0].title") { value("alpha") }
            jsonPath("$.content[1].title") { value("charlie") }
            jsonPath("$.page") { value(0) }
            jsonPath("$.size") { value(2) }
            jsonPath("$.totalElements") { value(3) }
        }
        mvc.get("/api/v1/posts?page=1&size=2").andExpect {
            status { isOk() }
            jsonPath("$.content.length()") { value(1) }
            jsonPath("$.content[0].title") { value("delta") }
        }
    }

    @Test
    fun creationEvictsPageCache() {
        mvc.get("/api/v1/posts").andExpect { status { isOk() } }
        assertNotNull(listCache.get("0-20"))

        mvc.post("/api/v1/posts") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"title":"cache","body":"evict"}"""
        }.andExpect { status { isCreated() } }

        assertNull(listCache.get("0-20"))
    }

    @Test
    fun querydslCreationEvictsBasicListCache() {
        savePost("alpha")
        mvc.get("/api/v1/posts?page=0&size=2").andExpect {
            status { isOk() }
            jsonPath("$.totalElements") { value(1) }
        }
        assertNotNull(listCache.get("0-2"))

        mvc.post("/api/v1/querydsl/posts") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"memberId":${author.id},"title":"beta","body":"querydsl"}"""
        }.andExpect {
            status { isOk() }
            jsonPath("$") { isNumber() }
        }
        assertNull(listCache.get("0-2"))

        mvc.get("/api/v1/posts?page=0&size=2").andExpect {
            status { isOk() }
            jsonPath("$.totalElements") { value(2) }
            jsonPath("$.content[1].title") { value("beta") }
        }
    }

    @Test
    fun missingPostKeepsErrorBody() {
        mvc.get("/api/v1/posts/{id}", 999999L).andExpect {
            status { isNotFound() }
            content { contentTypeCompatibleWith(MediaType.APPLICATION_JSON) }
            jsonPath("$.code") { value("NOT_FOUND") }
            jsonPath("$.message") { value("post missing") }
        }
    }

    @Test
    fun singleReferenceCombinesTwoPosts() {
        val local = savePost("local title")
        given(outside.read(3)).willReturn(OutSidePost(1, 3, "outside title", "outside body"))

        mvc.get("/api/v1/posts/{id}/reference?outsidePostId=3", checkNotNull(local.id)).andExpect {
            status { isOk() }
            jsonPath("$.post.title") { value("local title") }
            jsonPath("$.post.loginId") { value("shop01") }
            jsonPath("$.reference.id") { value(3) }
            jsonPath("$.reference.title") { value("outside title") }
            jsonPath("$.reference.body") { value("outside body") }
        }
    }

    @Test
    fun referenceListCombinesLocalAndExternalPosts() {
        val id = checkNotNull(savePost("local title").id)
        given(outside.findByUserId(1)).willReturn(
            listOf(
                OutSidePost(1, 10, "outside one", "body one"),
                OutSidePost(1, 11, "outside two", "body two"),
            ),
        )

        mvc.get("/api/v1/posts/{id}/references?outsidePostId=1", id).andExpect {
            status { isOk() }
            jsonPath("$.post.id") { value(id) }
            jsonPath("$.references.length()") { value(2) }
            jsonPath("$.references[0].title") { value("outside one") }
            jsonPath("$.references[1].title") { value("outside two") }
        }
    }

    @Test
    fun outsideTitleIsReturned() {
        given(outside.title(1)).willReturn(OutsideTitle("outside hello"))

        mvc.get("/api/v1/outside/posts/1").andExpect {
            status { isOk() }
            jsonPath("$.title") { value("outside hello") }
        }
    }

    @Test
    fun querydslRoutesCreateAndReadPosts() {
        val memberId = mvc.post("/api/v1/querydsl/members") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"loginId":"qd01","nickname":"querydsl"}"""
        }.andExpect { status { isOk() } }.andReturn().numberAt("$")

        val postId = mvc.post("/api/v1/querydsl/posts") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"memberId":$memberId,"title":"qd title","body":"qd body"}"""
        }.andExpect { status { isOk() } }.andReturn().numberAt("$")

        mvc.get("/api/v1/querydsl/posts/{id}", postId).andExpect {
            status { isOk() }
            jsonPath("$.title") { value("qd title") }
            jsonPath("$.loginId") { value("qd01") }
            jsonPath("$.nickname") { value("querydsl") }
        }
        mvc.get("/api/v1/querydsl/posts").andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(1) }
            jsonPath("$[0].title") { value("qd title") }
        }
        mvc.get("/api/v1/querydsl/posts/page?page=0&size=2").andExpect {
            status { isOk() }
            jsonPath("$.content.length()") { value(1) }
            jsonPath("$.totalElements") { value(1) }
        }
    }

    private fun savePost(title: String): Post =
        posts.save(Post(member = author, title = title, body = "내용"))

    // JsonPath를 사용해 실제 응답에서 DB가 발급한 번호를 읽는다.
    private fun MvcResult.numberAt(path: String): Long =
        JsonPath.read<Number>(response.getContentAsString(Charsets.UTF_8), path).toLong()
}

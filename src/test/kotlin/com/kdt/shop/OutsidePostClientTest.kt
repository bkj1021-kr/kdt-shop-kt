package com.kdt.shop

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.given
import org.mockito.kotlin.mock
import org.springframework.http.MediaType
import org.springframework.test.web.client.MockRestServiceServer
import org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo
import org.springframework.test.web.client.response.MockRestResponseCreators.withNoContent
import org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess
import org.springframework.web.client.RestClient

class OutsidePostClientTest {
    private lateinit var server: MockRestServiceServer
    private lateinit var client: OutsidePostClient

    @BeforeEach
    fun setUp() {
        val builder = RestClient.builder()
        // 같은 Builder의 요청을 가로채 이 테스트에서 준비한 응답만 돌려준다.
        server = MockRestServiceServer.bindTo(builder).build()
        client = OutsidePostClient(builder, "https://outside.example")
    }

    // 데이터만 다루지 않고, 이 테스트가 기대한 외부 요청을 보냈는지도 검사한다.
    @AfterEach
    fun verifyRequests() {
        // 미리 기대한 주소로 보낸 요청이 실제로 모두 실행됐는지 검사한다.
        server.verify()
    }

    @Test
    fun titleReadsOutsideJson() {
        server.expect(requestTo("https://outside.example/posts/1"))
            .andRespond(withSuccess("""{"userId":2,"id":1,"title":"outside","body":"text"}""", MediaType.APPLICATION_JSON))
        assertEquals(OutsideTitle("outside"), client.title(1))
    }

    @Test
    // 응답은 200이지만 필수로 사용하는 제목이 null인 경우를 재현한다.
    fun missingTitleIsFailure() {
        server.expect(requestTo("https://outside.example/posts/1"))
            .andRespond(withSuccess("""{"userId":2,"id":1,"title":null,"body":"text"}""", MediaType.APPLICATION_JSON))
        val ex = assertThrows(IllegalStateException::class.java) { client.read(1) }
        assertEquals("outside response missing", ex.message)
    }

    @Test
    // 외부 서버가 본문을 주지 않으면 단건 DTO를 만들 수 없다.
    fun emptyResponseIsFailure() {
        server.expect(requestTo("https://outside.example/posts/1")).andRespond(withNoContent())
        assertThrows(IllegalStateException::class.java) { client.read(1) }
    }

    @Test
    // 외부로 보낸 주소에 userId가 붙고, 배열을 글 목록으로 읽는지 확인한다.
    fun listUsesUserIdQueryParameter() {
        server.expect(requestTo("https://outside.example/posts?userId=2"))
            .andRespond(withSuccess("""[{"userId":2,"id":3,"title":"third","body":"text"}]""", MediaType.APPLICATION_JSON))
        assertEquals(3, client.findByUserId(2).single()?.id)
    }

    @Test
    fun nullListItemIsNotSilentlyDropped() {
        val posts = mock<PostService>()
        given(posts.one(1L)).willReturn(PostResponse(1L, "local", "shop01"))
        server.expect(requestTo("https://outside.example/posts?userId=2"))
            .andRespond(withSuccess("[null]", MediaType.APPLICATION_JSON))
        // 로컬 글만 대역으로 제공하고, 실제 참고글 목록 조합 코드까지 실행한다.
        val service = PostReferenceService(posts, client)
        val ex = assertThrows(IllegalStateException::class.java) { service.list(1L, 2) }
        assertEquals("outside response missing", ex.message)
    }
}

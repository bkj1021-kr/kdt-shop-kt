package com.kdt.shop

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.given
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.data.domain.Pageable
import org.springframework.http.MediaType
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

// 라우팅·JSON·검증이 동작하는 MVC 부분을 실행한다. 실제 서버 포트는 열지 않는다.
@WebMvcTest(PostApiController::class)
@Import(ShopPageConfig::class, ApiExceptionAdvice::class)
class PostApiControllerTest {
    @Autowired
    lateinit var mockMvc: MockMvc

    // 서비스 대역을 주입해 MVC의 요청 처리만 확인한다.
    @MockitoBean
    lateinit var postService: PostService

    @Test
    fun listReturnsPage() {
        given(postService.list(any<Pageable>())).willReturn(
            PostPageResponse(arrayListOf(PostItem(1L, "alpha", "shop01")), 0, 2, 3),
        )
        mockMvc.perform(get("/api/v1/posts").param("page", "0").param("size", "2"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.content[0].title").value("alpha"))
            .andExpect(jsonPath("$.page").value(0))
            .andExpect(jsonPath("$.size").value(2))
            .andExpect(jsonPath("$.totalElements").value(3))
        // 서비스로 전달한 실제 Pageable을 꺼내 쿼리 매개변수가 적용됐는지 본다.
        val captor = argumentCaptor<Pageable>()
        verify(postService).list(captor.capture())
        assertEquals(0, captor.firstValue.pageNumber)
        assertEquals(2, captor.firstValue.pageSize)
    }

    @Test
    fun defaultPageIsZeroAndSizeIsTwenty() {
        given(postService.list(any<Pageable>())).willReturn(PostPageResponse(arrayListOf(), 0, 20, 0))
        mockMvc.perform(get("/api/v1/posts"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.size").value(20))
        val captor = argumentCaptor<Pageable>()
        verify(postService).list(captor.capture())
        assertEquals(0, captor.firstValue.pageNumber)
        assertEquals(20, captor.firstValue.pageSize)
    }

    @Test
    fun oversizedPageIsCappedAt100() {
        given(postService.list(any<Pageable>())).willReturn(
            PostPageResponse(arrayListOf(), 2, 100, 0),
        )

        mockMvc.perform(get("/api/v1/posts").param("page", "2").param("size", "10000"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.size").value(100))
        val captor = argumentCaptor<Pageable>()
        verify(postService).list(captor.capture())
        assertEquals(2, captor.firstValue.pageNumber)
        assertEquals(100, captor.firstValue.pageSize)
    }

    @Test
    // URL의 abc를 Long으로 읽을 수 없어 MVC가 서비스 호출 전에 400을 반환한다.
    fun nonNumericIdIsRejectedBeforeService() {
        mockMvc.perform(get("/api/v1/posts/abc")).andExpect(status().isBadRequest)
        verifyNoInteractions(postService)
    }

    @Test
    fun validCreateReturns201() {
        given(postService.create(any<PostCreateRequest>())).willReturn(PostResponse(9L, "alpha", "shop01"))
        mockMvc.perform(post("/api/v1/posts").contentType(MediaType.APPLICATION_JSON)
            .content("""{"title":"alpha","body":"body"}"""))
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.id").value(9))
        // 201과 별개로 요청의 제목과 본문이 서비스에 전달됐는지 확인한다.
        val captor = argumentCaptor<PostCreateRequest>()
        verify(postService).create(captor.capture())
        assertEquals("alpha", captor.firstValue.title)
        assertEquals("body", captor.firstValue.body)
    }

    @Test
    fun blankTitleIsRejected() {
        invalidBody("""{"title":"   ","body":"body"}""")
    }

    @Test
    fun blankBodyIsRejected() {
        invalidBody("""{"title":"alpha","body":""}""")
    }

    @Test
    fun missingAndNullFieldsAreRejected() {
        invalidBody("""{"body":"body"}""")
        invalidBody("""{"title":null,"body":"body"}""")
        invalidBody("""{"title":"alpha"}""")
        invalidBody("""{"title":"alpha","body":null}""")
    }

    @Test
    // 제목 길이 21과 본문 길이 101의 요청을 각각 보내 상한을 확인한다.
    fun lengthLimitsAreChecked() {
        invalidBody("""{"title":"${"a".repeat(21)}","body":"body"}""")
        invalidBody("""{"title":"alpha","body":"${"b".repeat(101)}"}""")
    }

    @Test
    fun malformedJsonIsRejected() {
        invalidBody("""{"title":"alpha" "body":"body"}""")
    }

    @Test
    fun deleteReturns204WithoutBody() {
        val result = mockMvc.perform(delete("/api/v1/posts/9"))
            .andExpect(status().isNoContent).andReturn()
        // 삭제 성공 응답에 실제로 본문이 없는지 검사한다.
        assertEquals("", result.response.contentAsString)
        verify(postService).delete(9L)
    }

    @Test
    fun missingPostKeeps404Contract() {
        given(postService.one(99L)).willThrow(NotFoundException("post missing"))
        mockMvc.perform(get("/api/v1/posts/99"))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.code").value("NOT_FOUND"))
            .andExpect(jsonPath("$.message").value("post missing"))
    }

    private fun invalidBody(body: String) {
        mockMvc.perform(post("/api/v1/posts").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
            .andExpect(jsonPath("$.message").value("invalid body"))
        // HTTP 검사에서 거절됐으므로 실제 저장 경로를 호출하면 안 된다.
        verifyNoInteractions(postService)
    }
}

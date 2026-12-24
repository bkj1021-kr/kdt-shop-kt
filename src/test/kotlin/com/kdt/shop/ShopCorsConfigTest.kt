package com.kdt.shop

import org.hamcrest.Matchers.containsString
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.given
import org.mockito.kotlin.verifyNoInteractions
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.options
import org.springframework.test.web.servlet.post

@WebMvcTest(PostApiController::class)
@Import(ShopCorsConfig::class, ShopPageConfig::class, ApiExceptionAdvice::class)
class ShopCorsConfigTest {
    @Autowired
    private lateinit var mvc: MockMvc

    @MockitoBean
    private lateinit var service: PostService

    private val allowedOrigin = "http://127.0.0.1:8000"

    @Test
    fun allowedOriginReadsList() {
        given(service.list(any<Pageable>())).willReturn(PostPageResponse(emptyList(), 0, 20, 0))
        mvc.get("/api/v1/posts") { header(HttpHeaders.ORIGIN, allowedOrigin) }
            .andExpect {
                status { isOk() }
                header { string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, allowedOrigin) }
                jsonPath("$.totalElements") { value(0) }
            }
    }

    @Test
    fun allowedPostPreflightKeepsServiceIdle() {
        mvc.options("/api/v1/posts") {
            header(HttpHeaders.ORIGIN, allowedOrigin)
            header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
            header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "Content-Type")
        }.andExpect {
            status { isOk() }
            header {
                string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, allowedOrigin)
                string(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, containsString("POST"))
            }
        }
        verifyNoInteractions(service)
    }

    @Test
    fun localhostOriginIsRejected() {
        mvc.options("/api/v1/posts") {
            header(HttpHeaders.ORIGIN, "http://localhost:8000")
            header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
        }.andExpect {
            status { isForbidden() }
            header { doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN) }
        }
        verifyNoInteractions(service)
    }

    @Test
    fun malformedJsonKeepsAllowedOriginHeader() {
        mvc.post("/api/v1/posts") {
            header(HttpHeaders.ORIGIN, allowedOrigin)
            contentType = MediaType.APPLICATION_JSON
            content = """{"title":"draft" "body":"menu"}"""
        }.andExpect {
            status { isBadRequest() }
            header { string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, allowedOrigin) }
        }
        verifyNoInteractions(service)
    }
}

package com.kdt.shop

import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.body

@Service
class OutsidePostClient(
    builder: RestClient.Builder,
    @Value("\${shop.outside.base-url}") baseUrl: String,
) {
    // Boot가 주입한 Builder에 환경 설정의 기준 주소를 붙여 클라이언트를 만든다.
    private val restClient: RestClient = builder.baseUrl(baseUrl).build()

    // 외부 레코드를 조회한 뒤 제목을 별도 응답 DTO에 담는다.
    fun title(id: Int): OutsideTitle =
        OutsideTitle(checkNotNull(read(id).title) { "outside response missing" })

    fun read(id: Int): OutSidePost {
        // 설정에 적힌 주소와 id를 조합한다. id가 3이면 경로는 /posts/3이다.
        val found = restClient.get()
            .uri("/posts/{id}", id)
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            // body()에서 요청을 보내고 JSON을 변환한다. 본문이 없으면 다음 줄에서 종료한다.
            .body<OutSidePost>()
            ?: error("outside response missing")
        checkNotNull(found.title) { "outside response missing" }
        return found
    }

    // 외부 작성자 번호로 게시글 배열을 받는다. 배열의 원소 자체가 null일 가능성도 표현한다.
    fun findByUserId(outsideUserId: Int): List<OutSidePost?> =
        restClient.get()
            .uri { uriBuilder ->
                // 경로는 /posts이고 필터는 ?userId=번호로 보낸다.
                uriBuilder.path("/posts").queryParam("userId", outsideUserId).build()
            }
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            // reified 확장 함수가 JSON 변환기에 목록 원소의 타입까지 전달한다.
            .body<List<OutSidePost?>>()
            ?: error("outside response missing")
}
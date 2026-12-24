package com.kdt.shop

import org.springframework.stereotype.Service

@Service
class PostReferenceService(
    private val postService: PostService,
    private val outsidePostClient: OutsidePostClient,
) {
    fun one(id: Long, outsidePostId: Int): PostReferenceResponse {
        // 외부 요청을 기다리는 동안 로컬 DB 트랜잭션을 계속 열어 두지 않는다.
        val post = postService.one(id)
        // 로컬 글을 찾지 못하면 앞선 one()에서 예외가 나므로 외부 API를 호출하지 않는다.
        val found = outsidePostClient.read(outsidePostId)
        // 단건 응답에 필요한 제목과 본문을 모두 확인한 뒤 DTO를 만든다.
        val reference = OutSideReference(
            found.id,
            checkNotNull(found.title) { "outside response missing" },
            checkNotNull(found.body) { "outside response missing" },
        )
        return PostReferenceResponse(post, reference)
    }

    fun list(id: Long, outsideUserId: Int): PostReferencesResponse {
        val post = postService.one(id)
        // 외부 목록의 순서를 유지하며 각 원소에서 id와 제목을 꺼낸다. 누락된 필드가 있으면 변환을 중단한다.
        val items = outsidePostClient.findByUserId(outsideUserId).map { outside ->
            val found = checkNotNull(outside) { "outside response missing" }
            OutSideReferenceItem(
                found.id,
                checkNotNull(found.title) { "outside response missing" },
            )
        }
        return PostReferencesResponse(post, items)
    }
}
package com.kdt.shop

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/posts")
class PostReferenceController(private val postReferenceService: PostReferenceService) {
    // URL 경로의 id는 로컬 글 번호, 쿼리의 outsidePostId는 외부 글 번호다.
    @GetMapping("/{id}/reference")
    fun one(
        @PathVariable("id") id: Long,
        @RequestParam("outsidePostId") outsidePostId: Int,
    ): PostReferenceResponse = postReferenceService.one(id, outsidePostId)

    // 참고글 후보 목록을 반환하는 경로다. 외부에서는 userId로 조회한다.
    @GetMapping("/{id}/references")
    fun list(
        @PathVariable("id") id: Long,
        // 기존 URL의 이름은 유지하지만, 실제 값은 외부 작성자 번호다.
        @RequestParam("outsidePostId") outsideUserId: Int,
    ): PostReferencesResponse = postReferenceService.list(id, outsideUserId)
}
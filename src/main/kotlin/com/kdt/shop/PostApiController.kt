package com.kdt.shop

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

// 이 클래스의 반환값은 HTTP 응답에 담긴다. 저장소 호출은 주입받은 서비스에 맡긴다.
@RestController
@RequestMapping("/api/v1/posts")
@Tag(name = "posts", description = "게시글 조회·생성·삭제 API")
class PostApiController(private val postService: PostService) {
    @Operation(summary = "게시글 목록 조회", description = "page는 0부터, 기본 size는 20입니다. title,id 오름차순으로 정렬합니다.")
    @GetMapping
    // Spring이 쿼리의 page·size를 Pageable로 읽는다. @ParameterObject는 API 문서 표시를 돕는다.
    fun list(@ParameterObject pageable: Pageable): PostPageResponse = postService.list(pageable)

    @GetMapping("/{id}")
    // URL의 {id}를 Long으로 읽어 글 한 건의 조회를 요청한다.
    fun one(@PathVariable("id") id: Long): PostResponse = postService.one(id)

    @PostMapping
    // JSON을 DTO로 읽은 뒤 @Valid 검사를 통과하면 서비스에 전달하고 201을 반환한다.
    fun create(@Valid @RequestBody request: PostCreateRequest): ResponseEntity<PostResponse> =
        ResponseEntity.status(HttpStatus.CREATED).body(postService.create(request))

    @DeleteMapping("/{id}")
    // 삭제를 마치면 본문 없이 204로 응답한다. 글이 없으면 예외 처리기가 404를 고른다.
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable("id") id: Long) {
        postService.delete(id)
    }
}
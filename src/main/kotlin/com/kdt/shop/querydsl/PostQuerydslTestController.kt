package com.kdt.shop.querydsl

import com.kdt.shop.Member
import com.kdt.shop.MemberRepository
import com.kdt.shop.Post
import com.kdt.shop.PostService
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

// 저장과 fetch join 결과를 직접 확인할 실습용 컨트롤러다. 메인 게시글 API와 경로가 다르다.
@RestController
@RequestMapping("/api/v1/querydsl")
class PostQuerydslTestController(
    private val postRepository: PostTempRepository,
    private val memberRepository: MemberRepository,
    private val postService: PostService,
) {
    @PostMapping("/members")
    fun createMember(@RequestBody request: MemberCreateRequest): ResponseEntity<Long> {
        val member = Member(loginId = request.loginId, nickname = request.nickname)
        // 다음 글 생성 요청에서 사용할 회원 id를 200의 응답 본문에 숫자로 보낸다.
        return ResponseEntity.ok(checkNotNull(memberRepository.save(member).id))
    }

    @PostMapping("/posts")
    fun createPost(@RequestBody request: QuerydslPostCreateRequest): ResponseEntity<Long> {
        // 저장은 서비스에 맡긴다. 성공하면 목록 캐시를 비우고 기존대로 200과 글 id를 보낸다.
        val postId = postService.createForMember(request.memberId, request.title, request.body)
        return ResponseEntity.ok(postId)
    }

    @GetMapping("/posts/{id}")
    fun getPost(@PathVariable("id") id: Long): ResponseEntity<PostResponseByQueryDSL> {
        val post = postRepository.findPostWithMember(id)
            // 글이 없으면 여기서 즉시 404 응답을 반환한다. 본문은 비어 있다.
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(post.toQuerydslResponse())
    }

    @GetMapping("/posts")
    fun getAllPosts(): ResponseEntity<List<PostResponseByQueryDSL>> =
        ResponseEntity.ok(postRepository.findAllWithMember().map(Post::toQuerydslResponse))

    @GetMapping("/posts/page")
    fun getPostsPage(pageable: Pageable): ResponseEntity<Page<PostResponseByQueryDSL>> =
        // Page의 메타데이터를 유지하면서 content에 든 엔티티를 응답 DTO로 바꾼다.
        ResponseEntity.ok(postRepository.findPageWithMember(pageable).map(Post::toQuerydslResponse))
}

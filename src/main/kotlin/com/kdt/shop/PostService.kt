package com.kdt.shop

import org.springframework.cache.annotation.CacheEvict
import org.springframework.cache.annotation.Cacheable
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class PostService(
    private val memberRepository: MemberRepository,
    private val postRepository: PostRepository,
) {
    // 같은 페이지·크기의 결과가 Redis에 있으면 DB를 조회하지 않는다. 키는 0-2처럼 만든다.
    @Cacheable(cacheNames = ["shopPosts"], key = "#pageable.pageNumber + '-' + #pageable.pageSize")
    @Transactional(readOnly = true)
    fun list(pageable: Pageable): PostPageResponse {
        // 요청의 페이지·크기는 사용하고 정렬은 기존 API 기준으로 지정한다.
        val fixed = PageRequest.of(pageable.pageNumber, pageable.pageSize, Sort.by("title", "id"))
        val page = postRepository.findPageItems(fixed)
        return PostPageResponse(
            content = ArrayList(page.content),
            page = page.number,
            size = page.size,
            totalElements = page.totalElements,
        )
    }

    @Transactional(readOnly = true)
    fun one(id: Long): PostResponse = findPost(id).toResponse()

    // 글이 바뀌면 전체 건수와 페이지 내용이 달라지므로 목록 캐시를 모두 지운다.
    @CacheEvict(cacheNames = ["shopPosts"], allEntries = true)
    @Transactional
    fun create(request: PostCreateRequest): PostResponse {
        val author = memberRepository.findByLoginId("shop01")
            ?: throw NoSuchElementException("shop01 member missing")
        val title = requireNotNull(request.title) { "title required" }
        val body = requireNotNull(request.body) { "body required" }
        return savePost(author, title, body).toResponse()
    }

    // memberId로 작성자를 찾아 저장하고, 기본 등록과 같이 목록 캐시를 모두 지운다.
    @Transactional
    @CacheEvict(cacheNames = ["shopPosts"], allEntries = true)
    fun createForMember(memberId: Long, title: String, body: String): Long {
        val author = memberRepository.findByIdOrNull(memberId)
            ?: throw IllegalArgumentException("회원이 없습니다. id=$memberId")
        return checkNotNull(savePost(author, title, body).id)
    }

    // 글이 바뀌면 전체 건수와 페이지 내용이 달라지므로 목록 캐시를 모두 지운다.
    @CacheEvict(cacheNames = ["shopPosts"], allEntries = true)
    @Transactional
    fun delete(id: Long) {
        postRepository.delete(findPost(id))
    }

    private fun findPost(id: Long): Post =
        postRepository.findByIdOrNull(id) ?: throw NotFoundException("post missing")

    private fun savePost(author: Member, title: String, body: String): Post =
        postRepository.save(Post(member = author, title = title, body = body))

    // 조회 트랜잭션 안에서 작성자의 loginId를 응답 값으로 꺼낸다.
    private fun Post.toResponse() = PostResponse(
        id = checkNotNull(id),
        title = title,
        loginId = member.loginId,
    )
}
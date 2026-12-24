package com.kdt.shop.querydsl

import com.kdt.shop.Post
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface PostRepositoryCustom {
    // fetchOne()은 해당 게시글이 없으면 null을 반환한다.
    fun findPostWithMember(id: Long): Post?
    // 목록은 조회 결과가 없으면 빈 목록을 반환한다.
    fun findAllWithMember(): List<Post>
    // 현재 페이지의 글과 전체 건수를 함께 제공한다.
    fun findPageWithMember(pageable: Pageable): Page<Post>
}

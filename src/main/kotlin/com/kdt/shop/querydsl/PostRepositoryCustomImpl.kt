package com.kdt.shop.querydsl

import com.kdt.shop.Post
// KSP가 만든 Q 클래스의 companion object에서 쿼리용 기본 경로를 가져온다.
import com.kdt.shop.QMember.Companion.member
import com.kdt.shop.QPost.Companion.post
import com.querydsl.jpa.impl.JPAQueryFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.support.PageableExecutionUtils

class PostRepositoryCustomImpl(private val queryFactory: JPAQueryFactory) : PostRepositoryCustom {
    override fun findPostWithMember(id: Long): Post? =
        queryFactory.selectFrom(post)
            // 글 한 건을 읽을 때 작성자도 함께 조회해 DTO를 만들 때 바로 쓸 수 있게 한다.
            .join(post.member, member).fetchJoin()
            // eq(id)로 DB가 id와 같은 글만 읽도록 조회 조건을 만든다.
            .where(post.id.eq(id))
            // 쿼리를 실행한다. 글이 없으면 null, 일치하는 글이 한 건이면 그 객체를 돌려준다.
            .fetchOne()

    // 정렬 조건 없이 작성자와 함께 전체 글을 읽는다. 페이징은 아래 함수에서 한다.
    override fun findAllWithMember(): List<Post> =
        queryFactory.selectFrom(post)
            .join(post.member, member).fetchJoin()
            .fetch()

    override fun findPageWithMember(pageable: Pageable): Page<Post> {
        val content = queryFactory.selectFrom(post)
            .join(post.member, member).fetchJoin()
            // DB에서 앞 페이지의 행을 건너뛰고 이번 페이지 크기만큼 읽는다.
            .offset(pageable.offset)
            .limit(pageable.pageSize.toLong())
            .orderBy(post.id.desc())
            .fetch()
        // 페이지 전체 건수를 계산할 쿼리를 구성한다. 아래 람다가 실행될 때 실제로 센다.
        val countQuery = queryFactory.select(post.count()).from(post)
        // 첫 페이지에 size보다 적게 담기면 전체 건수를 이미 알 수 있어 이 람다를 건너뛸 수 있다.
        return PageableExecutionUtils.getPage(content, pageable) { countQuery.fetchOne() ?: 0L }
    }
}

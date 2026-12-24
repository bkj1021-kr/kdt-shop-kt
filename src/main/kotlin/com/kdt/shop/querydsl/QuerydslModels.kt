package com.kdt.shop.querydsl

import com.kdt.shop.Post

data class MemberCreateRequest(val loginId: String, val nickname: String)

// 실습 API는 작성자를 memberId로 받는다.
data class QuerydslPostCreateRequest(val memberId: Long, val title: String, val body: String)

data class PostResponseByQueryDSL(
    val id: Long,
    val title: String,
    val body: String,
    val memberId: Long,
    val loginId: String,
    val nickname: String,
)

// fetch join으로 가져온 작성자 값도 응답에 담는다.
fun Post.toQuerydslResponse() = PostResponseByQueryDSL(
    id = checkNotNull(id),
    title = title,
    body = body,
    memberId = checkNotNull(member.id),
    loginId = member.loginId,
    nickname = member.nickname,
)

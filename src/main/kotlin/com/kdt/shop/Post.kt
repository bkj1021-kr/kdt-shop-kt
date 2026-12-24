package com.kdt.shop

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table

@Entity
@Table(name = "shop_post")
class Post(member: Member, title: String, body: String) {

    @field:Id
    @field:GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
        internal set

    // member_id에 작성자 id를 저장한다. 일반 조회에서는 작성자 정보가 필요할 때 읽는다.
    @field:ManyToOne(fetch = FetchType.LAZY)
    @field:JoinColumn(name = "member_id", nullable = false)
    var member: Member = member
        protected set

    @field:Column(nullable = false, length = 20)
    var title: String = title
        protected set

    @field:Column(nullable = false, length = 100)
    var body: String = body
        protected set
}
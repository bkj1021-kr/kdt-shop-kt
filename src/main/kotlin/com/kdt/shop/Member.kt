package com.kdt.shop

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "shop_member")
class Member(loginId: String, nickname: String) {

    // INSERT 때 발급받으므로 객체를 만들 때에는 id가 없다.
    @field:Id
    @field:GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
        internal set

    @field:Column(name = "login_id", nullable = false, unique = true, length = 20)
    var loginId: String = loginId
        protected set

    @field:Column(nullable = false, length = 20)
    var nickname: String = nickname
        protected set
}
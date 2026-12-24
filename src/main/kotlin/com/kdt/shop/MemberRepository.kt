package com.kdt.shop

import org.springframework.data.jpa.repository.JpaRepository

interface MemberRepository : JpaRepository<Member, Long> {
    // 일치하는 행이 없으면 null로 받는다.
    fun findByLoginId(loginId: String): Member?
}
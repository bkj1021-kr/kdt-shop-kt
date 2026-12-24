package com.kdt.shop.querydsl

import com.kdt.shop.Post
import org.springframework.data.jpa.repository.JpaRepository

// 기본 저장·조회는 JpaRepository, fetch join 조회는 PostRepositoryCustom의 구현체가 담당한다.
interface PostTempRepository : JpaRepository<Post, Long>, PostRepositoryCustom

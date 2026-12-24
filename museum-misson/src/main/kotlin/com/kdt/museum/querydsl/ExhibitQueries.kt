package com.kdt.museum.querydsl

import com.kdt.museum.Exhibit
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

// 기본 JpaRepository와 결합할 사용자 정의 조회 인터페이스다.
interface ExhibitQueries {
    // 일치하는 전시가 없으면 null을 반환한다.
    fun findWithHall(id: Long): Exhibit?
    // 조회한 엔티티와 페이지 번호·크기·전체 전시 건수를 함께 전달한다.
    fun findPageWithHall(pageable: Pageable): Page<Exhibit>
}

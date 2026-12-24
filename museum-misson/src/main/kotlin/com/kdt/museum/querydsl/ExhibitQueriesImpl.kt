package com.kdt.museum.querydsl

import com.kdt.museum.Exhibit
import com.kdt.museum.QExhibit.Companion.exhibit
import com.kdt.museum.QHall.Companion.hall
import com.querydsl.jpa.impl.JPAQueryFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.support.PageableExecutionUtils

// 인터페이스 이름 + Impl 규칙에 따라 Spring Data가 이 구현체를 저장소에 연결한다.
class ExhibitQueriesImpl(private val queryFactory: JPAQueryFactory) : ExhibitQueries {
    // QExhibit의 프로퍼티를 사용하므로 DB 컬럼명을 문자열로 작성할 필요가 없다.
    override fun findWithHall(id: Long): Exhibit? =
        queryFactory.selectFrom(exhibit)
            .join(exhibit.hall, hall).fetchJoin()
            // 기본 키가 일치하는 전시만 찾으므로 결과는 최대 한 건이다.
            .where(exhibit.id.eq(id))
            // 조회 결과가 없으면 null이다. 없을 때의 HTTP 처리는 호출한 서비스에서 결정한다.
            .fetchOne()

    override fun findPageWithHall(pageable: Pageable): Page<Exhibit> {
        // 전시마다 전시실이 한 곳이므로 fetch join으로 두 엔티티를 읽어도
        // 전시당 결과 행은 한 개다. 전시 목록의 페이징 단위도 유지할 수 있다.
        val content = queryFactory.selectFrom(exhibit)
            .join(exhibit.hall, hall).fetchJoin()
            // 요청의 sort에 관계없이 전시 ID가 큰 것부터 읽는다.
            .orderBy(exhibit.id.desc())
            // offset은 page × size, limit은 최대 반환 건수다.
            .offset(pageable.offset)
            .limit(pageable.pageSize.toLong())
            .fetch()
        // 전체 전시를 읽는 조건이므로 건수 쿼리에는 전시실 조회나 정렬 조건이 필요하지 않다.
        val countQuery = queryFactory.select(exhibit.count()).from(exhibit)

        // getPage는 목록만으로 전체 건수를 판단할 수 있으면 아래 함수의 실행을 생략한다.
        // 필요한 경우에만 count 쿼리를 실행해 전체 건수를 얻는다.
        return PageableExecutionUtils.getPage(content, pageable) {
            countQuery.fetchOne() ?: 0L
        }
    }
}

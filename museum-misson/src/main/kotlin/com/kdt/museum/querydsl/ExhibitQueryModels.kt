package com.kdt.museum.querydsl

// 요청에서 받은 hallId는 전시실의 기본 키다.
data class ExhibitForHallRequest(val hallId: Long, val name: String, val description: String)

// 새 상세와 목록에서 사용할 DTO다. 전시 ID와 전시실 ID를 따로 전달한다.
data class ExhibitWithHallResponse(
    val id: Long,
    val name: String,
    val description: String,
    val hallId: Long,
    val hallCode: String,
    // DB의 display_name, Hall.displayName을 API에서 이 이름으로 제공한다.
    val hallName: String,
)

// Page 객체를 그대로 JSON으로 보내지 않고 필요한 페이지 값만 지정한다.
data class ExhibitWithHallPageResponse(
    // 현재 페이지의 조회 결과는 상세 DTO와 같은 필드 구성을 사용한다.
    val content: List<ExhibitWithHallResponse>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
)

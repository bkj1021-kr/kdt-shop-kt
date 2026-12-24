package com.kdt.museum

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

// ID는 DB가 발급하고 전시실은 서버가 정하므로 요청 DTO에는 두 값을 넣지 않는다.
// 키가 빠졌거나 null이어도 DTO를 만든 뒤 같은 필수 입력 규칙으로 검증한다.
data class ExhibitCreateRequest(
    // Kotlin 프로퍼티의 실제 필드에 검증 조건을 둔다. NotBlank는 null·빈 문자열·공백만인 값을 거절한다.
    @field:NotBlank
    // 공백을 포함한 문자열 길이가 40 이하인지 검사한다.
    @field:Size(max = 40)
    val name: String? = null,

    @field:NotBlank
    @field:Size(max = 160)
    val description: String? = null,
)

data class ExhibitResponse(
    val id: Long,
    val name: String,
    val description: String,
    val hallCode: String,
)

// 목록은 설명을 제외한 세 값만 전송한다.
data class ExhibitItem(val id: Long, val name: String, val hallCode: String)

data class ExhibitPageResponse(
    val content: List<ExhibitItem>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
)

data class ApiError(val code: String, val message: String)
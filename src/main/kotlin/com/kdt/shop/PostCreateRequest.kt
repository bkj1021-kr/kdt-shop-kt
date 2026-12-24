package com.kdt.shop

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

// 요청 JSON을 검증할 값이다. 누락과 명시적인 null은 검증기에서 같은 규칙으로 확인한다.
data class PostCreateRequest(
    // null·빈 문자열·공백뿐인 제목을 거절하고, 아래 @Size는 길이를 확인한다.
    @field:NotBlank
    @field:Size(max = 20)
    val title: String? = null,
    // 본문에도 같은 필수 입력 규칙을 적용하고 최대 길이는 100으로 둔다.
    @field:NotBlank
    @field:Size(max = 100)
    val body: String? = null,
)
package com.kdt.shop

// 서비스의 조회 실패를 나타낸다. 상태 코드와 응답 JSON은 예외 처리기가 정한다.
class NotFoundException(message: String) : RuntimeException(message)
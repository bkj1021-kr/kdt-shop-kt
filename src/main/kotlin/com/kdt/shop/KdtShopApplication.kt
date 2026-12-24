package com.kdt.shop

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class KdtShopApplication

fun main(args: Array<String>) {
    // 설정 클래스와 터미널에서 받은 실행 옵션으로 서버를 시작한다.
    runApplication<KdtShopApplication>(*args)
}
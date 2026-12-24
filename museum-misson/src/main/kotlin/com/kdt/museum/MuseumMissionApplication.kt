package com.kdt.museum

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class MuseumMissionApplication

fun main(args: Array<String>) {
    // 게시글 앱 대신 과제 모듈의 설정 클래스를 읽어 서버를 시작한다.
    runApplication<MuseumMissionApplication>(*args)
}
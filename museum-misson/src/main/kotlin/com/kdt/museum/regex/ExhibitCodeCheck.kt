package com.kdt.museum.regex

fun main() {
    // EXH- 다음에 0~9 숫자 세 자리가 이어지는 부분을 검사하는 정규식을 만든다.
    val pattern = Regex("EXH-[0-9]{3}")
    val text = "EXH-104 / EX-7 / EXH-280"
    // matches는 전체 문장, findAll은 문장에서 일치하는 부분을 검사한다.
    println("whole=${pattern.matches(text)}")
    // findAll은 주어진 예문에서 일치하는 구간들을 순서대로 반환한다.
    for (match in pattern.findAll(text)) {
        // range.last는 마지막 문자의 위치이므로 1을 더해 끝 다음 위치를 출력한다.
        println("${match.value}[${match.range.first},${match.range.last + 1})")
    }
}

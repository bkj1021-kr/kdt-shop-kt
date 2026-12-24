package regex

fun main() {
    // KDT- 뒤에 숫자 세 개가 이어지는 문자열을 찾는다.
    val pattern = Regex("KDT-[0-9]{3}")
    val text = "KDT-120 / KDT-305"
    // matches는 문자열 전체를 검사한다. 여러 조각에서 찾으려면 아래 findAll을 사용한다.
    println("whole= ${pattern.matches(text)}")
    for (match in pattern.findAll(text)) {
        // Kotlin range의 마지막 위치는 포함, 기존 Java end()는 끝 다음 위치다.
        println("${match.value}[${match.range.first},${match.range.last + 1}]")
    }
}

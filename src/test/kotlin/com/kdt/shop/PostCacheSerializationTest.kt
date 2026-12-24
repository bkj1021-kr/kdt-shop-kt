package com.kdt.shop

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Test

class PostCacheSerializationTest {
    // 실제 Redis 설정과 같은 직렬화기를 꺼내 객체와 바이트의 변환만 실행한다.
    private val serializer = ShopCacheConfig().cacheValueSerializer()

    @Test
    fun emptyPageRoundTrip() {
        roundTrip(PostPageResponse(arrayListOf(), 0, 2, 0))
    }

    @Test
    fun oneItemRoundTrip() {
        roundTrip(PostPageResponse(arrayListOf(PostItem(1L, "alpha", "shop01")), 0, 2, 1))
    }

    @Test
    fun twoItemsRoundTrip() {
        roundTrip(PostPageResponse(arrayListOf(PostItem(1L, "alpha", "shop01"), PostItem(2L, "beta", "shop02")), 0, 2, 2))
    }

    private fun roundTrip(expected: PostPageResponse) {
        val bytes = serializer.serialize(expected)
        // 바이트를 복원한 결과가 Map이 아니라 기대한 DTO 타입인지 먼저 검사한다.
        val decoded = assertInstanceOf(PostPageResponse::class.java, serializer.deserialize(bytes))
        // 복원한 DTO의 페이지 값과 안쪽 목록의 글 값이 모두 같은지 비교한다.
        assertEquals(expected, decoded)
    }
}

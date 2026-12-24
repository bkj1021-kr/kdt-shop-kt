package com.kdt.shop

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.given
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import java.util.NoSuchElementException
import java.util.Optional

class PostServiceTest {
    private val memberRepository = mock<MemberRepository>()
    private val postRepository = mock<PostRepository>()
    // 컨테이너와 프록시 없이 서비스 메서드의 로직만 검사한다.
    private val service = PostService(memberRepository, postRepository)
    private lateinit var shop01: Member

    @BeforeEach
    // 각 테스트에서 사용할 기본 작성자 shop01을 준비한다.
    fun setUp() {
        shop01 = Member(loginId = "shop01", nickname = "판매자").apply { id = 1L }
    }

    @Test
    fun listKeepsFixedSortAndPage() {
        val requested = PageRequest.of(1, 2, Sort.by("id").descending())
        val items = arrayListOf(PostItem(1L, "alpha", "shop01"), PostItem(2L, "beta", "shop01"))
        given(postRepository.findPageItems(any<Pageable>()))
            .willReturn(PageImpl(items, PageRequest.of(1, 2), 5))
        val response = service.list(requested)
        assertEquals(items, response.content)
        assertEquals(1, response.page)
        assertEquals(2, response.size)
        assertEquals(5L, response.totalElements)
        // 응답만으로 정렬을 알 수 없어 저장소에 전달된 정렬과 페이지를 확인한다.
        val captor = argumentCaptor<Pageable>()
        verify(postRepository).findPageItems(captor.capture())
        assertEquals(1, captor.firstValue.pageNumber)
        assertEquals(2, captor.firstValue.pageSize)
        assertEquals(Sort.Direction.ASC, captor.firstValue.sort.getOrderFor("title")?.direction)
        assertEquals(Sort.Direction.ASC, captor.firstValue.sort.getOrderFor("id")?.direction)
    }

    @Test
    fun oneMapsEntityToDto() {
        given(postRepository.findById(10L)).willReturn(Optional.of(post(10L, "hello", "world")))
        assertEquals(PostResponse(10L, "hello", "shop01"), service.one(10L))
    }

    @Test
    fun missingPostThrowsNotFound() {
        given(postRepository.findById(99L)).willReturn(Optional.empty())
        val ex = assertThrows(NotFoundException::class.java) { service.one(99L) }
        assertEquals("post missing", ex.message)
    }

    @Test
    // 실습 회원 shop01이 연결되고 저장소가 반환한 id를 응답에 쓰는지 확인한다.
    fun createUsesShop01AndSavedId() {
        given(memberRepository.findByLoginId("shop01")).willReturn(shop01)
        // 받은 객체를 꺼내 id를 채운 뒤 돌려주어 저장 결과를 대신한다.
        given(postRepository.save(any<Post>())).willAnswer { invocation ->
            invocation.getArgument<Post>(0).apply { id = 42L }
        }
        assertEquals(PostResponse(42L, "new", "shop01"), service.create(PostCreateRequest("new", "body")))
        val captor = argumentCaptor<Post>()
        verify(postRepository).save(captor.capture())
        // 값만 비교하기보다 저장소가 돌려준 바로 그 회원 객체를 연결했는지 확인한다.
        assertSame(shop01, captor.firstValue.member)
        assertEquals("new", captor.firstValue.title)
        assertEquals("body", captor.firstValue.body)
    }

    @Test
    // 기본 작성자가 없을 때 저장소의 save()를 호출하지 않는지 확인한다.
    fun missingWriterPreventsSave() {
        given(memberRepository.findByLoginId("shop01")).willReturn(null)
        assertThrows(NoSuchElementException::class.java) {
            service.create(PostCreateRequest("title", "body"))
        }
        verify(postRepository, never()).save(any<Post>())
    }

    @Test
    fun deleteRemovesFoundEntity() {
        val found = post(3L, "delete", "body")
        given(postRepository.findById(3L)).willReturn(Optional.of(found))
        service.delete(3L)
        verify(postRepository).delete(found)
    }

    @Test
    // 없는 글이면 예외로 종료하고 delete까지 진행하지 않는지 확인한다.
    fun missingDeleteDoesNotCallRepositoryDelete() {
        given(postRepository.findById(99L)).willReturn(Optional.empty())
        assertThrows(NotFoundException::class.java) { service.delete(99L) }
        verify(postRepository, never()).delete(any<Post>())
    }

    private fun post(id: Long, title: String, body: String): Post =
        Post(member = shop01, title = title, body = body).apply { this.id = id }
}

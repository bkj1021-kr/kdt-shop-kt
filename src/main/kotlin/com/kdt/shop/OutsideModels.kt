package com.kdt.shop

// 외부 JSON과 우리 API의 응답 모델을 구분한다.
data class OutSidePost(val userId: Int, val id: Int, val title: String?, val body: String?)

data class OutsideTitle(val title: String)
data class OutSideReference(val id: Int, val title: String, val body: String)
data class OutSideReferenceItem(val id: Int, val title: String)
data class PostReferenceResponse(val post: PostResponse, val reference: OutSideReference)
data class PostReferencesResponse(val post: PostResponse, val references: List<OutSideReferenceItem>)
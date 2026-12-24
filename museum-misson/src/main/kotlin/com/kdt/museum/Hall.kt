package com.kdt.museum

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "museum_hall")
class Hall(code: String, displayName: String) {
    // MySQL이 번호를 발급하기 전에는 id가 없다.
    @field:Id
    @field:GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
        internal set

    @field:Column(nullable = false, unique = true, length = 16)
    var code: String = code
        protected set

    @field:Column(name = "display_name", nullable = false, length = 40)
    var displayName: String = displayName
        protected set
}
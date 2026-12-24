package com.kdt.museum

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table

@Entity
@Table(name = "museum_exhibit")
class Exhibit(hall: Hall, name: String, description: String) {
    @field:Id
    @field:GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
        internal set

    // 객체에는 전시실을, DB의 hall_id에는 그 전시실의 기본 키를 저장한다.
    @field:ManyToOne(fetch = FetchType.LAZY)
    @field:JoinColumn(name = "hall_id", nullable = false)
    var hall: Hall = hall
        protected set

    @field:Column(nullable = false, length = 40)
    var name: String = name
        protected set

    @field:Column(nullable = false, length = 160)
    var description: String = description
        protected set
}
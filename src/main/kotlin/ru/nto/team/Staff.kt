package ru.nto.team

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.validation.constraints.Pattern

// TODO: connect this class to staff using JPA; id is generated, code is unique.
@Entity
@Table(name = "staff")
class Staff(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long,

    @field:Pattern(regexp = "^[A-Za-z0-9]{4}$")
    @Column(name = "code", unique = true, nullable = false)
    var code: String,

    @Column(name = "full_name", nullable = false)
    var fullName: String
)
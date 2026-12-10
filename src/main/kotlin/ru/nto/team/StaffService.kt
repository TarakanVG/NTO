package ru.nto.team

import org.springframework.stereotype.Service

@Service
class StaffService(private val staff: StaffRepository) {
    fun profile(code: String): ProfileDto {
        RequestValidation.validStaffCode(code)
        val person = staff.findByCode(code) ?: throw UnauthorizedStaffCode()

        return ProfileDto(
            name = person.fullName
        )
    }

}

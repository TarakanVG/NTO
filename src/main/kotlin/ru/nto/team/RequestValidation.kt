package ru.nto.team

import java.time.LocalDateTime

// TODO: normalization, strict date parsing and collecting all available field errors.
object RequestValidation{

    fun validStaffCode(code: String?){
        if(code == null||!(Regex("^[A-Za-z0-9]{4}$").matches(code))){
            throw InvalidStaffCode()
        }
    }

    fun normalizeRequest(request: CreateRequestBody): CreateRequestBody{
        return CreateRequestBody(
            request.fullName?.trim(),
            request.phone?.trim(),
            request.organization?.trim()?.ifEmpty { null },
            request.purpose?.trim(),
            request.validFrom?.trim(),
            request.validTo?.trim()
        )
    }

    fun normalizeDecision(request: DecisionBody): DecisionBody {
        return DecisionBody(request.status?.trim(), request.comment?.trim())
    }

    fun checkRequest(request: CreateRequestBody, now: LocalDateTime){
        val reasons: MutableMap<String, String> = mutableMapOf()
        reasons.putAll(checkFullName(request.fullName))
        reasons.putAll(checkPhone(request.phone))
        reasons.putAll(checkOrganization(request.organization))
        reasons.putAll(checkPurpose(request.purpose))
        reasons.putAll(checkValidationPeriod(request.validFrom, request.validTo, now))
        if(reasons.isNotEmpty()) {
            throw ValidErrors(reasons)
        }
    }
    fun checkDecision(request: DecisionBody) {
        val reasons = mutableMapOf<String, String>()
        val parsed = RequestStatus.entries.firstOrNull { it.name == request.status }

        if (parsed != RequestStatus.APPROVED && parsed != RequestStatus.REJECTED) {
            reasons["status"] = "Invalid target status"
        } else if (parsed == RequestStatus.REJECTED && (request.comment.isNullOrEmpty() || request.comment.length > 500)) {
            reasons["comment"] = "Invalid comment length"
        }
        if (reasons.isNotEmpty()) {throw ValidErrors(reasons)}
    }


    private fun checkFullName(fullName: String?): Map<String, String> {
        if(fullName == null || fullName.length < 5 || fullName.length > 150){
            return mapOf("fullName" to "Invalid length of full name")
        }
        return mapOf()
    }

    private fun checkPhone(phone: String?): Map<String, String> {
        if(phone == null || !Regex("^\\+7[0-9]{10}$").matches(phone)){
            return mapOf("phone" to "Phone number is invalid")
        }
        return mapOf()
    }
    private fun checkOrganization(organization: String?): Map<String, String> {
        if(organization != null && organization.length > 150){
            return mapOf("organization" to "Organization length is too long")
        }
        return mapOf()
    }
    private fun checkPurpose(purpose: String?): Map<String, String> {
        if(purpose == null || purpose.length < 5 || purpose.length > 200){
            return mapOf("purpose" to "Invalid length of purpose")
        }
        return mapOf()
    }
    private fun checkValidationPeriod(validFrom: String?, validTo: String?, now: LocalDateTime): Map<String, String> {
        val periodReasons: MutableMap<String, String> = mutableMapOf()
        var parsedFrom: LocalDateTime? = null
        var parsedTo: LocalDateTime?
        if(validFrom != null && Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}$").matches(validFrom)) {
            try {
                parsedFrom = LocalDateTime.parse(validFrom)
                if (parsedFrom.isBefore(now)) {
                    periodReasons["validFrom"] = "ValidFrom is before than current moment"
                }
            } catch (_: RuntimeException) {
                periodReasons["validFrom"] = "ValidFrom is incorrect format"
            }
        } else{
            periodReasons["validFrom"] = "ValidFrom is incorrect format"
        }
        if(validTo != null && Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}$").matches(validTo)) {
            try {
                parsedTo = LocalDateTime.parse(validTo)
                if (parsedFrom != null && (!parsedTo.toLocalDate().equals(parsedFrom.toLocalDate())||!parsedTo.isAfter(parsedFrom))) {
                    periodReasons["validTo"] = "ValidTo date is not the same with validFrom or ValidTo is before validFrom"
                }
            } catch (_: RuntimeException) {
                periodReasons["validTo"] = "ValidTo is incorrect format"
            }
        } else{
            periodReasons["validTo"] = "ValidTo is incorrect format"
        }
        return periodReasons
    }
    fun parseDate(date: String): LocalDateTime {
        return formatDate(LocalDateTime.parse(date))
    }
    fun formatDate(parsedDate: LocalDateTime): LocalDateTime{
        return parsedDate.minusNanos(parsedDate.nano.toLong())
    }
}


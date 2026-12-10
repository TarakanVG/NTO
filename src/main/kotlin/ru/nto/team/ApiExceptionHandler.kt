package ru.nto.team

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException

// TODO: implement domain errors and validation errors. This only makes unfinished routes usable.
sealed class ApiException(val status: HttpStatus, message: String) : RuntimeException(message)

@RestControllerAdvice
class ApiExceptionHandler {
    @ExceptionHandler(ApiException::class)
    fun unfinished(error: ApiException): ResponseEntity<Map<String, String>> =
        ResponseEntity.status(error.status).body(mapOf("error" to error.message!!))

    @ExceptionHandler(ValidErrors::class)
    fun validErrors(errors: ValidErrors): ResponseEntity<Map<String, Map<String, String>>> =
        ResponseEntity.status(HttpStatus.BAD_REQUEST).body(mapOf("errors" to errors.errors))

    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun typeMismatch(): ResponseEntity<Map<String, String>> =
        ResponseEntity.status(HttpStatus.NOT_FOUND).body(mapOf("error" to "Request not found"))
}

class InvalidStaffCode: ApiException(status = HttpStatus.BAD_REQUEST, "Invalid code format")
class InvalidStatus: ApiException(status = HttpStatus.BAD_REQUEST, "Invalid status")
class UnauthorizedStaffCode: ApiException(status = HttpStatus.UNAUTHORIZED, "Unauthorized")
class RequestNotFound: ApiException(status = HttpStatus.NOT_FOUND, "Request not found")
class InvalidStatusAction: ApiException(status = HttpStatus.CONFLICT, "Invalid status transition")
class DuplicateRequest: ApiException(status = HttpStatus.CONFLICT, "Duplicate request")

class ValidErrors(val errors: Map<String, String>): RuntimeException("")

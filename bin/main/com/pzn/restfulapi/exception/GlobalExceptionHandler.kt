package com.pzn.restfulapi.exception

import com.pzn.restfulapi.model.WebResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

/**
 * GlobalExceptionHandler - menangani semua exception secara terpusat.
 *
 * Setiap exception akan dikonversi ke format WebResponse yang konsisten:
 * { "errors": "pesan error" }
 */
@RestControllerAdvice
class GlobalExceptionHandler {

    /**
     * Menangani ValidationException (HTTP 400).
     * Terjadi saat validasi manual gagal (misal: username sudah terdaftar).
     */
    @ExceptionHandler(ValidationException::class)
    fun handleValidationException(e: ValidationException): ResponseEntity<WebResponse<String>> {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(WebResponse(errors = e.message))
    }

    /**
     * Menangani NotFoundException (HTTP 404).
     * Terjadi saat data yang dicari tidak ada di database.
     */
    @ExceptionHandler(NotFoundException::class)
    fun handleNotFoundException(e: NotFoundException): ResponseEntity<WebResponse<String>> {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(WebResponse(errors = e.message))
    }

    /**
     * Menangani UnauthorizedException (HTTP 401).
     * Terjadi saat token tidak valid atau tidak ada.
     */
    @ExceptionHandler(UnauthorizedException::class)
    fun handleUnauthorizedException(e: UnauthorizedException): ResponseEntity<WebResponse<String>> {
        return ResponseEntity
            .status(HttpStatus.UNAUTHORIZED)
            .body(WebResponse(errors = e.message))
    }

    /**
     * Menangani MethodArgumentNotValidException (HTTP 400).
     * Terjadi saat validasi @Valid pada request body gagal (anotasi Jakarta Validation).
     * Semua pesan error digabungkan menjadi satu string.
     */
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleMethodArgumentNotValidException(e: MethodArgumentNotValidException): ResponseEntity<WebResponse<String>> {
        val errors = e.bindingResult.fieldErrors
            .joinToString(", ") { "${it.field}: ${it.defaultMessage}" }
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(WebResponse(errors = errors))
    }

    /**
     * Menangani semua exception yang tidak tertangani lainnya (HTTP 500).
     */
    @ExceptionHandler(Exception::class)
    fun handleGeneralException(e: Exception): ResponseEntity<WebResponse<String>> {
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(WebResponse(errors = e.message ?: "Internal server error"))
    }
}

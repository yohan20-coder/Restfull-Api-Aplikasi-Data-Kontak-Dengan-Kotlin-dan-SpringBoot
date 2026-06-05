package com.pzn.restfulapi.exception

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

/**
 * Exception yang dilempar saat validasi data request gagal.
 * Akan menghasilkan HTTP 400 Bad Request.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
class ValidationException(message: String) : RuntimeException(message)

/**
 * Exception yang dilempar saat resource tidak ditemukan.
 * Akan menghasilkan HTTP 404 Not Found.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
class NotFoundException(message: String) : RuntimeException(message)

/**
 * Exception yang dilempar saat user tidak terautentikasi.
 * Akan menghasilkan HTTP 401 Unauthorized.
 */
@ResponseStatus(HttpStatus.UNAUTHORIZED)
class UnauthorizedException(message: String = "Unauthorized") : RuntimeException(message)

package com.pzn.restfulapi.security

import com.pzn.restfulapi.entity.User
import com.pzn.restfulapi.exception.UnauthorizedException
import com.pzn.restfulapi.repository.UserRepository
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.stereotype.Component
import org.springframework.web.method.HandlerMethod
import org.springframework.web.servlet.HandlerInterceptor

/**
 * AuthHandlerInterceptor - Interceptor untuk autentikasi berbasis token.
 *
 * Cara kerja:
 * 1. Setiap request yang masuk dicek apakah handler method-nya membutuhkan autentikasi.
 * 2. Jika ada anotasi @Auth (ditandai dengan parameter bertipe User), token di-validasi.
 * 3. Token diambil dari header "Authorization".
 * 4. User yang ditemukan di-set ke request attribute "user" agar bisa dipakai di controller.
 *
 * Endpoint yang tidak membutuhkan auth:
 * - POST /api/users (register)
 * - POST /api/users/login
 */
@Component
class AuthHandlerInterceptor(
    private val userRepository: UserRepository
) : HandlerInterceptor {

    override fun preHandle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        handler: Any
    ): Boolean {
        // Hanya proses HandlerMethod (bukan static resource, dll)
        if (handler !is HandlerMethod) return true

        // Cek apakah method memiliki parameter bertipe User
        // Ini adalah cara kita menandai endpoint yang butuh autentikasi
        val needsAuth = handler.methodParameters.any { it.parameterType == User::class.java }
        if (!needsAuth) return true

        // Ambil token dari header Authorization
        val token = request.getHeader("Authorization")
            ?: throw UnauthorizedException("Unauthorized")

        // Cari user berdasarkan token di database
        val user = userRepository.findByToken(token)
            .orElseThrow { UnauthorizedException("Unauthorized") }

        // Simpan user ke request attribute agar bisa diakses di controller
        request.setAttribute("user", user)
        return true
    }
}

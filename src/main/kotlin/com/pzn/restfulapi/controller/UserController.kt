package com.pzn.restfulapi.controller

import com.pzn.restfulapi.entity.User
import com.pzn.restfulapi.model.*
import com.pzn.restfulapi.service.UserService
import jakarta.validation.Valid
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.*

/**
 * UserController - Endpoint untuk manajemen user.
 *
 * Endpoint:
 * - POST   /api/users          : Register (tidak butuh token)
 * - POST   /api/users/login    : Login (tidak butuh token)
 * - GET    /api/users/current  : Get profil (butuh token)
 * - PATCH  /api/users/current  : Update profil (butuh token)
 * - DELETE /api/users/logout   : Logout (butuh token)
 *
 * Untuk endpoint yang butuh autentikasi, parameter `user: User`
 * secara otomatis di-inject oleh UserArgumentResolver (hasil dari validasi token
 * di AuthHandlerInterceptor).
 */
@RestController
@RequestMapping("/api/users")
class UserController(
    private val userService: UserService
) {

    /**
     * Register user baru.
     * Tidak membutuhkan autentikasi.
     */
    @PostMapping(
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun register(@Valid @RequestBody request: RegisterUserRequest): WebResponse<UserResponse> {
        val response = userService.register(request)
        return WebResponse(data = response)
    }

    /**
     * Login user.
     * Mengembalikan token yang harus disertakan di header Authorization untuk request berikutnya.
     * Tidak membutuhkan autentikasi.
     */
    @PostMapping(
        path = ["/login"],
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun login(@Valid @RequestBody request: LoginUserRequest): WebResponse<TokenResponse> {
        val response = userService.login(request)
        return WebResponse(data = response)
    }

    /**
     * Ambil profil user yang sedang login.
     * Membutuhkan token di header Authorization.
     * Parameter `user` diisi otomatis oleh UserArgumentResolver.
     */
    @GetMapping(
        path = ["/current"],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun getUser(user: User): WebResponse<UserResponse> {
        val response = userService.getUser(user)
        return WebResponse(data = response)
    }

    /**
     * Update profil user (nama dan/atau password).
     * Membutuhkan token di header Authorization.
     */
    @PatchMapping(
        path = ["/current"],
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun updateUser(
        user: User,
        @Valid @RequestBody request: UpdateUserRequest
    ): WebResponse<UserResponse> {
        val response = userService.update(user, request)
        return WebResponse(data = response)
    }

    /**
     * Logout user (menghapus token dari database).
     * Membutuhkan token di header Authorization.
     */
    @DeleteMapping(
        path = ["/logout"],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun logout(user: User): WebResponse<String> {
        userService.logout(user)
        return WebResponse(data = "OK")
    }
}

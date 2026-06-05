package com.pzn.restfulapi.service

import com.pzn.restfulapi.entity.User
import com.pzn.restfulapi.exception.NotFoundException
import com.pzn.restfulapi.exception.UnauthorizedException
import com.pzn.restfulapi.exception.ValidationException
import com.pzn.restfulapi.model.*
import com.pzn.restfulapi.repository.UserRepository
import org.springframework.security.crypto.bcrypt.BCrypt
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

/**
 * UserService - Business logic untuk operasi user.
 *
 * Berisi:
 * - register  : Daftar user baru
 * - login     : Login dan dapatkan token
 * - getUser   : Ambil profil user yang sedang login
 * - update    : Update nama atau password
 * - logout    : Hapus token (logout)
 */
@Service
class UserService(
    private val userRepository: UserRepository
) {

    /**
     * Register user baru.
     *
     * Alur:
     * 1. Cek apakah username sudah terdaftar
     * 2. Hash password dengan BCrypt
     * 3. Simpan ke database
     */
    @Transactional
    fun register(request: RegisterUserRequest): UserResponse {
        // Cek username sudah ada
        if (userRepository.existsById(request.username)) {
            throw ValidationException("Username already registered")
        }

        val user = User(
            username = request.username,
            password = BCrypt.hashpw(request.password, BCrypt.gensalt()),
            name = request.name
        )

        userRepository.save(user)

        return UserResponse(
            username = user.username,
            name = user.name
        )
    }

    /**
     * Login user.
     *
     * Alur:
     * 1. Cari user berdasarkan username
     * 2. Verifikasi password dengan BCrypt
     * 3. Generate token UUID baru
     * 4. Simpan token ke database
     * 5. Return token
     */
    @Transactional
    fun login(request: LoginUserRequest): TokenResponse {
        val user = userRepository.findById(request.username)
            .orElseThrow { ValidationException("Username or password wrong") }

        if (!BCrypt.checkpw(request.password, user.password)) {
            throw ValidationException("Username or password wrong")
        }

        // Generate token unik menggunakan UUID
        user.token = UUID.randomUUID().toString()
        userRepository.save(user)

        return TokenResponse(token = user.token!!)
    }

    /**
     * Ambil data user yang sedang login.
     * User sudah divalidasi oleh AuthHandlerInterceptor.
     */
    fun getUser(user: User): UserResponse {
        return UserResponse(
            username = user.username,
            name = user.name
        )
    }

    /**
     * Update profil user (nama dan/atau password).
     * Semua field opsional, hanya field yang diisi yang diupdate.
     */
    @Transactional
    fun update(user: User, request: UpdateUserRequest): UserResponse {
        request.name?.let { user.name = it }
        request.password?.let { user.password = BCrypt.hashpw(it, BCrypt.gensalt()) }

        userRepository.save(user)

        return UserResponse(
            username = user.username,
            name = user.name
        )
    }

    /**
     * Logout user dengan menghapus token dari database.
     * Setelah logout, token lama tidak bisa digunakan lagi.
     */
    @Transactional
    fun logout(user: User) {
        user.token = null
        userRepository.save(user)
    }
}

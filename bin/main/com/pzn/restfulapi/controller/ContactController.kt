package com.pzn.restfulapi.controller

import com.pzn.restfulapi.entity.User
import com.pzn.restfulapi.model.*
import com.pzn.restfulapi.service.ContactService
import jakarta.validation.Valid
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.*

/**
 * ContactController - Endpoint untuk manajemen kontak.
 *
 * Semua endpoint membutuhkan autentikasi (token di header Authorization).
 *
 * Endpoint:
 * - POST   /api/contacts        : Buat kontak baru
 * - GET    /api/contacts/:id    : Ambil satu kontak
 * - PUT    /api/contacts/:id    : Update kontak
 * - DELETE /api/contacts/:id    : Hapus kontak
 * - GET    /api/contacts        : Cari kontak (dengan filter & paginasi)
 */
@RestController
@RequestMapping("/api/contacts")
class ContactController(
    private val contactService: ContactService
) {

    /**
     * Membuat kontak baru.
     */
    @PostMapping(
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun create(
        user: User,
        @Valid @RequestBody request: CreateContactRequest
    ): WebResponse<ContactResponse> {
        val response = contactService.create(user, request)
        return WebResponse(data = response)
    }

    /**
     * Mengambil satu kontak berdasarkan id.
     * Hanya bisa akses kontak milik sendiri.
     */
    @GetMapping(
        path = ["/{contactId}"],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun get(
        user: User,
        @PathVariable contactId: Long
    ): WebResponse<ContactResponse> {
        val response = contactService.get(user, contactId)
        return WebResponse(data = response)
    }

    /**
     * Mengupdate kontak berdasarkan id.
     */
    @PutMapping(
        path = ["/{contactId}"],
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun update(
        user: User,
        @PathVariable contactId: Long,
        @Valid @RequestBody request: UpdateContactRequest
    ): WebResponse<ContactResponse> {
        val response = contactService.update(user, contactId, request)
        return WebResponse(data = response)
    }

    /**
     * Menghapus kontak berdasarkan id.
     */
    @DeleteMapping(
        path = ["/{contactId}"],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun delete(
        user: User,
        @PathVariable contactId: Long
    ): WebResponse<String> {
        contactService.delete(user, contactId)
        return WebResponse(data = "OK")
    }

    /**
     * Mencari kontak dengan filter dan paginasi.
     *
     * Query params:
     * - name  : Cari di firstName/lastName (LIKE)
     * - email : Cari di email (LIKE)
     * - phone : Cari di phone (LIKE)
     * - page  : Halaman (default: 1)
     * - size  : Jumlah per halaman (default: 10)
     */
    @GetMapping(
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun search(
        user: User,
        @RequestParam(required = false) name: String?,
        @RequestParam(required = false) email: String?,
        @RequestParam(required = false) phone: String?,
        @RequestParam(defaultValue = "1") page: Int,
        @RequestParam(defaultValue = "10") size: Int
    ): PagingResponse<ContactResponse> {
        val request = SearchContactRequest(
            name = name,
            email = email,
            phone = phone,
            page = page,
            size = size
        )
        return contactService.search(user, request)
    }
}

package com.pzn.restfulapi.controller

import com.pzn.restfulapi.entity.User
import com.pzn.restfulapi.model.*
import com.pzn.restfulapi.service.AddressService
import jakarta.validation.Valid
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.*

/**
 * AddressController - Endpoint untuk manajemen alamat kontak.
 *
 * Semua endpoint membutuhkan autentikasi (token di header Authorization).
 * Semua endpoint berada di bawah context /api/contacts/:contactId/addresses
 *
 * Endpoint:
 * - POST   /api/contacts/:contactId/addresses              : Buat alamat baru
 * - GET    /api/contacts/:contactId/addresses/:addressId   : Ambil satu alamat
 * - PUT    /api/contacts/:contactId/addresses/:addressId   : Update alamat
 * - DELETE /api/contacts/:contactId/addresses/:addressId   : Hapus alamat
 * - GET    /api/contacts/:contactId/addresses              : List semua alamat kontak
 */
@RestController
@RequestMapping("/api/contacts/{contactId}/addresses")
class AddressController(
    private val addressService: AddressService
) {

    /**
     * Membuat alamat baru untuk suatu kontak.
     */
    @PostMapping(
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun create(
        user: User,
        @PathVariable contactId: Long,
        @Valid @RequestBody request: CreateAddressRequest
    ): WebResponse<AddressResponse> {
        val response = addressService.create(user, contactId, request)
        return WebResponse(data = response)
    }

    /**
     * Mengambil satu alamat berdasarkan id.
     */
    @GetMapping(
        path = ["/{addressId}"],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun get(
        user: User,
        @PathVariable contactId: Long,
        @PathVariable addressId: Long
    ): WebResponse<AddressResponse> {
        val response = addressService.get(user, contactId, addressId)
        return WebResponse(data = response)
    }

    /**
     * Mengupdate alamat berdasarkan id.
     */
    @PutMapping(
        path = ["/{addressId}"],
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun update(
        user: User,
        @PathVariable contactId: Long,
        @PathVariable addressId: Long,
        @Valid @RequestBody request: UpdateAddressRequest
    ): WebResponse<AddressResponse> {
        val response = addressService.update(user, contactId, addressId, request)
        return WebResponse(data = response)
    }

    /**
     * Menghapus alamat berdasarkan id.
     */
    @DeleteMapping(
        path = ["/{addressId}"],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun delete(
        user: User,
        @PathVariable contactId: Long,
        @PathVariable addressId: Long
    ): WebResponse<String> {
        addressService.delete(user, contactId, addressId)
        return WebResponse(data = "OK")
    }

    /**
     * Mengambil semua alamat milik suatu kontak.
     */
    @GetMapping(
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun list(
        user: User,
        @PathVariable contactId: Long
    ): WebResponse<List<AddressResponse>> {
        val responses = addressService.list(user, contactId)
        return WebResponse(data = responses)
    }
}

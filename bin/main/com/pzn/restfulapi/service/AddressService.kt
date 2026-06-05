package com.pzn.restfulapi.service

import com.pzn.restfulapi.entity.Address
import com.pzn.restfulapi.entity.User
import com.pzn.restfulapi.exception.NotFoundException
import com.pzn.restfulapi.model.*
import com.pzn.restfulapi.repository.AddressRepository
import com.pzn.restfulapi.repository.ContactRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * AddressService - Business logic untuk operasi alamat.
 *
 * Semua operasi memverifikasi bahwa:
 * 1. Contact ada dan milik user yang sedang login
 * 2. Address ada dan milik contact yang dituju
 */
@Service
class AddressService(
    private val contactRepository: ContactRepository,
    private val addressRepository: AddressRepository
) {

    /**
     * Membuat alamat baru untuk suatu kontak.
     */
    @Transactional
    fun create(user: User, contactId: Long, request: CreateAddressRequest): AddressResponse {
        val contact = contactRepository.findByIdAndUserUsername(contactId, user.username)
            .orElseThrow { NotFoundException("Contact is not found") }

        val address = Address(
            street = request.street,
            city = request.city,
            province = request.province,
            country = request.country,
            postalCode = request.postalCode,
            contact = contact
        )

        addressRepository.save(address)
        return toResponse(address)
    }

    /**
     * Mengambil satu alamat berdasarkan id.
     */
    @Transactional(readOnly = true)
    fun get(user: User, contactId: Long, addressId: Long): AddressResponse {
        // Validasi contact milik user
        contactRepository.findByIdAndUserUsername(contactId, user.username)
            .orElseThrow { NotFoundException("Contact is not found") }

        // Validasi address milik contact
        val address = addressRepository.findByIdAndContactId(addressId, contactId)
            .orElseThrow { NotFoundException("Address is not found") }

        return toResponse(address)
    }

    /**
     * Mengupdate data alamat.
     */
    @Transactional
    fun update(user: User, contactId: Long, addressId: Long, request: UpdateAddressRequest): AddressResponse {
        // Validasi contact milik user
        contactRepository.findByIdAndUserUsername(contactId, user.username)
            .orElseThrow { NotFoundException("Contact is not found") }

        // Validasi address milik contact
        val address = addressRepository.findByIdAndContactId(addressId, contactId)
            .orElseThrow { NotFoundException("Address is not found") }

        address.street = request.street
        address.city = request.city
        address.province = request.province
        address.country = request.country
        address.postalCode = request.postalCode

        addressRepository.save(address)
        return toResponse(address)
    }

    /**
     * Menghapus alamat.
     */
    @Transactional
    fun delete(user: User, contactId: Long, addressId: Long) {
        // Validasi contact milik user
        contactRepository.findByIdAndUserUsername(contactId, user.username)
            .orElseThrow { NotFoundException("Contact is not found") }

        // Validasi address milik contact
        val address = addressRepository.findByIdAndContactId(addressId, contactId)
            .orElseThrow { NotFoundException("Address is not found") }

        addressRepository.delete(address)
    }

    /**
     * Mengambil semua alamat milik suatu kontak.
     */
    @Transactional(readOnly = true)
    fun list(user: User, contactId: Long): List<AddressResponse> {
        // Validasi contact milik user
        contactRepository.findByIdAndUserUsername(contactId, user.username)
            .orElseThrow { NotFoundException("Contact is not found") }

        return addressRepository.findAllByContactId(contactId)
            .map { toResponse(it) }
    }

    // Helper: konversi Address entity ke AddressResponse DTO
    private fun toResponse(address: Address): AddressResponse {
        return AddressResponse(
            id = address.id,
            street = address.street,
            city = address.city,
            province = address.province,
            country = address.country,
            postalCode = address.postalCode
        )
    }
}

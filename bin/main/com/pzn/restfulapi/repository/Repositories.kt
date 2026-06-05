package com.pzn.restfulapi.repository

import com.pzn.restfulapi.entity.User
import com.pzn.restfulapi.entity.Contact
import com.pzn.restfulapi.entity.Address
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.stereotype.Repository
import java.util.Optional

/**
 * UserRepository - akses data untuk entity User.
 * Extends JpaRepository untuk operasi CRUD standar.
 */
@Repository
interface UserRepository : JpaRepository<User, String> {
    /**
     * Mencari user berdasarkan token autentikasi.
     * Digunakan oleh AuthHandlerInterceptor untuk validasi token di setiap request.
     */
    fun findByToken(token: String): Optional<User>
}

/**
 * ContactRepository - akses data untuk entity Contact.
 * Extends JpaSpecificationExecutor untuk mendukung dynamic query (search dengan Criteria API).
 */
@Repository
interface ContactRepository : JpaRepository<Contact, Long>, JpaSpecificationExecutor<Contact> {
    /**
     * Mencari kontak berdasarkan id DAN username pemiliknya.
     * Memastikan user hanya bisa akses kontak miliknya sendiri.
     */
    fun findByIdAndUserUsername(id: Long, username: String): Optional<Contact>
}

/**
 * AddressRepository - akses data untuk entity Address.
 */
@Repository
interface AddressRepository : JpaRepository<Address, Long> {
    /**
     * Mencari alamat berdasarkan id DAN contact id.
     * Memastikan alamat yang diakses memang milik contact yang dituju.
     */
    fun findByIdAndContactId(id: Long, contactId: Long): Optional<Address>

    /**
     * Mengambil semua alamat dari suatu kontak.
     */
    fun findAllByContactId(contactId: Long): List<Address>
}

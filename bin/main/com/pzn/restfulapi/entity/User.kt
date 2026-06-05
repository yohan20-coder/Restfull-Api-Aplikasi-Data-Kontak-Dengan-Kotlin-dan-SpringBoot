package com.pzn.restfulapi.entity

import jakarta.persistence.*

/**
 * Entity User - merepresentasikan tabel `users` di database MySQL.
 *
 * Kolom:
 * - username : Primary key, unik, max 100 karakter
 * - password : Disimpan dalam bentuk bcrypt hash
 * - name     : Nama lengkap user
 * - token    : Token autentikasi (nullable, diisi saat login)
 *
 * Relasi:
 * - OneToMany ke Contact (satu user bisa punya banyak kontak)
 */
@Entity
@Table(name = "users")
data class User(

    @Id
    @Column(name = "username", length = 100)
    var username: String = "",

    @Column(name = "password", nullable = false)
    var password: String = "",

    @Column(name = "name", length = 100, nullable = false)
    var name: String = "",

    @Column(name = "token", unique = true)
    var token: String? = null,

    @OneToMany(mappedBy = "user", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    var contacts: MutableList<Contact> = mutableListOf()
)

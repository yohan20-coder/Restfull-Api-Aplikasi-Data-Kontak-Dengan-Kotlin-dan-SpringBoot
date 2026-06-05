package com.pzn.restfulapi.entity

import jakarta.persistence.*

/**
 * Entity Contact - merepresentasikan tabel `contacts` di database MySQL.
 *
 * Kolom:
 * - id         : Auto increment primary key
 * - firstName  : Nama depan (wajib)
 * - lastName   : Nama belakang (opsional)
 * - email      : Email (opsional, harus format valid)
 * - phone      : Nomor telepon (opsional)
 * - user       : ManyToOne ke User (pemilik kontak)
 *
 * Relasi:
 * - ManyToOne ke User
 * - OneToMany ke Address
 */
@Entity
@Table(name = "contacts")
data class Contact(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long = 0,

    @Column(name = "first_name", length = 100, nullable = false)
    var firstName: String = "",

    @Column(name = "last_name", length = 100)
    var lastName: String? = null,

    @Column(name = "email", length = 150)
    var email: String? = null,

    @Column(name = "phone", length = 20)
    var phone: String? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "username", referencedColumnName = "username")
    var user: User = User(),

    @OneToMany(mappedBy = "contact", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    var addresses: MutableList<Address> = mutableListOf()
)

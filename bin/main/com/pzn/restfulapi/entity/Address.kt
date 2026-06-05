package com.pzn.restfulapi.entity

import jakarta.persistence.*

/**
 * Entity Address - merepresentasikan tabel `addresses` di database MySQL.
 *
 * Kolom:
 * - id         : Auto increment primary key
 * - street     : Nama jalan (opsional)
 * - city       : Kota (opsional)
 * - province   : Provinsi (opsional)
 * - country    : Negara (wajib)
 * - postalCode : Kode pos (opsional)
 * - contact    : ManyToOne ke Contact (pemilik alamat)
 */
@Entity
@Table(name = "addresses")
data class Address(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long = 0,

    @Column(name = "street", length = 200)
    var street: String? = null,

    @Column(name = "city", length = 100)
    var city: String? = null,

    @Column(name = "province", length = 100)
    var province: String? = null,

    @Column(name = "country", length = 100, nullable = false)
    var country: String = "",

    @Column(name = "postal_code", length = 10)
    var postalCode: String? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contact_id", referencedColumnName = "id")
    var contact: Contact = Contact()
)

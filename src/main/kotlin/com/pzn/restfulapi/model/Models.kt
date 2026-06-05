package com.pzn.restfulapi.model

import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.validation.constraints.*

// ===========================
// GENERIC RESPONSE WRAPPER
// ===========================

/**
 * WebResponse adalah wrapper umum untuk semua response API.
 * - data  : berisi data sukses (bisa null)
 * - errors: berisi pesan error (bisa null)
 */
data class WebResponse<T>(
    val data: T? = null,
    val errors: String? = null
)

/**
 * PagingResponse digunakan untuk response dengan paginasi.
 */
data class PagingResponse<T>(
    val data: List<T>,
    val paging: PagingMetadata
)

data class PagingMetadata(
    val page: Int,
    @JsonProperty("total_page")
    val totalPage: Int,
    @JsonProperty("total_item")
    val totalItem: Long
)

// ===========================
// USER MODELS
// ===========================

/**
 * Request untuk registrasi user baru.
 * Validasi: username & name max 100 karakter, password max 100 karakter, semua wajib.
 */
data class RegisterUserRequest(
    @field:NotBlank(message = "Username tidak boleh kosong")
    @field:Size(max = 100, message = "Username maksimal 100 karakter")
    val username: String = "",

    @field:NotBlank(message = "Password tidak boleh kosong")
    @field:Size(max = 100, message = "Password maksimal 100 karakter")
    val password: String = "",

    @field:NotBlank(message = "Nama tidak boleh kosong")
    @field:Size(max = 100, message = "Nama maksimal 100 karakter")
    val name: String = ""
)

/**
 * Request untuk login user.
 */
data class LoginUserRequest(
    @field:NotBlank(message = "Username tidak boleh kosong")
    val username: String = "",

    @field:NotBlank(message = "Password tidak boleh kosong")
    val password: String = ""
)

/**
 * Request untuk update profil user (semua field opsional).
 */
data class UpdateUserRequest(
    @field:Size(max = 100, message = "Nama maksimal 100 karakter")
    val name: String? = null,

    @field:Size(max = 100, message = "Password maksimal 100 karakter")
    val password: String? = null
)

/**
 * Response data user (tidak menyertakan password & token).
 */
data class UserResponse(
    val username: String,
    val name: String
)

/**
 * Response khusus untuk login, berisi token autentikasi.
 */
data class TokenResponse(
    val token: String
)

// ===========================
// CONTACT MODELS
// ===========================

/**
 * Request untuk membuat kontak baru.
 * Validasi: firstName wajib, email harus format valid jika diisi.
 */
data class CreateContactRequest(
    @field:NotBlank(message = "First name tidak boleh kosong")
    @field:Size(max = 100, message = "First name maksimal 100 karakter")
    @JsonProperty("first_name")
    val firstName: String = "",

    @field:Size(max = 100, message = "Last name maksimal 100 karakter")
    @JsonProperty("last_name")
    val lastName: String? = null,

    @field:Email(message = "Format email tidak valid")
    @field:Size(max = 150, message = "Email maksimal 150 karakter")
    val email: String? = null,

    @field:Size(max = 20, message = "Phone maksimal 20 karakter")
    val phone: String? = null
)

/**
 * Request untuk update kontak (semua field bisa diubah).
 */
data class UpdateContactRequest(
    @field:NotBlank(message = "First name tidak boleh kosong")
    @field:Size(max = 100, message = "First name maksimal 100 karakter")
    @JsonProperty("first_name")
    val firstName: String = "",

    @field:Size(max = 100, message = "Last name maksimal 100 karakter")
    @JsonProperty("last_name")
    val lastName: String? = null,

    @field:Email(message = "Format email tidak valid")
    @field:Size(max = 150, message = "Email maksimal 150 karakter")
    val email: String? = null,

    @field:Size(max = 20, message = "Phone maksimal 20 karakter")
    val phone: String? = null
)

/**
 * Response data kontak.
 */
data class ContactResponse(
    val id: Long,
    @JsonProperty("first_name")
    val firstName: String,
    @JsonProperty("last_name")
    val lastName: String?,
    val email: String?,
    val phone: String?
)

/**
 * Parameter untuk pencarian kontak (semua opsional, mendukung paginasi).
 */
data class SearchContactRequest(
    val name: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val page: Int = 1,
    val size: Int = 10
)

// ===========================
// ADDRESS MODELS
// ===========================

/**
 * Request untuk membuat alamat baru.
 * Hanya country yang wajib diisi.
 */
data class CreateAddressRequest(
    @field:Size(max = 200, message = "Street maksimal 200 karakter")
    val street: String? = null,

    @field:Size(max = 100, message = "City maksimal 100 karakter")
    val city: String? = null,

    @field:Size(max = 100, message = "Province maksimal 100 karakter")
    val province: String? = null,

    @field:NotBlank(message = "Country tidak boleh kosong")
    @field:Size(max = 100, message = "Country maksimal 100 karakter")
    val country: String = "",

    @field:Size(max = 10, message = "Postal code maksimal 10 karakter")
    @JsonProperty("postal_code")
    val postalCode: String? = null
)

/**
 * Request untuk update alamat.
 */
data class UpdateAddressRequest(
    @field:Size(max = 200, message = "Street maksimal 200 karakter")
    val street: String? = null,

    @field:Size(max = 100, message = "City maksimal 100 karakter")
    val city: String? = null,

    @field:Size(max = 100, message = "Province maksimal 100 karakter")
    val province: String? = null,

    @field:NotBlank(message = "Country tidak boleh kosong")
    @field:Size(max = 100, message = "Country maksimal 100 karakter")
    val country: String = "",

    @field:Size(max = 10, message = "Postal code maksimal 10 karakter")
    @JsonProperty("postal_code")
    val postalCode: String? = null
)

/**
 * Response data alamat.
 */
data class AddressResponse(
    val id: Long,
    val street: String?,
    val city: String?,
    val province: String?,
    val country: String,
    @JsonProperty("postal_code")
    val postalCode: String?
)

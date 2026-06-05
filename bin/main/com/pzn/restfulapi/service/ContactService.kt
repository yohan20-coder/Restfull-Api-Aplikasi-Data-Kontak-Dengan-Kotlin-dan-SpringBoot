package com.pzn.restfulapi.service

import com.pzn.restfulapi.entity.Contact
import com.pzn.restfulapi.entity.User
import com.pzn.restfulapi.exception.NotFoundException
import com.pzn.restfulapi.model.*
import com.pzn.restfulapi.repository.ContactRepository
import jakarta.persistence.criteria.Predicate
import org.springframework.data.domain.PageRequest
import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * ContactService - Business logic untuk operasi kontak.
 *
 * Berisi:
 * - create : Membuat kontak baru
 * - get    : Mengambil satu kontak berdasarkan id
 * - update : Mengupdate data kontak
 * - delete : Menghapus kontak
 * - search : Mencari kontak dengan filter dan paginasi
 */
@Service
class ContactService(
    private val contactRepository: ContactRepository
) {

    /**
     * Membuat kontak baru milik user yang sedang login.
     */
    @Transactional
    fun create(user: User, request: CreateContactRequest): ContactResponse {
        val contact = Contact(
            firstName = request.firstName,
            lastName = request.lastName,
            email = request.email,
            phone = request.phone,
            user = user
        )

        contactRepository.save(contact)
        return toResponse(contact)
    }

    /**
     * Mengambil satu kontak berdasarkan id.
     * Memastikan kontak tersebut milik user yang sedang login.
     */
    @Transactional(readOnly = true)
    fun get(user: User, id: Long): ContactResponse {
        val contact = findContactOrThrow(id, user.username)
        return toResponse(contact)
    }

    /**
     * Mengupdate semua field kontak.
     */
    @Transactional
    fun update(user: User, id: Long, request: UpdateContactRequest): ContactResponse {
        val contact = findContactOrThrow(id, user.username)

        contact.firstName = request.firstName
        contact.lastName = request.lastName
        contact.email = request.email
        contact.phone = request.phone

        contactRepository.save(contact)
        return toResponse(contact)
    }

    /**
     * Menghapus kontak berdasarkan id.
     */
    @Transactional
    fun delete(user: User, id: Long) {
        val contact = findContactOrThrow(id, user.username)
        contactRepository.delete(contact)
    }

    /**
     * Mencari kontak dengan filter dinamis dan paginasi.
     *
     * Menggunakan JPA Criteria API (Specification) untuk membangun query dinamis:
     * - name  : Mencari di firstName ATAU lastName (LIKE %name%)
     * - email : Mencari di email (LIKE %email%)
     * - phone : Mencari di phone (LIKE %phone%)
     *
     * Paginasi menggunakan Pageable (page dimulai dari 0 di Spring, tapi API mulai dari 1).
     */
    @Transactional(readOnly = true)
    fun search(user: User, request: SearchContactRequest): PagingResponse<ContactResponse> {
        // Bangun Specification (dynamic query)
        val specification = Specification<Contact> { root, _, cb ->
            val predicates = mutableListOf<Predicate>()

            // Filter hanya kontak milik user ini
            predicates.add(cb.equal(root.get<String>("user").get<String>("username"), user.username))

            // Filter by name (first name atau last name)
            request.name?.let { name ->
                predicates.add(
                    cb.or(
                        cb.like(cb.lower(root.get("firstName")), "%${name.lowercase()}%"),
                        cb.like(cb.lower(root.get("lastName")), "%${name.lowercase()}%")
                    )
                )
            }

            // Filter by email
            request.email?.let { email ->
                predicates.add(cb.like(cb.lower(root.get("email")), "%${email.lowercase()}%"))
            }

            // Filter by phone
            request.phone?.let { phone ->
                predicates.add(cb.like(root.get("phone"), "%$phone%"))
            }

            cb.and(*predicates.toTypedArray())
        }

        // Spring JPA page dimulai dari 0, tapi request dari client mulai dari 1
        val pageable = PageRequest.of(request.page - 1, request.size)
        val page = contactRepository.findAll(specification, pageable)

        return PagingResponse(
            data = page.content.map { toResponse(it) },
            paging = PagingMetadata(
                page = request.page,
                totalPage = page.totalPages,
                totalItem = page.totalElements
            )
        )
    }

    // Helper: cari kontak atau lempar NotFoundException
    private fun findContactOrThrow(id: Long, username: String): Contact {
        return contactRepository.findByIdAndUserUsername(id, username)
            .orElseThrow { NotFoundException("Contact is not found") }
    }

    // Helper: konversi Contact entity ke ContactResponse DTO
    private fun toResponse(contact: Contact): ContactResponse {
        return ContactResponse(
            id = contact.id,
            firstName = contact.firstName,
            lastName = contact.lastName,
            email = contact.email,
            phone = contact.phone
        )
    }
}

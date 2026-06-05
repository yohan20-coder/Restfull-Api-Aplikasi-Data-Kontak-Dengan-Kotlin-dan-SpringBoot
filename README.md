# 📖 Spring Boot Kotlin RESTful API

API RESTful lengkap untuk manajemen **User**, **Contact**, dan **Address** menggunakan:
- **Spring Boot 3.2** + **Kotlin 1.9**
- **MySQL** (database)
- **Spring Data JPA** (ORM)
- **BCrypt** (hashing password)
- **CORS** (koneksi ke frontend)

---

## 📁 Struktur Project

```
src/main/kotlin/com/pzn/restfulapi/
├── RestfulApiApplication.kt          # Main entry point
├── config/
│   └── WebConfig.kt                  # Konfigurasi CORS, Interceptor, ArgumentResolver
├── controller/
│   ├── UserController.kt             # Endpoint /api/users
│   ├── ContactController.kt          # Endpoint /api/contacts
│   └── AddressController.kt          # Endpoint /api/contacts/:id/addresses
├── entity/
│   ├── User.kt                       # Entity tabel users
│   ├── Contact.kt                    # Entity tabel contacts
│   └── Address.kt                    # Entity tabel addresses
├── exception/
│   ├── Exceptions.kt                 # Custom exceptions
│   └── GlobalExceptionHandler.kt     # Centralized error handling
├── model/
│   └── Models.kt                     # Request/Response DTO
├── repository/
│   └── Repositories.kt               # JPA Repositories
├── security/
│   ├── AuthHandlerInterceptor.kt     # Validasi token di setiap request
│   └── UserArgumentResolver.kt       # Inject User ke controller parameter
└── service/
    ├── UserService.kt                # Business logic user
    ├── ContactService.kt             # Business logic contact
    └── AddressService.kt             # Business logic address
```

---

## 🚀 Cara Setup & Menjalankan

### 1. Persiapan MySQL

```sql
-- Jalankan file schema.sql
mysql -u root -p < schema.sql
```

Atau jalankan manual di MySQL client:
```sql
CREATE DATABASE belajar_restful_api CHARACTER SET utf8mb4;
```

### 2. Konfigurasi Database

Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/belajar_restful_api
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD   # <-- ganti ini
```

### 3. Konfigurasi CORS (untuk frontend)

Edit `src/main/kotlin/.../config/WebConfig.kt`:
```kotlin
.allowedOrigins(
    "http://localhost:3000",   // React
    "http://localhost:5173",   // Vite/Vue
    // Tambahkan URL frontend Anda di sini
)
```

### 4. Jalankan Aplikasi

```bash
# Menggunakan Gradle Wrapper
./gradlew bootRun

# Atau build JAR dan jalankan
./gradlew build
java -jar build/libs/restful-api-0.0.1-SNAPSHOT.jar
```

API berjalan di: `http://localhost:8080`

---

## 🔐 Mekanisme Autentikasi

Sistem menggunakan **Token-based Authentication** (bukan JWT):

1. User **login** → server generate UUID token → simpan ke database → kembalikan ke client
2. Client menyertakan token di header setiap request selanjutnya:
   ```
   Authorization: <token-value>
   ```
3. Server cari token di database → jika ada, inject User ke controller
4. User **logout** → token dihapus dari database

### Alur Kode Autentikasi:
```
Request masuk
    ↓
AuthHandlerInterceptor.preHandle()
    ↓
Baca header "Authorization"
    ↓
UserRepository.findByToken(token)
    ↓
Set request.setAttribute("user", user)
    ↓
UserArgumentResolver.resolveArgument()
    ↓
Inject User ke parameter controller method
```

---

## 📡 API Endpoints

### USER API

| Method | Endpoint | Auth | Deskripsi |
|--------|----------|------|-----------|
| POST | `/api/users` | ❌ | Register user baru |
| POST | `/api/users/login` | ❌ | Login, dapat token |
| GET | `/api/users/current` | ✅ | Lihat profil |
| PATCH | `/api/users/current` | ✅ | Update profil |
| DELETE | `/api/users/logout` | ✅ | Logout |

#### Register
```http
POST /api/users
Content-Type: application/json

{
  "username": "john",
  "password": "secret123",
  "name": "John Doe"
}
```

#### Login
```http
POST /api/users/login
Content-Type: application/json

{
  "username": "john",
  "password": "secret123"
}

// Response:
{
  "data": {
    "token": "550e8400-e29b-41d4-a716-446655440000"
  }
}
```

#### Get Current User
```http
GET /api/users/current
Authorization: 550e8400-e29b-41d4-a716-446655440000
```

---

### CONTACT API

| Method | Endpoint | Auth | Deskripsi |
|--------|----------|------|-----------|
| POST | `/api/contacts` | ✅ | Buat kontak |
| GET | `/api/contacts/:id` | ✅ | Ambil kontak |
| PUT | `/api/contacts/:id` | ✅ | Update kontak |
| DELETE | `/api/contacts/:id` | ✅ | Hapus kontak |
| GET | `/api/contacts?name=&email=&phone=&page=&size=` | ✅ | Cari kontak |

#### Create Contact
```http
POST /api/contacts
Authorization: <token>
Content-Type: application/json

{
  "first_name": "Eko",
  "last_name": "Khannedy",
  "email": "eko@example.com",
  "phone": "081234567890"
}
```

#### Search Contact
```http
GET /api/contacts?name=eko&page=1&size=10
Authorization: <token>

// Response:
{
  "data": [...],
  "paging": {
    "page": 1,
    "total_page": 3,
    "total_item": 25
  }
}
```

---

### ADDRESS API

| Method | Endpoint | Auth | Deskripsi |
|--------|----------|------|-----------|
| POST | `/api/contacts/:cid/addresses` | ✅ | Buat alamat |
| GET | `/api/contacts/:cid/addresses/:aid` | ✅ | Ambil alamat |
| PUT | `/api/contacts/:cid/addresses/:aid` | ✅ | Update alamat |
| DELETE | `/api/contacts/:cid/addresses/:aid` | ✅ | Hapus alamat |
| GET | `/api/contacts/:cid/addresses` | ✅ | List semua alamat |

---

## 🌐 Konfigurasi CORS untuk Frontend

File: `config/WebConfig.kt`

```kotlin
override fun addCorsMappings(registry: CorsRegistry) {
    registry.addMapping("/api/**")
        .allowedOrigins(
            "http://localhost:3000",   // React CRA
            "http://localhost:5173",   // Vite / Vue 3
            "http://localhost:4200",   // Angular
        )
        .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        .allowedHeaders("Authorization", "Content-Type", "Accept")
        .allowCredentials(true)
        .maxAge(3600)
}
```

### Contoh Fetch dari React:
```javascript
// Login
const login = async () => {
  const res = await fetch('http://localhost:8080/api/users/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username: 'john', password: 'secret' })
  });
  const data = await res.json();
  localStorage.setItem('token', data.data.token);
};

// Get contacts (dengan token)
const getContacts = async () => {
  const token = localStorage.getItem('token');
  const res = await fetch('http://localhost:8080/api/contacts', {
    headers: { 'Authorization': token }
  });
  return res.json();
};
```

---

## ⚠️ Format Response

Semua response menggunakan format konsisten:

**Sukses:**
```json
{
  "data": { ... },
  "errors": null
}
```

**Error:**
```json
{
  "data": null,
  "errors": "Pesan error disini"
}
```

**HTTP Status Codes:**
- `200 OK` - Sukses
- `400 Bad Request` - Validasi gagal
- `401 Unauthorized` - Token tidak valid/tidak ada
- `404 Not Found` - Data tidak ditemukan
- `500 Internal Server Error` - Error server

---

## 🔧 Dependencies (build.gradle.kts)

| Library | Kegunaan |
|---------|---------|
| spring-boot-starter-web | REST API, HTTP handling |
| spring-boot-starter-data-jpa | ORM, database access |
| spring-boot-starter-validation | @Valid, @NotBlank, dll |
| mysql-connector-j | Driver MySQL |
| spring-security-crypto | BCrypt password hashing |
| jackson-module-kotlin | JSON serialization/deserialization |

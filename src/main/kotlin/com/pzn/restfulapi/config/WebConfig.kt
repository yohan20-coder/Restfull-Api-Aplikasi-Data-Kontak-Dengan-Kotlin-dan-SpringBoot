package com.pzn.restfulapi.config

import com.pzn.restfulapi.security.AuthHandlerInterceptor
import com.pzn.restfulapi.security.UserArgumentResolver
import org.springframework.context.annotation.Configuration
import org.springframework.web.method.support.HandlerMethodArgumentResolver
import org.springframework.web.servlet.config.annotation.CorsRegistry
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

/**
 * WebConfig - Konfigurasi utama Web MVC.
 *
 * Mencakup:
 * 1. CORS Configuration   - mengizinkan frontend (React, Vue, Angular, dll) terhubung ke API ini
 * 2. Interceptor          - mendaftarkan AuthHandlerInterceptor untuk autentikasi token
 * 3. ArgumentResolver     - mendaftarkan UserArgumentResolver agar User bisa di-inject ke controller
 */
@Configuration
class WebConfig(
    private val authHandlerInterceptor: AuthHandlerInterceptor,
    private val userArgumentResolver: UserArgumentResolver
) : WebMvcConfigurer {

    /**
     * CORS Configuration
     *
     * Mengizinkan frontend dari origin tertentu mengakses API ini.
     * Ubah allowedOrigins sesuai URL frontend Anda di production.
     *
     * Penjelasan setiap konfigurasi:
     * - allowedOrigins   : Daftar domain frontend yang diizinkan
     *                      Contoh: "http://localhost:3000" untuk React dev server
     * - allowedMethods   : HTTP method yang diizinkan
     * - allowedHeaders   : Header yang boleh dikirim dari frontend
     *                      "Authorization" wajib ada agar token bisa dikirim
     * - allowCredentials : Izinkan cookie/credentials lintas origin
     * - maxAge           : Durasi cache preflight request (detik)
     */
    override fun addCorsMappings(registry: CorsRegistry) {
        registry.addMapping("/api/**")
            // Ganti dengan URL frontend Anda. Untuk production, sebutkan domain spesifik:
            // .allowedOrigins("https://yourfrontend.com", "https://www.yourfrontend.com")
            .allowedOrigins(
                "http://localhost:3000",   // React default
                "http://localhost:5173",   // Vite/Vue default
                "http://localhost:4200",   // Angular default
                "http://localhost:8081",   // Custom frontend port
                "http://127.0.0.1:3000",
                "http://127.0.0.1:5173"
            )
            .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
            .allowedHeaders(
                "Authorization",
                "Content-Type",
                "Accept",
                "Origin",
                "X-Requested-With"
            )
            .exposedHeaders("Authorization")  // Header yang bisa dibaca frontend
            .allowCredentials(true)
            .maxAge(3600)                      // Cache preflight selama 1 jam
    }

    /**
     * Mendaftarkan AuthHandlerInterceptor.
     * Interceptor ini akan dipanggil sebelum setiap request masuk ke controller.
     */
    override fun addInterceptors(registry: InterceptorRegistry) {
        registry.addInterceptor(authHandlerInterceptor)
    }

    /**
     * Mendaftarkan UserArgumentResolver.
     * Resolver ini memungkinkan parameter bertipe User di method controller
     * secara otomatis diisi dengan user yang sedang login.
     */
    override fun addArgumentResolvers(resolvers: MutableList<HandlerMethodArgumentResolver>) {
        resolvers.add(userArgumentResolver)
    }
}

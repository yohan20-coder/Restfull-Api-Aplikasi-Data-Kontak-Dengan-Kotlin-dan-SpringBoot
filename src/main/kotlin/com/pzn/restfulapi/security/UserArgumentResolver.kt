package com.pzn.restfulapi.security

import com.pzn.restfulapi.entity.User
import com.pzn.restfulapi.exception.UnauthorizedException
import jakarta.servlet.http.HttpServletRequest
import org.springframework.core.MethodParameter
import org.springframework.stereotype.Component
import org.springframework.web.bind.support.WebDataBinderFactory
import org.springframework.web.context.request.NativeWebRequest
import org.springframework.web.method.support.HandlerMethodArgumentResolver
import org.springframework.web.method.support.ModelAndViewContainer

/**
 * UserArgumentResolver - Resolver untuk meng-inject User yang terautentikasi
 * langsung ke parameter controller method.
 *
 * Cara pakai di controller:
 * ```kotlin
 * @GetMapping("/current")
 * fun getUser(user: User): WebResponse<UserResponse> { ... }
 * ```
 *
 * User secara otomatis di-inject dari request attribute yang sudah di-set
 * oleh AuthHandlerInterceptor.
 */
@Component
class UserArgumentResolver : HandlerMethodArgumentResolver {

    /**
     * Menentukan apakah resolver ini mendukung parameter bertipe User.
     */
    override fun supportsParameter(parameter: MethodParameter): Boolean {
        return parameter.parameterType == User::class.java
    }

    /**
     * Mengambil User dari request attribute dan mengembalikannya sebagai argument.
     */
    override fun resolveArgument(
        parameter: MethodParameter,
        mavContainer: ModelAndViewContainer?,
        webRequest: NativeWebRequest,
        binderFactory: WebDataBinderFactory?
    ): Any? {
        val httpRequest = webRequest.getNativeRequest(HttpServletRequest::class.java)!!
        return httpRequest.getAttribute("user") as? User
            ?: throw UnauthorizedException("Unauthorized")
    }
}

package com.esra.podcastcoursework.config

import com.esra.podcastcoursework.dto.LoginRequest
import com.esra.podcastcoursework.repository.ListenerRepository
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.core.AuthenticationException
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy
import org.springframework.security.web.context.HttpSessionSecurityContextRepository
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import java.util.Locale

@Configuration
class Security {
    @Bean
    fun passwordEncoder() = BCryptPasswordEncoder()

    @Bean
    fun userDetails(listeners: ListenerRepository) = UserDetailsService { email ->
        val listener = listeners.findByEmail(email.trim().lowercase(Locale.ROOT))
            ?: throw UsernameNotFoundException("Invalid credentials")
        User.withUsername(listener.email).password(listener.passwordHash)
            .roles(if (listener.admin) "ADMIN" else "LISTENER").build()
    }

    @Bean
    fun authenticationManager(configuration: AuthenticationConfiguration): AuthenticationManager =
        configuration.authenticationManager

    @Bean
    fun contextRepository() = HttpSessionSecurityContextRepository()

    @Bean
    fun securityFilterChain(http: HttpSecurity, context: HttpSessionSecurityContextRepository): SecurityFilterChain =
        http.csrf { it.ignoringRequestMatchers("/api/auth/login") }
            .securityContext { it.securityContextRepository(context) }
            .authorizeHttpRequests {
                it.requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                    .requestMatchers("/api/csrf").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/podcasts", "/api/podcasts/**", "/api/episodes", "/api/episodes/**").authenticated()
                    .requestMatchers("/api/**").hasRole("ADMIN")
                    .anyRequest().denyAll()
            }
            .exceptionHandling { it.authenticationEntryPoint { _, response, _ -> response.status = HttpServletResponse.SC_UNAUTHORIZED } }
            .logout { it.logoutUrl("/api/auth/logout").logoutSuccessHandler { _, response, _ -> response.status = 204 } }
            .build()
}

@RestController
class AuthController(
    private val manager: AuthenticationManager,
    private val contexts: HttpSessionSecurityContextRepository
) {
    @GetMapping("/api/csrf")
    fun csrf(token: org.springframework.security.web.csrf.CsrfToken) =
        mapOf("headerName" to token.headerName, "token" to token.token)

    @PostMapping("/api/auth/login")
    fun login(@RequestBody input: LoginRequest, request: HttpServletRequest, response: HttpServletResponse): Map<String, String> {
        val authentication = try {
            manager.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(input.email, input.password))
        } catch (_: AuthenticationException) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials")
        }
        ChangeSessionIdAuthenticationStrategy().onAuthentication(authentication, request, response)
        val context = SecurityContextHolder.createEmptyContext()
        context.authentication = authentication
        SecurityContextHolder.setContext(context)
        contexts.saveContext(context, request, response)
        return mapOf("email" to authentication.name)
    }
}

package com.example.peertutoring.security;

import com.example.peertutoring.domain.Role;

/**
 * Principal placed in the SecurityContext by the JWT filter.
 * TODO: implement JwtAuthenticationFilter + SecurityConfig that build this from the token claims
 * and grant authority "ROLE_" + role.
 */
public record AuthenticatedUser(Long accountId, String email, Role role) {
}

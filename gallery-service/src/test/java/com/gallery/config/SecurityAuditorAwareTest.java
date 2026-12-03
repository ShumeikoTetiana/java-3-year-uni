package com.gallery.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SecurityAuditorAwareTest {
    private final SecurityAuditorAware auditor = new SecurityAuditorAware();

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void authenticatedUserIsAuditor() {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("alice", null, AuthorityUtils.NO_AUTHORITIES));

        assertEquals("alice", auditor.getCurrentAuditor().orElseThrow());
    }

    @Test
    void noAuthenticationFallsBackToSystem() {
        assertEquals("system", auditor.getCurrentAuditor().orElseThrow());
    }

    @Test
    void anonymousFallsBackToSystem() {
        SecurityContextHolder.getContext().setAuthentication(new AnonymousAuthenticationToken(
                "key", "anonymousUser", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS")));

        assertEquals("system", auditor.getCurrentAuditor().orElseThrow());
    }
}

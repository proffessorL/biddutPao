package com.biddutpao.biddutpao.security;

import com.biddutpao.biddutpao.domain.Prosumer;
import com.biddutpao.biddutpao.domain.UserRole;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * Immutable Spring Security principal backed by a {@link Prosumer} account.
 * Carries the database id so controllers can resolve the acting user without
 * trusting client-supplied ids.
 */
public final class AppUserDetails implements UserDetails {

    private final Long id;
    private final String email;
    private final String fullName;
    private final String passwordHash;
    private final UserRole role;
    private final boolean enabled;
    private final Instant lockedUntil;

    public AppUserDetails(Prosumer prosumer) {
        this.id = prosumer.getId();
        this.email = prosumer.getEmail();
        this.fullName = prosumer.getFullName();
        this.passwordHash = prosumer.getPasswordHash();
        this.role = prosumer.getRole();
        this.enabled = prosumer.isEnabled();
        this.lockedUntil = prosumer.getLockedUntil();
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public UserRole getRole() {
        return role;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return lockedUntil == null || !lockedUntil.isAfter(Instant.now());
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}

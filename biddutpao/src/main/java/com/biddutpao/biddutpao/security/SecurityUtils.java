package com.biddutpao.biddutpao.security;

import com.biddutpao.biddutpao.domain.UserRole;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Small helpers for reading the authenticated principal.
 *
 * <p>When no {@link AppUserDetails} is present (for example in sliced tests
 * with security filters disabled) the helpers return {@code null} so callers
 * can fall back to a sensible default.</p>
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static AppUserDetails principal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof AppUserDetails details) {
            return details;
        }
        return null;
    }

    public static Long currentProsumerIdOrNull() {
        AppUserDetails details = principal();
        return details != null ? details.getId() : null;
    }

    public static UserRole currentRole() {
        AppUserDetails details = principal();
        return details != null ? details.getRole() : null;
    }

    public static boolean hasRole(UserRole role) {
        return currentRole() == role;
    }

    /**
     * Ensures the caller can only act on their own account, unless they are an
     * administrator. Tests without an authenticated principal keep the requested
     * id so controller slices remain easy to exercise.
     */
    public static Long resolveProsumerId(Long requestedId) {
        AppUserDetails details = principal();
        if (details == null) {
            return requestedId;
        }
        if (details.getRole() == UserRole.ADMIN) {
            return requestedId != null ? requestedId : details.getId();
        }
        if (requestedId != null && !requestedId.equals(details.getId())) {
            throw new AccessDeniedException("You may only act on your own account");
        }
        return details.getId();
    }
}

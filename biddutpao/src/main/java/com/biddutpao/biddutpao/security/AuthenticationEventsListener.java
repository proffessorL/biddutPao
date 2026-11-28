package com.biddutpao.biddutpao.security;

import com.biddutpao.biddutpao.domain.Prosumer;
import com.biddutpao.biddutpao.repository.ProsumerRepository;
import java.time.Duration;
import java.time.Instant;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

@Component
public class AuthenticationEventsListener {

    static final int MAX_FAILED_ATTEMPTS = 5;
    static final Duration LOCK_DURATION = Duration.ofMinutes(15);

    private final ProsumerRepository prosumerRepository;

    public AuthenticationEventsListener(ProsumerRepository prosumerRepository) {
        this.prosumerRepository = prosumerRepository;
    }

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        prosumerRepository.findByEmailIgnoreCase(event.getAuthentication().getName())
                .ifPresent(account -> {
                    account.setFailedAttempts(0);
                    account.setLockedUntil(null);
                    account.setLastLoginAt(Instant.now());
                    prosumerRepository.save(account);
                });
    }

    @EventListener
    public void onFailure(AbstractAuthenticationFailureEvent event) {
        if (!(event.getException() instanceof BadCredentialsException)) {
            return;
        }
        prosumerRepository.findByEmailIgnoreCase(event.getAuthentication().getName())
                .ifPresent(this::recordFailure);
    }

    private void recordFailure(Prosumer account) {
        int attempts = account.getFailedAttempts() + 1;
        account.setFailedAttempts(attempts);
        if (attempts >= MAX_FAILED_ATTEMPTS) {
            account.setLockedUntil(Instant.now().plus(LOCK_DURATION));
        }
        prosumerRepository.save(account);
    }
}

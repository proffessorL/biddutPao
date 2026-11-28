package com.biddutpao.biddutpao.security;

import com.biddutpao.biddutpao.domain.Prosumer;
import com.biddutpao.biddutpao.repository.ProsumerRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppUserDetailsService implements UserDetailsService {

    private final ProsumerRepository prosumerRepository;

    public AppUserDetailsService(ProsumerRepository prosumerRepository) {
        this.prosumerRepository = prosumerRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        if (email == null || email.isBlank()) {
            throw new UsernameNotFoundException("Email is required");
        }
        Prosumer prosumer = prosumerRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new UsernameNotFoundException("No account found for " + email));
        if (prosumer.getPasswordHash() == null || prosumer.getPasswordHash().isBlank()) {
            throw new UsernameNotFoundException("Account is not activated: " + email);
        }
        return new AppUserDetails(prosumer);
    }
}

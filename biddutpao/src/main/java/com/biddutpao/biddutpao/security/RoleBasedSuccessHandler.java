package com.biddutpao.biddutpao.security;

import com.biddutpao.biddutpao.domain.UserRole;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

@Component
public class RoleBasedSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {
        UserRole role = authentication.getPrincipal() instanceof AppUserDetails details
                ? details.getRole()
                : UserRole.CONSUMER;
        String target = switch (role) {
            case ADMIN -> "/";
            case PROSUMER -> "/dashboard";
            case CONSUMER -> "/marketplace";
        };
        response.sendRedirect(request.getContextPath() + target);
    }
}

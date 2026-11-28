package com.biddutpao.biddutpao;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class AuthenticationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void loginPageIsPublic() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Biddut Pao")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"username\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"password\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Prosumer@123")));
    }

    @Test
    void anonymousVisitorIsRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void prosumerCanSignIn() throws Exception {
        mockMvc.perform(formLogin("/login").user("rahim@biddutpao.example").password("Prosumer@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andExpect(authenticated().withUsername("rahim@biddutpao.example"));
    }

    @Test
    void consumerCanSignIn() throws Exception {
        mockMvc.perform(formLogin("/login").user("karima@biddutpao.example").password("Consumer@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/marketplace"))
                .andExpect(authenticated().withUsername("karima@biddutpao.example"));
    }

    @Test
    void adminCanSignIn() throws Exception {
        mockMvc.perform(formLogin("/login").user("admin@biddutpao.example").password("Admin@12345"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(authenticated().withUsername("admin@biddutpao.example"));
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        mockMvc.perform(formLogin("/login").user("rahim@biddutpao.example").password("wrong-password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"))
                .andExpect(unauthenticated());
    }

    @Test
    void authenticatedProsumerCanOpenDashboard() throws Exception {
        MvcResult login = mockMvc.perform(formLogin("/login")
                        .user("rahim@biddutpao.example").password("Prosumer@123"))
                .andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);

        mockMvc.perform(get("/").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));
    }

    @Test
    void consumerCannotOpenSellScreen() throws Exception {
        MvcResult login = mockMvc.perform(formLogin("/login")
                        .user("karima@biddutpao.example").password("Consumer@123"))
                .andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);

        mockMvc.perform(get("/screens/03_sell_electricity.html").session(session))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/access-denied"));
    }

    @Test
    void signOutRedirectsToLogin() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/logout").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"));
    }

    @Test
    void registerPageIsPublic() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Create your account")));
    }

    @Test
    void registrationCreatesAccountAndAllowsLogin() throws Exception {
        String email = "newconsumer@biddutpao.example";
        mockMvc.perform(post("/register").with(csrf())
                        .param("fullName", "New Consumer")
                        .param("email", email)
                        .param("role", "CONSUMER")
                        .param("password", "Strong@123")
                        .param("confirmPassword", "Strong@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered"));

        mockMvc.perform(formLogin("/login").user(email).password("Strong@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/marketplace"))
                .andExpect(authenticated().withUsername(email));
    }

    @Test
    void duplicateEmailIsRejected() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("fullName", "Impostor")
                        .param("email", "rahim@biddutpao.example")
                        .param("role", "CONSUMER")
                        .param("password", "Strong@123")
                        .param("confirmPassword", "Strong@123"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("already exists")));
    }

    @Test
    void passwordMismatchIsRejected() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("fullName", "Mismatch User")
                        .param("email", "mismatch@biddutpao.example")
                        .param("role", "PROSUMER")
                        .param("password", "Strong@123")
                        .param("confirmPassword", "Different@123"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Passwords do not match")));
    }

    @Test
    void accountIsLockedAfterFiveFailedAttempts() throws Exception {
        String email = "lockme@biddutpao.example";
        mockMvc.perform(post("/register").with(csrf())
                        .param("fullName", "Lock Me")
                        .param("email", email)
                        .param("role", "CONSUMER")
                        .param("password", "Strong@123")
                        .param("confirmPassword", "Strong@123"))
                .andExpect(status().is3xxRedirection());

        for (int attempt = 0; attempt < 5; attempt++) {
            mockMvc.perform(formLogin("/login").user(email).password("wrong-password"))
                    .andExpect(redirectedUrl("/login?error"));
        }

        mockMvc.perform(formLogin("/login").user(email).password("Strong@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?locked"))
                .andExpect(unauthenticated());
    }
}

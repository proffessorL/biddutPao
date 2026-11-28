package com.biddutpao.biddutpao.web;

import com.biddutpao.biddutpao.service.AccountService;
import com.biddutpao.biddutpao.web.dto.RegisterRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RegistrationController {

    private final AccountService accountService;

    public RegistrationController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/register")
    public String showForm(Model model) {
        if (!model.containsAttribute("registerRequest")) {
            model.addAttribute("registerRequest", new RegisterRequest());
        }
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerRequest") RegisterRequest request,
            BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (request.getPassword() != null
                && !request.getPassword().equals(request.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "password.mismatch", "Passwords do not match");
        }
        if (bindingResult.hasErrors()) {
            return "register";
        }
        try {
            accountService.register(request);
        } catch (IllegalArgumentException ex) {
            bindingResult.rejectValue("email", "registration.rejected", ex.getMessage());
            return "register";
        }
        redirectAttributes.addFlashAttribute("registeredEmail", request.getEmail().trim());
        return "redirect:/login?registered";
    }
}

package com.practice.controller;

import com.practice.dao.UserRepository;
import com.practice.entities.User;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AccountController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private final SecurityContextLogoutHandler logoutHandler =
            new SecurityContextLogoutHandler();

    public AccountController(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;

        logoutHandler.setInvalidateHttpSession(true);
        logoutHandler.setClearAuthentication(true);
    }


    // OPEN ACCOUNT SETTINGS
    @GetMapping("/user/account-settings")
    public String accountSettings() {

        return "normal_user/account_settings";
    }


    // CHANGE EMAIL
    @PostMapping("/user/change-email")
    public String changeEmail(
            Authentication authentication,
            HttpServletRequest request,

            @RequestParam("newEmail") String newEmail,
            @RequestParam("currentPassword") String currentPassword,

            RedirectAttributes redirectAttributes) {

        User user = userRepository.findByEmail(authentication.getName());

        if (user == null) {
            return "redirect:/login";
        }

        newEmail = newEmail.trim().toLowerCase();

        // Check whether the email is unchanged
        if (newEmail.equalsIgnoreCase(user.getEmail())) {

            redirectAttributes.addFlashAttribute(
                    "emailError",
                    "New email must be different from your current email."
            );

            return "redirect:/user/account-settings";
        }

        // Basic email format validation
        if (!newEmail.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            redirectAttributes.addFlashAttribute(
                    "emailError",
                    "Please enter a valid email address."
            );

            return "redirect:/user/account-settings";
        }

        // Check whether email already exists
        if (userRepository.existsByEmail(newEmail)) {

            redirectAttributes.addFlashAttribute(
                    "emailError",
                    "This email address is already registered."
            );

            return "redirect:/user/account-settings";
        }

        // Verify current password
        if (!passwordEncoder.matches(
                currentPassword,
                user.getPassword())) {

            redirectAttributes.addFlashAttribute(
                    "emailError",
                    "Your current password is incorrect."
            );

            return "redirect:/user/account-settings";
        }

        // Update email
        user.setEmail(newEmail);

        userRepository.save(user);

        // Log out after changing email
        logoutHandler.logout(
                request,
                null,
                authentication
        );

        return "redirect:/login?emailChanged=true";
    }


    // CHANGE PASSWORD
    @PostMapping("/user/change-password")
    public String changePassword(
            Authentication authentication,
            HttpServletRequest request,

            @RequestParam("currentPassword") String currentPassword,
            @RequestParam("newPassword") String newPassword,
            @RequestParam("confirmPassword") String confirmPassword,

            RedirectAttributes redirectAttributes) {

        User user = userRepository.findByEmail(authentication.getName());

        if (user == null) {
            return "redirect:/login";
        }

        // Verify current password
        if (!passwordEncoder.matches(
                currentPassword,
                user.getPassword())) {

            redirectAttributes.addFlashAttribute(
                    "passwordError",
                    "Your current password is incorrect."
            );

            return "redirect:/user/account-settings";
        }

        // Check new password length
        if (newPassword.length() < 8 || newPassword.length() > 64) {

            redirectAttributes.addFlashAttribute(
                    "passwordError",
                    "New password must contain 8 to 64 characters."
            );

            return "redirect:/user/account-settings";
        }

        // Check confirmation
        if (!newPassword.equals(confirmPassword)) {

            redirectAttributes.addFlashAttribute(
                    "passwordError",
                    "New password and confirmation do not match."
            );

            return "redirect:/user/account-settings";
        }

        // Prevent reusing the current password
        if (passwordEncoder.matches(newPassword, user.getPassword())) {

            redirectAttributes.addFlashAttribute(
                    "passwordError",
                    "New password must be different from your current password."
            );

            return "redirect:/user/account-settings";
        }

        // Encode new password using BCrypt
        user.setPassword(passwordEncoder.encode(newPassword));

        userRepository.save(user);

        // Log out after password change
        logoutHandler.logout(
                request,
                null,
                authentication
        );

        return "redirect:/login?passwordChanged=true";
    }

}
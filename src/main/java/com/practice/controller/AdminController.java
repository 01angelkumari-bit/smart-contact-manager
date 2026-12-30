package com.practice.controller;

import com.practice.dao.UserRepository;
import com.practice.entities.User;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/admin/dashboard")
    public String adminDashboard(
            @RequestParam(value = "keyword", required = false) String keyword,
            Model model) {

        // Fetch all users from database
        List<User> allUsers = userRepository.findAll();

        // Calculate statistics using all users
        long totalUsers = allUsers.size();

        long activeUsers = allUsers.stream()
                .filter(User::isEnabled)
                .count();

        long inactiveUsers = totalUsers - activeUsers;

        // Initially display all users
        List<User> users = allUsers;

        // Apply search if keyword is entered
        if (keyword != null && !keyword.trim().isEmpty()) {

            String search = keyword.trim().toLowerCase();

            users = allUsers.stream()
                    .filter(user ->
                            user.getName().toLowerCase().contains(search)
                                    ||
                                    user.getEmail().toLowerCase().contains(search)
                    )
                    .toList();
        }

        // Send information to HTML
        model.addAttribute("users", users);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("activeUsers", activeUsers);
        model.addAttribute("inactiveUsers", inactiveUsers);
        model.addAttribute("keyword", keyword);

        return "admin/admin_dashboard";
    }
    @PostMapping("/admin/users/{id}/delete")
    public String deleteUser(
            @PathVariable("id") int id,
            Authentication authentication) {

        User user = userRepository.findById(id).orElse(null);

        if (user == null) {
            return "redirect:/admin/dashboard";
        }

// Prevent deleting your own admin account
        if (user.getEmail().equals(authentication.getName())) {
            return "redirect:/admin/dashboard";
        }

// Prevent deleting another admin account
        if ("ROLE_ADMIN".equals(user.getRole())) {
            return "redirect:/admin/dashboard";
        }

// Delete user from database
        userRepository.delete(user);

        return "redirect:/admin/dashboard";

    }
    @GetMapping("/admin/users/{id}")
    public String viewUserDetails(@PathVariable("id") int id, Model model) {

        // Find user using ID
        User user = userRepository.findById(id).orElse(null);

        // If user does not exist
        if (user == null) {
            return "redirect:/admin/dashboard";
        }

        // Send user details to HTML
        model.addAttribute("user", user);

        return "admin/admin_user_details";
    }
    @PostMapping("/admin/users/{id}/toggle-status")
    public String toggleUserStatus(
            @PathVariable("id") int id,
            Authentication authentication) {

        User user = userRepository.findById(id).orElse(null);

        if (user == null) {
            return "redirect:/admin/dashboard";
        }

// Prevent admin from disabling their own account
        if (user.getEmail().equals(authentication.getName())) {
            return "redirect:/admin/dashboard";
        }

// Don't allow changing another admin's status here
        if ("ROLE_ADMIN".equals(user.getRole())) {
            return "redirect:/admin/dashboard";
        }

// Toggle account status
        user.setEnabled(!user.isEnabled());

// Save updated status in database
        userRepository.save(user);

        return "redirect:/admin/dashboard";

    }

}
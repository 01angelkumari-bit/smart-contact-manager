package com.practice.controller;

import com.practice.dao.UserRepository;
import com.practice.entities.User;
import com.practice.service.ProfileImageService;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;

@Controller
public class UserController {

    private final UserRepository userRepository;
    private final ProfileImageService profileImageService;

    public UserController(
            UserRepository userRepository,
            ProfileImageService profileImageService) {

        this.userRepository = userRepository;
        this.profileImageService = profileImageService;
    }


    // USER DASHBOARD
    @GetMapping("/user/dashboard")
    public String userDashboard(
            Authentication authentication,
            Model model) {

        User user = userRepository.findByEmail(authentication.getName());

        if (user == null) {
            return "redirect:/login";
        }

        int totalContacts = user.getContacts() == null
                ? 0
                : user.getContacts().size();

        model.addAttribute("user", user);
        model.addAttribute("totalContacts", totalContacts);

        return "normal_user/user_dashboard";
    }


    // OPEN PROFILE PAGE
    @GetMapping("/user/profile")
    public String showProfile(
            Authentication authentication,
            Model model) {

        User user = userRepository.findByEmail(authentication.getName());

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);

        return "normal_user/profile";
    }


    // UPDATE PROFILE DETAILS
    @PostMapping("/user/update-profile")
    public String updateProfile(
            Authentication authentication,
            @RequestParam("name") String name,
            @RequestParam("about") String about,
            RedirectAttributes redirectAttributes) {

        User user = userRepository.findByEmail(authentication.getName());

        if (user == null) {
            return "redirect:/login";
        }

        name = name.trim();
        about = about.trim();

        if (name.isEmpty() || name.length() < 2 || name.length() > 50) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Name must contain between 2 and 50 characters."
            );

            return "redirect:/user/profile";
        }

        if (about.length() > 500) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "About section cannot exceed 500 characters."
            );

            return "redirect:/user/profile";
        }

        user.setName(name);
        user.setAbout(about);

        userRepository.save(user);

        redirectAttributes.addFlashAttribute(
                "success",
                "Profile updated successfully!"
        );

        return "redirect:/user/profile";
    }


    // UPLOAD PROFILE IMAGE
    @PostMapping("/user/update-profile-image")
    public String updateProfileImage(
            Authentication authentication,
            @RequestParam("profileImage") MultipartFile file,
            RedirectAttributes redirectAttributes) {

        User user = userRepository.findByEmail(authentication.getName());

        if (user == null) {
            return "redirect:/login";
        }

        if (file == null || file.isEmpty()) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Please select an image."
            );

            return "redirect:/user/profile";
        }

        try {

            String oldImage = user.getImageUrl();

            String newImage = profileImageService.saveImage(file);

            user.setImageUrl(newImage);

            userRepository.save(user);

            // Delete old image after successful database update
            if (oldImage != null && !oldImage.equals(newImage)) {
                profileImageService.deleteImage(oldImage);
            }

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Profile picture updated successfully!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

        } catch (IOException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Unable to upload profile picture."
            );
        }

        return "redirect:/user/profile";
    }


    // DISPLAY PROFILE IMAGE
    @GetMapping("/user/profile-image")
    @ResponseBody
    public ResponseEntity<Resource> getProfileImage(
            Authentication authentication) throws IOException {

        User user = userRepository.findByEmail(authentication.getName());

        if (user == null || user.getImageUrl() == null) {
            return ResponseEntity.notFound().build();
        }

        Resource image = profileImageService.loadImage(user.getImageUrl());

        String contentType = Files.probeContentType(image.getFile().toPath());

        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;

        if (contentType != null) {
            try {
                mediaType = MediaType.parseMediaType(contentType);
            } catch (Exception ignored) {
                // Use default media type
            }
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + image.getFilename() + "\""
                )
                .body(image);
    }

}
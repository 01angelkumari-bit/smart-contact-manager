package com.practice.controller;

import com.practice.dao.ContactRepository;
import com.practice.dao.UserRepository;
import com.practice.entities.Contact;
import com.practice.entities.User;
import com.practice.service.ContactImageService;

import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/user")
public class ContactController {

    private final ContactRepository contactRepository;
    private final UserRepository userRepository;
    private final ContactImageService contactImageService;

    public ContactController(
            ContactRepository contactRepository,
            UserRepository userRepository,
            ContactImageService contactImageService) {

        this.contactRepository = contactRepository;
        this.userRepository = userRepository;
        this.contactImageService = contactImageService;
    }


    // 1. OPEN ADD CONTACT PAGE

    @GetMapping("/add-contact")
    public String showAddContactForm(Model model) {

        model.addAttribute("contact", new Contact());

        return "normal_user/add_contact";
    }


    // 2. PROCESS AND SAVE CONTACT

    @PostMapping("/process-contact")
    public String processContact(
            @ModelAttribute Contact contact,
            @RequestParam(value = "imageFile", required = false)
            MultipartFile imageFile,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        User user = userRepository.findByEmail(authentication.getName());

        if (user == null) {
            return "redirect:/login";
        }

        if (contact.getName() == null ||
                contact.getName().isBlank()) {

            model.addAttribute("errorMessage",
                    "Contact name is required.");

            return "normal_user/add_contact";
        }

        try {

            String imagePath = contactImageService.saveImage(imageFile);

            if (imagePath != null) {
                contact.setImageUrl(imagePath);
            }

            contact.setUser(user);

            contactRepository.save(contact);

        } catch (IOException | IllegalArgumentException e) {

            model.addAttribute("errorMessage", e.getMessage());

            return "normal_user/add_contact";
        }

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Contact added successfully!"
        );

        return "redirect:/user/view-contacts";
    }


    // 3. VIEW ALL USER CONTACTS

    @GetMapping("/view-contacts")
    public String viewContacts(
            Authentication authentication,
            Model model) {

        User user = userRepository.findByEmail(authentication.getName());

        if (user == null) {
            return "redirect:/login";
        }

        List<Contact> contacts =
                contactRepository.findByUserOrderByCidDesc(user);

        model.addAttribute("contacts", contacts);
        model.addAttribute("user", user);
        model.addAttribute("totalContacts", contacts.size());

        return "normal_user/view_contacts";
    }


    // 4. VIEW INDIVIDUAL CONTACT DETAILS

    @GetMapping("/contact/{cid}")
    public String contactDetails(
            @PathVariable int cid,
            Authentication authentication,
            Model model) {

        User user = userRepository.findByEmail(authentication.getName());

        if (user == null) {
            return "redirect:/login";
        }

        Contact contact = contactRepository
                .findByCidAndUser(cid, user)
                .orElse(null);

        if (contact == null) {
            return "redirect:/user/view-contacts";
        }

        model.addAttribute("contact", contact);

        return "normal_user/contact_details";
    }


    // 5. OPEN UPDATE CONTACT FORM

    @GetMapping("/update-contact/{cid}")
    public String showUpdateForm(
            @PathVariable int cid,
            Authentication authentication,
            Model model) {

        User user = userRepository.findByEmail(authentication.getName());

        if (user == null) {
            return "redirect:/login";
        }

        Contact contact = contactRepository
                .findByCidAndUser(cid, user)
                .orElse(null);

        if (contact == null) {
            return "redirect:/user/view-contacts";
        }

        model.addAttribute("contact", contact);

        return "normal_user/update_contact";
    }


    // 6. PROCESS CONTACT UPDATE

    @PostMapping("/update-contact/{cid}")
    public String updateContact(
            @PathVariable int cid,
            @ModelAttribute Contact updatedContact,
            @RequestParam(value = "imageFile", required = false)
            MultipartFile imageFile,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User user = userRepository.findByEmail(authentication.getName());

        if (user == null) {
            return "redirect:/login";
        }

        Contact existingContact = contactRepository
                .findByCidAndUser(cid, user)
                .orElse(null);

        if (existingContact == null) {
            return "redirect:/user/view-contacts";
        }

        if (updatedContact.getName() == null ||
                updatedContact.getName().isBlank()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Contact name is required."
            );

            return "redirect:/user/update-contact/" + cid;
        }

        // Update normal contact information

        existingContact.setName(updatedContact.getName());
        existingContact.setSecond_name(updatedContact.getSecond_name());
        existingContact.setNick_name(updatedContact.getNick_name());
        existingContact.setWork(updatedContact.getWork());
        existingContact.setEmail(updatedContact.getEmail());
        existingContact.setAbout(updatedContact.getAbout());
        existingContact.setPhoneNumber(updatedContact.getPhoneNumber());
        existingContact.setAddress(updatedContact.getAddress());

        String oldImage = existingContact.getImageUrl();
        String newImage = null;

        try {

            // Save new image only if user selected one

            if (imageFile != null && !imageFile.isEmpty()) {

                newImage = contactImageService.saveImage(imageFile);

                existingContact.setImageUrl(newImage);
            }

            // Save updated contact in database

            contactRepository.save(existingContact);

            // Delete old image after successful database save

            if (newImage != null && oldImage != null) {

                try {
                    contactImageService.deleteImage(oldImage);
                } catch (IOException e) {
                    System.err.println(
                            "Could not delete old image: " + e.getMessage()
                    );
                }
            }

        } catch (IOException | IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );

            return "redirect:/user/update-contact/" + cid;
        }

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Contact updated successfully!"
        );

        return "redirect:/user/contact/" + cid;
    }


    // 7. SECURE CONTACT IMAGE DISPLAY

    @GetMapping("/contact-image/{cid}")
    public ResponseEntity<Resource> getContactImage(
            @PathVariable int cid,
            Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName());

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        Contact contact = contactRepository
                .findByCidAndUser(cid, user)
                .orElse(null);

        if (contact == null || contact.getImageUrl() == null) {
            return ResponseEntity.notFound().build();
        }

        try {

            Resource image = contactImageService.loadImage(
                    contact.getImageUrl()
            );

            String imageUrl = contact.getImageUrl().toLowerCase();

            MediaType contentType;

            if (imageUrl.endsWith(".png")) {
                contentType = MediaType.IMAGE_PNG;
            } else if (imageUrl.endsWith(".webp")) {
                contentType = MediaType.parseMediaType("image/webp");
            } else {
                contentType = MediaType.IMAGE_JPEG;
            }

            return ResponseEntity.ok()
                    .contentType(contentType)
                    .body(image);

        } catch (IOException e) {

            return ResponseEntity.notFound().build();
        }
    }
    @PostMapping("/delete-contact/{cid}")
    public String deleteContact(
            @PathVariable int cid,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        // 1. Find currently logged-in user
        User user = userRepository.findByEmail(authentication.getName());

        if (user == null) {
            return "redirect:/login";
        }

        // 2. Find contact belonging to this user only
        Contact contact = contactRepository
                .findByCidAndUser(cid, user)
                .orElse(null);

        if (contact == null) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Contact not found."
            );

            return "redirect:/user/view-contacts";
        }

        // 3. Store image path before deleting contact
        String imageUrl = contact.getImageUrl();

        // 4. Delete contact from database
        contactRepository.delete(contact);

        // 5. Delete associated image from storage
        if (imageUrl != null && !imageUrl.isBlank()) {
            try {
                contactImageService.deleteImage(imageUrl);
            } catch (IOException e) {
                System.err.println(
                        "Could not delete contact image: " + e.getMessage()
                );
            }
        }

        redirectAttributes.addFlashAttribute(
                "successMessage", "Contact deleted successfully!"
        );

        return "redirect:/user/view-contacts";
    }

}
package com.practice.controller;
import com.practice.dao.UserRepository;
import com.practice.entities.User;
import com.practice.helper.Message;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Controller
public class HomeController {

    private final UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();


    // Constructor Injection
    public HomeController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    // HOME PAGE
    @GetMapping("/")
    public String home() {
        return "home";
    }


    // ABOUT PAGE
    @GetMapping("/about")
    public String about() {
        return "about";
    }


    // SIGNUP PAGE
    @GetMapping("/signup")
    public String signup(Model model, HttpSession session) {

        model.addAttribute("user", new User());

        Object message = session.getAttribute("message");

        if (message != null) {
            model.addAttribute("message", message);
            session.removeAttribute("message");
        }

        return "register";
    }

    //HttpSession is an interface provided by the Jakarta Servlet API.
    //It is part of the servlet technology used by Spring Boot's embedded Tomcat server.
    //You don't create its object manually.
    //Spring MVC provides it to your controller method when you declare it as a parameter.
    // REGISTER USER
    @PostMapping("/do_register")
    public String registerUser(
            @Valid @ModelAttribute("user") User user,
            BindingResult result,
            @RequestParam("confirmPassword") String confirmPassword,
            Model model,
            HttpSession session) {
        System.out.println("========== REGISTER METHOD CALLED ==========");

        System.out.println("Name: " + user.getName());
        System.out.println("Email: " + user.getEmail());

        System.out.println("Validation errors: " + result.getAllErrors());

        System.out.println("Has errors: " + result.hasErrors());

// STEP 1: Check Bean Validation errors
        if (result.hasErrors()) {
            return "register";
        }

// STEP 2: Check password confirmation
        if (!user.getPassword().equals(confirmPassword)) {

            model.addAttribute("passwordError",
                    "Passwords do not match!");

            return "register";
        }

// STEP 3: Check duplicate email
        if (userRepository.existsByEmail(user.getEmail())) {

            model.addAttribute("emailError",
                    "Email already registered!");

            return "register";
        }

        try {

            // STEP 4: Encode password
            user.setPassword(
                    passwordEncoder.encode(user.getPassword())
            );

            // STEP 5: Set default values
            user.setRole("ROLE_USER");
            user.setEnabled(true);
            user.setImageUrl("default.png");

            // STEP 6: Save user
            userRepository.save(user);

            // STEP 7: Success message
            session.setAttribute("message",
                    new Message(
                            "Registration successful! Please log in.",
                            "success"
                    ));

            return "redirect:/signup";

        } catch (Exception e) {

            e.printStackTrace();

            model.addAttribute("error",
                    "Something went wrong. Please try again.");

            return "register";
        }

    }


    // LOGIN PAGE
    @GetMapping("/login")
    public String login(Model model, HttpSession session) {

        Object message = session.getAttribute("message");

        if (message != null) {
            model.addAttribute("message", message);
            session.removeAttribute("message");
        }

        return "login";
    }


}
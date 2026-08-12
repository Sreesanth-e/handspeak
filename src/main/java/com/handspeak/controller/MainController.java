package com.handspeak.controller;

import com.handspeak.dto.UserRegistrationDto;
import com.handspeak.entity.Meeting;
import com.handspeak.entity.User;
import com.handspeak.service.MeetingService;
import com.handspeak.service.UserService;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

@Controller
public class MainController {
    private final UserService userService;
    private final MeetingService meetingService;

    public MainController(UserService userService, MeetingService meetingService) {
        this.userService = userService;
        this.meetingService = meetingService;
    }

    @GetMapping("/")
    public String home(Principal principal, Model model) {
        if (principal != null) {
            User user = userService.findByUsername(principal.getName()).orElse(null);
            model.addAttribute("user", user);
        }
        model.addAttribute("title", "SignBridge - Connect without barriers");
        model.addAttribute("view", "core/landing");
        return "base";
    }

    @GetMapping("/login")
    public String login(Principal principal, Model model,
                        @RequestParam(value = "error", required = false) String error,
                        @RequestParam(value = "logout", required = false) String logout) {
        if (principal != null) {
            return "redirect:/dashboard";
        }
        if (error != null) {
            model.addAttribute("errorMessage", "Invalid username or password.");
        }
        if (logout != null) {
            model.addAttribute("successMessage", "You have been logged out successfully.");
        }
        model.addAttribute("title", "Login - SignBridge");
        model.addAttribute("view", "core/login");
        return "base";
    }

    @GetMapping("/register")
    public String registerForm(Principal principal, Model model) {
        if (principal != null) {
            return "redirect:/dashboard";
        }
        model.addAttribute("userRegistration", new UserRegistrationDto());
        model.addAttribute("title", "Register - SignBridge");
        model.addAttribute("view", "core/register");
        return "base";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("userRegistration") UserRegistrationDto dto, Model model) {
        if (userService.existsByUsername(dto.getUsername())) {
            model.addAttribute("errorMessage", "Username is already taken.");
            model.addAttribute("userRegistration", dto);
            model.addAttribute("title", "Register - SignBridge");
            model.addAttribute("view", "core/register");
            return "base";
        }
        if (userService.existsByEmail(dto.getEmail())) {
            model.addAttribute("errorMessage", "Email is already in use.");
            model.addAttribute("userRegistration", dto);
            model.addAttribute("title", "Register - SignBridge");
            model.addAttribute("view", "core/register");
            return "base";
        }

        User registeredUser = userService.registerUser(dto);
        
        // Auto-login
        UserDetails userDetails = userService.loadUserByUsername(registeredUser.getUsername());
        Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        User user = userService.findByUsername(principal.getName()).orElseThrow();
        List<Meeting> createdMeetings = meetingService.getCreatedMeetings(user);
        
        List<Meeting> recentMeetings = createdMeetings.subList(0, Math.min(createdMeetings.size(), 5));
        model.addAttribute("recentMeetings", recentMeetings);
        
        model.addAttribute("title", "Dashboard - SignBridge");
        model.addAttribute("view", "core/dashboard");
        return "base";
    }

    @GetMapping("/profile")
    public String profile(Model model) {
        model.addAttribute("title", "Profile - SignBridge");
        model.addAttribute("view", "core/profile");
        return "base";
    }

    @GetMapping("/ai-lab")
    public String aiLab(Model model) {
        model.addAttribute("useMediaPipe", true);
        model.addAttribute("title", "AI Lab - SignBridge");
        model.addAttribute("view", "core/ai_lab");
        return "base";
    }
}

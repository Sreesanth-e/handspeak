package com.handspeak.controller;

import com.handspeak.entity.User;
import com.handspeak.service.UserService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import java.security.Principal;

@ControllerAdvice
public class GlobalControllerAdvice {
    private final UserService userService;

    public GlobalControllerAdvice(UserService userService) {
        this.userService = userService;
    }

    @ModelAttribute("user")
    public User addCurrentUserToModel(Principal principal) {
        if (principal == null) {
            return null;
        }
        return userService.findByUsername(principal.getName()).orElse(null);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(Exception.class)
    @org.springframework.web.bind.annotation.ResponseBody
    public String handleException(Exception e) {
        e.printStackTrace();
        java.io.StringWriter sw = new java.io.StringWriter();
        java.io.PrintWriter pw = new java.io.PrintWriter(sw);
        e.printStackTrace(pw);
        String stackTrace = sw.toString();
        try {
            java.nio.file.Files.writeString(
                java.nio.file.Path.of("error.log"),
                stackTrace,
                java.nio.file.StandardOpenOption.CREATE,
                java.nio.file.StandardOpenOption.TRUNCATE_EXISTING
            );
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return "<html><body><h1>500 Internal Server Error</h1><pre>" + stackTrace + "</pre></body></html>";
    }
}

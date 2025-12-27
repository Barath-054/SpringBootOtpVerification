package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/")
    public String home() {
        return "register";
    }

    @PostMapping("/reg")
    public String register(
            @RequestParam("un") String name,
            @RequestParam("ua") String age,
            @RequestParam("um") String email,
            @RequestParam("up") String phone,
            @RequestParam("upwd") String password) {

        User user = new User(name, Integer.parseInt(age), email, phone, password);
        boolean success = userService.addUser(user);
        return success ? "login" : "register";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/log")
    public String login(
            @RequestParam("un") String name,
            @RequestParam("upwd") String password) {

        boolean success = userService.loguser(name, password);
        return success ? "otp" : "login";
    }

    @PostMapping("/verifyotp")
    public String verifyOtp(@RequestParam("otp") String otp) {
        boolean valid = userService.verifyOtp(otp);
        return valid ? "dashboard" : "otp";
    }
}
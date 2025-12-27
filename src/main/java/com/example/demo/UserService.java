package com.example.demo;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private TokenRepo tokenRepo;

    @Autowired
    private MailSender mailSender;

    public boolean addUser(User user) {
        if (user != null) {
            userRepo.save(user);
            return true;
        }
        return false;
    }

    public boolean loguser(String name, String password) {
        User user = userRepo.findByName(name);
        if (user == null || !user.getPassword().equals(password)) {
            return false;
        }

        int otp = new Random().nextInt(900000) + 100000; // 100000 to 999999

        UserTokens existingToken = tokenRepo.findByUserId(user.getId());

        if (existingToken != null) {
            LocalDateTime createdTime = existingToken.getCreatedAt();
            LocalDateTime now = LocalDateTime.now();
            long secondsDiff = Duration.between(createdTime, now).getSeconds();

            if (secondsDiff > 60) {
                tokenRepo.delete(existingToken);
            } else {
                otp = Integer.parseInt(existingToken.getOtp()); // reuse existing OTP
            }
        }

        // Save new OTP if needed
        if (existingToken == null || Duration.between(existingToken.getCreatedAt(), LocalDateTime.now()).getSeconds() > 60) {
            UserTokens newToken = new UserTokens(String.valueOf(otp), user.getId(), LocalDateTime.now());
            tokenRepo.save(newToken);
        }

        // Send email
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("Your OTP Code");
        message.setText("Your OTP code is: " + otp + "\nIt is valid for 1 minute.");
        mailSender.send(message);

        return true;
    }

    public boolean verifyOtp(String otp) {
        UserTokens token = tokenRepo.findByOtp(otp);
        if (token == null) {
            return false;
        }

        LocalDateTime now = LocalDateTime.now();
        long secondsDiff = Duration.between(token.getCreatedAt(), now).getSeconds();

        if (secondsDiff > 60) {
            tokenRepo.delete(token); // expire old OTP
            return false;
        }

        // OTP valid → optionally delete after use for one-time use
        tokenRepo.delete(token);
        return true;
    }
}
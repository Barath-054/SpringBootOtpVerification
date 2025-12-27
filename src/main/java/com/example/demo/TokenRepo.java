package com.example.demo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TokenRepo extends JpaRepository<UserTokens, Integer> {
    UserTokens findByOtp(String otp);
    UserTokens findByUserId(int userId);
}
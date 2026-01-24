package com.scrum.srumapp.user.domain.service;

public interface PasswordEncoder {
    String encode(String rawPassword);
    
    boolean matches(String rawPassword, String encodedPassword);
}

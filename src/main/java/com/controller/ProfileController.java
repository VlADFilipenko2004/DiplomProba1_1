package com.controller;

import com.DTO.ProfileDTO;
import com.entity.User;
import com.mapper.ProfileMapper;
import com.repo.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final UserRepository userRepository;
    private final ProfileMapper profileMapper;

    @GetMapping("/me")
    public ResponseEntity<ProfileDTO> getCurrentUserProfile() {
        String passportIdentifier = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByPassportIdentifier(passportIdentifier)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден"));

        return ResponseEntity.ok(profileMapper.toProfileDto(user));
    }
}
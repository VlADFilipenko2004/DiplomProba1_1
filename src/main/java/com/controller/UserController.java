package com.controller;

import com.DTO.ProfileDTO;
import com.entity.Role;
import com.entity.User;
import com.mapper.ProfileMapper;
import com.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final ProfileMapper profileMapper;

    @GetMapping("/clients")
    @PreAuthorize("hasRole('ZHES')")
    public ResponseEntity<List<ProfileDTO>> getAllClients() {
        List<User> users = userRepository.findAll();

        List<ProfileDTO> dtos = users.stream()
                .filter(user -> user.getRoles().stream().anyMatch(role -> role.getName().equals("ROLE_CLIENT")))
                .map(profileMapper::toProfileDto)
                .toList();

        return ResponseEntity.ok(dtos);
    }
}
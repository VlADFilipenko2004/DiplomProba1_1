package com.service;

import com.DTO.JwtRequest;
import com.DTO.JwtResponse;
import com.entity.Role;
import com.entity.User;
import com.exception.AppError;
import com.repo.UserRepository;
import com.utils.JwtTokenUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final JwtTokenUtils jwtTokenUtils;
    private final UserDetailsService userDetailsService;

    public ResponseEntity<?> createAuthToken(JwtRequest authRequest) {
        User user = userRepository.findByPassportIdentifier(authRequest.getPassportIdentifier())
                .orElse(null);

        if (user == null || !user.getPhoneNumber().equals(authRequest.getPhoneNumber())) {
            return new ResponseEntity<>(new AppError(HttpStatus.UNAUTHORIZED.value(), "Неверный идентификационный номер или номер телефона"), HttpStatus.UNAUTHORIZED);
        }

        if (!user.isEnabled()) {
            return new ResponseEntity<>(new AppError(HttpStatus.FORBIDDEN.value(), "Аккаунт заблокирован"), HttpStatus.FORBIDDEN);
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(authRequest.getPassportIdentifier());
        String token = jwtTokenUtils.generateToken(userDetails);

        List<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .toList();

        return ResponseEntity.ok(new JwtResponse(token, roles));
    }
}
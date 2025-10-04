package com.DTO;

import lombok.Data;

import java.util.List;

@Data
public class ProfileDTO {
    private Long id;
    private String passportIdentifier;
    private String phoneNumber;
    private String fullName;
    private String email;
    private String photoUrl;
    private List<String> roles;
}
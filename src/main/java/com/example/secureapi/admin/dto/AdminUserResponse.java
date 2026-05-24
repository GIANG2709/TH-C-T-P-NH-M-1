package com.example.secureapi.admin.dto;

import com.example.secureapi.user.AppUser;
import com.example.secureapi.user.Role;

import java.util.Set;

public record AdminUserResponse(
        Long id,
        String fullName,
        String email,
        boolean enabled,
        Set<Role> roles) {

    public static AdminUserResponse from(AppUser user) {
        return new AdminUserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.isEnabled(),
                user.getRoles());
    }
}

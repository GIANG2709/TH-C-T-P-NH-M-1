package com.example.secureapi.admin;

import com.example.secureapi.admin.dto.AdminUserResponse;
import com.example.secureapi.admin.dto.UpdateRoleRequest;
import com.example.secureapi.admin.dto.UpdateStatusRequest;
import com.example.secureapi.user.AppUser;
import com.example.secureapi.user.AppUserRepository;
import com.example.secureapi.user.Role;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

@Service
public class AdminService {

    private final AppUserRepository userRepository;

    public AdminService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<AdminUserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(AdminUserResponse::from)
                .toList();
    }

    public AdminUserResponse getUserById(Long id) {
        return AdminUserResponse.from(findUserById(id));
    }

    public AdminUserResponse updateUserRole(Long id, UpdateRoleRequest request, AppUser currentAdmin) {
        AppUser user = findUserById(id);
        Role newRole = parseRole(request.role());

        if (currentAdmin.getId().equals(user.getId()) && newRole != Role.ROLE_ADMIN) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Admin cannot remove their own admin role");
        }

        user.setRoles(Set.of(newRole));
        return AdminUserResponse.from(userRepository.save(user));
    }

    public AdminUserResponse updateUserStatus(Long id, UpdateStatusRequest request, AppUser currentAdmin) {
        AppUser user = findUserById(id);

        if (currentAdmin.getId().equals(user.getId()) && !request.enabled()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Admin cannot disable their own account");
        }

        user.setEnabled(request.enabled());
        return AdminUserResponse.from(userRepository.save(user));
    }

    private AppUser findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private Role parseRole(String roleName) {
        try {
            return Role.valueOf(roleName);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid role");
        }
    }
}

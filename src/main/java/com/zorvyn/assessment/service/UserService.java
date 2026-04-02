package com.zorvyn.assessment.service;

import com.zorvyn.assessment.dto.*;
import com.zorvyn.assessment.entity.Role;
import com.zorvyn.assessment.entity.User;
import com.zorvyn.assessment.enums.RoleName;
import com.zorvyn.assessment.enums.UserStatus;
import com.zorvyn.assessment.exception.BadRequestException;
import com.zorvyn.assessment.exception.ResourceNotFoundException;
import com.zorvyn.assessment.repository.RoleRepository;
import com.zorvyn.assessment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public Page<UserResponse> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::mapToResponse);
    }

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        return mapToResponse(user);
    }

    @Transactional
    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            // Check if email is taken by another user
            if (!user.getEmail().equals(request.getEmail()) &&
                    userRepository.existsByEmail(request.getEmail())) {
                throw new BadRequestException("Email '" + request.getEmail() + "' is already registered");
            }
            user.setEmail(request.getEmail());
        }

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName());
        }

        userRepository.save(user);
        return mapToResponse(user);
    }

    @Transactional
    public UserResponse updateUserStatus(Long id, StatusUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        try {
            UserStatus status = UserStatus.valueOf(request.getStatus().toUpperCase());
            user.setStatus(status);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid status: '" + request.getStatus() +
                    "'. Allowed values: ACTIVE, INACTIVE");
        }

        userRepository.save(user);
        return mapToResponse(user);
    }

    @Transactional
    public UserResponse assignRoles(Long id, RoleAssignRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        Set<Role> roles = new HashSet<>();
        for (String roleName : request.getRoles()) {
            try {
                RoleName rn = RoleName.valueOf(roleName.toUpperCase());
                Role role = roleRepository.findByName(rn)
                        .orElseThrow(() -> new ResourceNotFoundException("Role", "name", roleName));
                roles.add(role);
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Invalid role: '" + roleName +
                        "'. Allowed values: ADMIN, ANALYST, VIEWER");
            }
        }

        user.setRoles(roles);
        userRepository.save(user);
        return mapToResponse(user);
    }

    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .status(user.getStatus().name())
                .roles(user.getRoles().stream()
                        .map(role -> role.getName().name())
                        .toList())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}

package com.zorvyn.assessment.service;

import com.zorvyn.assessment.dto.AuthResponse;
import com.zorvyn.assessment.dto.LoginRequest;
import com.zorvyn.assessment.dto.RegisterRequest;
import com.zorvyn.assessment.entity.Role;
import com.zorvyn.assessment.entity.User;
import com.zorvyn.assessment.enums.RoleName;
import com.zorvyn.assessment.enums.UserStatus;
import com.zorvyn.assessment.exception.BadRequestException;
import com.zorvyn.assessment.exception.UnauthorizedException;
import com.zorvyn.assessment.repository.RoleRepository;
import com.zorvyn.assessment.repository.UserRepository;
import com.zorvyn.assessment.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Check for duplicate username
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username '" + request.getUsername() + "' is already taken");
        }

        // Check for duplicate email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email '" + request.getEmail() + "' is already registered");
        }

        // Fetch default VIEWER role
        Role viewerRole = roleRepository.findByName(RoleName.VIEWER)
                .orElseThrow(() -> new RuntimeException("Default role VIEWER not found. Please initialize roles."));

        // Create user entity
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .status(UserStatus.ACTIVE)
                .roles(Set.of(viewerRole))
                .build();

        userRepository.save(user);

        // Generate JWT token
        String token = jwtUtil.generateToken(user.getUsername(), extractRoleNames(user));

        return AuthResponse.builder()
                .token(token)
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .roles(extractRoleNames(user))
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        // Check if user exists and is active
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

        // Reject inactive users
        if (user.getStatus() == UserStatus.INACTIVE) {
            throw new UnauthorizedException("Account is deactivated. Please contact an administrator.");
        }

        // Authenticate credentials
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );
        } catch (BadCredentialsException e) {
            throw new BadCredentialsException("Invalid username or password");
        }

        // Generate JWT token
        String token = jwtUtil.generateToken(user.getUsername(), extractRoleNames(user));

        return AuthResponse.builder()
                .token(token)
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .roles(extractRoleNames(user))
                .build();
    }

    private List<String> extractRoleNames(User user) {
        return user.getRoles().stream()
                .map(role -> role.getName().name())
                .toList();
    }
}

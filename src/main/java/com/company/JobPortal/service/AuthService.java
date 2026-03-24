package com.company.JobPortal.service;

import com.company.JobPortal.dto.LoginRequest;
import com.company.JobPortal.dto.LoginResponse;
import com.company.JobPortal.dto.RegisterRequest;
import com.company.JobPortal.entity.Role;
import com.company.JobPortal.entity.User;
import com.company.JobPortal.exception.UserAlreadyExistsException;
import com.company.JobPortal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public LoginResponse register(RegisterRequest request) {
        // Check existence
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Email already registered");
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UserAlreadyExistsException("Username already taken");
        }

        // Create user
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .role(request.getRole() != null ? request.getRole() : Role.CANDIDATE)
                .build();

        userRepository.save(user);

        // Auto-login after registration
        authenticate(user.getEmail(), request.getPassword());

        return buildLoginResponse(user);
    }

    public LoginResponse login(LoginRequest request) {
        authenticate(request.getEmail(), request.getPassword());
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return buildLoginResponse(user);
    }

    private void authenticate(String email, String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    private LoginResponse buildLoginResponse(User user) {
        return new LoginResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole()
        );
    }
}
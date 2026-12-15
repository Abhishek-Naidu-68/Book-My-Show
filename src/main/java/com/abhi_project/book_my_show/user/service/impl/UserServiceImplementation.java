
package com.abhi_project.book_my_show.user.service.impl;

import java.nio.charset.StandardCharsets;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.abhi_project.book_my_show.common.dto.PageResponse;
import com.abhi_project.book_my_show.common.exception.ResourceConflictException;
import com.abhi_project.book_my_show.common.exception.ResourceNotFoundException;

import com.abhi_project.book_my_show.security.service.JwtService;

import com.abhi_project.book_my_show.user.dto.*;
import com.abhi_project.book_my_show.user.entity.User;
import com.abhi_project.book_my_show.user.enums.Role;
import com.abhi_project.book_my_show.user.mapper.UserMapper;
import com.abhi_project.book_my_show.user.repository.UserRepository;
import com.abhi_project.book_my_show.user.service.UserService;

@Service
public class UserServiceImplementation
        implements UserService {

    private final UserRepository userRepository;

    private final UserMapper userMapper;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;

    public UserServiceImplementation(
            UserRepository userRepository,
            UserMapper userMapper,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    // 1. Customer registration

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {

        validatePasswordLength(request.password());

        if (userRepository.existsByEmailIgnoreCase(
                request.email())) {

            throw new ResourceConflictException(
                    "Email is already registered"
            );
        }

        String passwordHash = passwordEncoder.encode(
                request.password()
        );

        User user = userMapper.toEntity(
                request,
                passwordHash
        );

        try {

            User savedUser =
                    userRepository.saveAndFlush(user);

            return userMapper.toResponse(savedUser);

        } catch (DataIntegrityViolationException ex) {

            throw new ResourceConflictException(
                    "Unable to register account because of a data conflict"
            );
        }
    }

    // 2. User login

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {

        validatePasswordLength(request.password());

        try {

            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    request.email(),
                    request.password()
                )
            );

        } catch (AuthenticationException ex) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        User user = findUserByEmail(request.email());

        if (!user.isActive()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        String token = jwtService.generateToken(user);

        return new AuthResponse(
                token,
                "Bearer",
                jwtService.getExpirationSeconds(),
                userMapper.toResponse(user)
        );
    }

    // 3. Get current user profile

    @Override
    @Transactional(readOnly = true)
    public UserResponse getProfile(String email) {

        return userMapper.toResponse(
                findActiveUserByEmail(email)
        );
    }

    // 4. Update current user profile

    @Override
    @Transactional
    public UserResponse updateProfile(
            String email,
            UpdateProfileRequest request) {

        User user = findActiveUserByEmail(email);

        userMapper.updateEntity(request, user);

        userRepository.flush();

        return userMapper.toResponse(user);
    }

    // 5. Get user by ID - Admin

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {

        return userMapper.toResponse(
                findUserById(id)
        );
    }

    // 6. Get all users - Admin

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getAllUsers(
            int page,
            int size) {

        if (page < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination parameters"
            );
        }

        if ((long) page * size > Integer.MAX_VALUE) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Pagination offset is too large"
            );
        }

        PageRequest pageable = PageRequest.of(
                page,
                size,
                Sort.by("id").ascending()
        );

        return PageResponse.from(
                userRepository.findAll(pageable)
                        .map(userMapper::toResponse)
        );
    }

    // 7. Activate or deactivate user - Admin

    @Override
    @Transactional
    public UserResponse updateUserStatus(
            Long id,
            boolean active) {

        User user = findUserById(id);

        if (user.getRole() == Role.ADMIN) {

            throw new ResourceConflictException(
                    "Administrator status cannot be modified"
            );
        }

        user.setActive(active);

        userRepository.flush();

        return userMapper.toResponse(user);
    }

    // Helper methods

    private User findUserById(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "User not found with id: " + id
                    )
                );
    }

    private User findUserByEmail(String email) {

        return userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "User not found"
                    )
                );
    }

    private User findActiveUserByEmail(String email) {

        User user = findUserByEmail(email);

        if (!user.isActive()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Account is inactive"
            );
        }

        return user;
    }

    private void validatePasswordLength(String password) {

        if (password == null
                || password.getBytes(
                    StandardCharsets.UTF_8
                ).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must not exceed 72 UTF-8 bytes"
            );
        }
    }
}

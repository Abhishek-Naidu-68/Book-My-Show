
package com.abhi_project.book_my_show.user.service;

import com.abhi_project.book_my_show.common.dto.PageResponse;
import com.abhi_project.book_my_show.user.dto.*;

public interface UserService {

    UserResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    UserResponse getProfile(String email);

    UserResponse updateProfile(
            String email,
            UpdateProfileRequest request
    );

    UserResponse getUserById(Long id);

    PageResponse<UserResponse> getAllUsers(
            int page,
            int size
    );

    UserResponse updateUserStatus(
            Long id,
            boolean active
    );
}

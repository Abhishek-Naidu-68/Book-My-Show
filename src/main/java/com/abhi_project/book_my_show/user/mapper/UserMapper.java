
package com.abhi_project.book_my_show.user.mapper;

import org.springframework.stereotype.Component;

import com.abhi_project.book_my_show.user.dto.RegisterRequest;
import com.abhi_project.book_my_show.user.dto.UpdateProfileRequest;
import com.abhi_project.book_my_show.user.dto.UserResponse;
import com.abhi_project.book_my_show.user.entity.User;
import com.abhi_project.book_my_show.user.enums.Role;

@Component
public class UserMapper {

    public User toEntity(
            RegisterRequest request,
            String passwordHash) {

        return new User(
                request.fullName(),
                request.email(),
                passwordHash,
                request.phoneNumber(),
                Role.CUSTOMER
        );
    }

    public UserResponse toResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getRole(),
                user.isActive(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    public void updateEntity(
            UpdateProfileRequest request,
            User user) {

        user.setFullName(request.fullName());
        user.setPhoneNumber(request.phoneNumber());
    }
}

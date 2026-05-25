package com.todolist.service;

import com.todolist.dto.request.LoginRequest;
import com.todolist.dto.request.RefreshTokenRequest;
import com.todolist.dto.request.RegisterRequest;
import com.todolist.dto.response.LoginResponse;
import com.todolist.dto.response.UserProfileResponse;
import com.todolist.entity.User;

public interface AuthService {

    LoginResponse register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    LoginResponse refreshToken(RefreshTokenRequest request);

    void logout(String token);

    UserProfileResponse getProfile(Long userId);

    UserProfileResponse updateProfile(Long userId, String nickname, String avatarUrl);

    void changePassword(Long userId, String oldPassword, String newPassword);
}

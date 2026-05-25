package com.todolist.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.todolist.constant.RedisConstants;
import com.todolist.dto.request.LoginRequest;
import com.todolist.dto.request.RefreshTokenRequest;
import com.todolist.dto.request.RegisterRequest;
import com.todolist.dto.response.LoginResponse;
import com.todolist.dto.response.UserProfileResponse;
import com.todolist.entity.User;
import com.todolist.enums.UserRole;
import com.todolist.exception.BusinessException;
import com.todolist.mapper.UserMapper;
import com.todolist.service.AuthService;
import com.todolist.utils.JwtUtils;
import com.todolist.utils.RedisUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.concurrent.TimeUnit;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final RedisUtils redisUtils;

    public AuthServiceImpl(UserMapper userMapper,
                           PasswordEncoder passwordEncoder,
                           JwtUtils jwtUtils,
                           RedisUtils redisUtils) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
        this.redisUtils = redisUtils;
    }

    @Override
    @Transactional
    public LoginResponse register(RegisterRequest request) {
        // Check username uniqueness
        if (userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername())) > 0) {
            throw new BusinessException(1005, "Username already exists");
        }

        // Check email uniqueness
        if (userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getEmail, request.getEmail())) > 0) {
            throw new BusinessException(1006, "Email already registered");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setNickname(StrUtil.isNotBlank(request.getNickname())
                ? request.getNickname() : request.getUsername());
        user.setRole(UserRole.ROLE_USER.name());
        user.setIsEnabled(true);
        userMapper.insert(user);

        return buildLoginResponse(user);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername()));

        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(1004, "Invalid username or password");
        }

        if (Boolean.FALSE.equals(user.getIsEnabled())) {
            throw new BusinessException(1001, "Account is disabled");
        }

        return buildLoginResponse(user);
    }

    @Override
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        if (!jwtUtils.validateToken(request.getRefreshToken())) {
            throw new BusinessException(1002, "Invalid or expired refresh token");
        }

        Long userId = jwtUtils.getUserIdFromToken(request.getRefreshToken());
        String jti = jwtUtils.getJtiFromToken(request.getRefreshToken());

        // Verify refresh token exists in Redis
        String storedToken = (String) redisUtils.get(RedisConstants.REFRESH_TOKEN_PREFIX + userId);
        if (storedToken == null || !storedToken.equals(request.getRefreshToken())) {
            throw new BusinessException(1003, "Refresh token has been revoked");
        }

        // Remove old refresh token
        redisUtils.delete(RedisConstants.REFRESH_TOKEN_PREFIX + userId);

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(3005, "User not found");
        }

        return buildLoginResponse(user);
    }

    @Override
    public void logout(String token) {
        String jti = jwtUtils.getJtiFromToken(token);
        long expiration = jwtUtils.getExpirationFromToken(token);
        long ttl = expiration - Instant.now().toEpochMilli();

        if (ttl > 0) {
            redisUtils.set(RedisConstants.TOKEN_BLACKLIST_PREFIX + jti, "1", ttl, TimeUnit.MILLISECONDS);
        }

        Long userId = jwtUtils.getUserIdFromToken(token);
        redisUtils.delete(RedisConstants.REFRESH_TOKEN_PREFIX + userId);
    }

    @Override
    public UserProfileResponse getProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(3005, "User not found");
        }
        return toProfileResponse(user);
    }

    @Override
    @Transactional
    public UserProfileResponse updateProfile(Long userId, String nickname, String avatarUrl) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(3005, "User not found");
        }

        if (nickname != null) {
            user.setNickname(nickname);
        }
        if (avatarUrl != null) {
            user.setAvatarUrl(avatarUrl);
        }
        userMapper.updateById(user);

        return toProfileResponse(user);
    }

    @Override
    @Transactional
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(3005, "User not found");
        }

        if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
            throw new BusinessException(1004, "Old password is incorrect");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
    }

    private LoginResponse buildLoginResponse(User user) {
        String accessToken = jwtUtils.generateAccessToken(
                user.getId(), user.getUsername(), user.getRole());
        String refreshToken = jwtUtils.generateRefreshToken(user.getId());

        // Store refresh token in Redis
        redisUtils.set(RedisConstants.REFRESH_TOKEN_PREFIX + user.getId(),
                refreshToken, 30, TimeUnit.DAYS);

        long expiration = jwtUtils.getExpirationFromToken(accessToken);
        LocalDateTime expiresAt = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(expiration), ZoneId.systemDefault());

        return LoginResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .token(accessToken)
                .refreshToken(refreshToken)
                .expiresAt(expiresAt)
                .build();
    }

    private UserProfileResponse toProfileResponse(User user) {
        return UserProfileResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .nickname(user.getNickname())
                .avatarUrl(user.getAvatarUrl())
                .createdAt(user.getCreatedAt())
                .build();
    }
}

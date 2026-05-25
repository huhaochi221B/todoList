package com.todolist.dto.request;

import lombok.Data;

@Data
public class UpdateProfileRequest {

    private String nickname;
    private String avatarUrl;
}

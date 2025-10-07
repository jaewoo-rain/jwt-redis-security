package com.example.jwt_redis.member.dto;

import lombok.Data;

@Data
public class JoinRequest {
    private String username;
    private String password;
    private String nickName;
}

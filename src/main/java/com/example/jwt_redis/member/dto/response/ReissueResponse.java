package com.example.jwt_redis.member.dto.response;

import jakarta.servlet.http.HttpServletResponse;
import lombok.Builder;
import lombok.Data;
import org.springframework.http.HttpStatus;

@Data
@Builder
public class ReissueResponse {

    private String message;
    private HttpStatus status;
}

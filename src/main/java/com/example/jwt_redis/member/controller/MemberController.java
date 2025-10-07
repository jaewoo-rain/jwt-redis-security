package com.example.jwt_redis.member.controller;

import com.example.jwt_redis.jwt.JWTUtil;
import com.example.jwt_redis.member.dto.JoinRequest;
import com.example.jwt_redis.member.dto.response.ReissueResponse;
import com.example.jwt_redis.member.service.MemberService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;
    private final JWTUtil jwtUtil;

    @PostMapping("/join")
    public ResponseEntity<?> join(JoinRequest request){

        memberService.join(request);

        return ResponseEntity.ok("ok");
    }

    @PostMapping("/reissue")
    public ResponseEntity<ReissueResponse> reissue(
            HttpServletRequest request,
            HttpServletResponse response
    ){
        ReissueResponse result = memberService.reissue(request, response);

        return ResponseEntity
                .status(result.getStatus())
                .body(result);
    }

}

package com.example.jwt_redis.member.service;

import com.example.jwt_redis.jwt.JWTTokenRepository;
import com.example.jwt_redis.jwt.JWTUtil;
import com.example.jwt_redis.member.dto.JoinRequest;
import com.example.jwt_redis.member.dto.response.ReissueResponse;
import com.example.jwt_redis.member.entity.Member;
import com.example.jwt_redis.member.repository.MemberRepository;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

import static com.example.jwt_redis.jwt.JWTExpiredMs.refreshExpiredMs;

@Service
@Transactional
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final JWTUtil jwtUtil;
    private final JWTTokenRepository jwtTokenRepository;

    public void join(JoinRequest request){

        Member member = Member.create(
                request.getUsername(),
                bCryptPasswordEncoder.encode(request.getPassword()),
                request.getNickName());

        memberRepository.save(member);

    }

    public ReissueResponse reissue(HttpServletRequest request, HttpServletResponse response) {

        // 쿠키에서 refresh 추출
        String refresh = null;
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("refresh".equals(cookie.getName())) {
                    refresh = cookie.getValue();
                    break;
                }
            }
        }

        // 꺼낸 쿠키가 null 이라면
        if (refresh == null) {
            return ReissueResponse.builder()
                    .status(HttpStatus.BAD_REQUEST)
                    .message("refresh token null")
                    .build();
        }

        // 만료 검증
        try {
            jwtUtil.isExpired(refresh);
        } catch (ExpiredJwtException e) {
            return ReissueResponse.builder()
                    .status(HttpStatus.BAD_REQUEST)
                    .message("refresh token expired")
                    .build();
        }

        // 카테고리 확인
        String category = jwtUtil.getCategory(refresh);
        if (!"refresh".equals(category)) {
            return ReissueResponse.builder()
                    .status(HttpStatus.BAD_REQUEST)
                    .message("invalid refresh token")
                    .build();
        }

        // 사용자 정보 추출
        String username = jwtUtil.getUsername(refresh);
        String role = jwtUtil.getRole(refresh);
        String nickName = jwtUtil.getNickName(refresh);

        //DB에 저장되어 있는지 확인
        Boolean isExist = jwtTokenRepository.matches(username, refresh);
        if (!isExist) {

            return ReissueResponse.builder()
                    .status(HttpStatus.BAD_REQUEST)
                    .message("DB invalid refresh token")
                    .build();
        }

        // 새 access, refresh 발급
        String newAccess = jwtUtil.createJwt(nickName,"access", username, role, 600000L);
        String newRefresh = jwtUtil.createJwt(nickName,"refresh", username, role, 86400000L);

        // Refresh 토큰 저장 DB에 기존 토큰 삭제 후 새로운 토큰 저장하기
        saveRefreshToken(username, newRefresh);

        response.setHeader("Authorization", "Bearer " + newAccess);
        response.addCookie(createCookie("refresh", newRefresh));

        return ReissueResponse.builder()
                .status(HttpStatus.OK)
                .message("재발급 성공")
                .build();
    }

    // refresh 토큰 redis 저장하기
    private void saveRefreshToken(String username, String refresh) {

        jwtTokenRepository.save(username, refresh, Duration.ofMillis(refreshExpiredMs));

    }

    // 쿠키 만들기
    private Cookie createCookie(String key, String value) {
        Cookie cookie = new Cookie(key, value);
        cookie.setMaxAge(60*60*24);

        // https 사용할 경우
//        cookie.setSecure(true);

        cookie.setHttpOnly(true); // 자바스크립트로 접근 불가하게 막기

        return cookie;
    }
}
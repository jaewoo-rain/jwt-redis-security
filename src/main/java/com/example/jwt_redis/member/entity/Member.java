package com.example.jwt_redis.member.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Member {

    @Id @Column(name = "member_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    private String nickName;

    private String role;

    public static Member create(String username, String password, String nickName){
        Member member = new Member();
        member.username = username;
        member.password = password;
        member.nickName = nickName;
        member.role = "ADMIN";

        return member;
    }

    public static Member jwtCreate(String username, String nickName, String role){
        Member member = new Member();
        member.username = username;
        member.nickName = nickName;
        member.role = role;

        return member;
    }
}

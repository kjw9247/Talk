package com.example.demo.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.util.Date;

//HS512서명으로 JWT액세스 토큰을 발급하는 컴포넌트이다
//비밀키를 Base64 디코딩 후 HS512로 서명 : 안전한 기본값 사용
//expiration(분단위)로 만료 시간 명시
@Component
public class JwtTokenProvider {
    private final String secretKey;
    private final int expiration;
    private Key SECRET_KEY;

    public JwtTokenProvider(@Value("${jwt.secretKey}") String secretKey, @Value("${jwt.expiration}") int expiration) {
        this.secretKey = secretKey;
        this.expiration = expiration;
        //yml에 있는 원본 키값을 가져와서 HS512 로 암호화 시킴.
        SECRET_KEY = new SecretKeySpec(java.util.Base64.getDecoder().decode(secretKey), SignatureAlgorithm.HS512.getJcaName());
    }
    public String createToken(String email, String role) {
        //Claims는 payload 라고 보면 된다.
        Claims claims = Jwts.claims().setSubject(email);
        claims.put("role", role);
        Date now = new Date();//현재 시간을 구함.
        String token = Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(now)//발행 시간을 정함.
                //* 60 * 1000L은 1분을 밀리초로 변환하는 값이다
                .setExpiration(new Date(now.getTime()+expiration*60*1000L))//토큰의 유효기간
                .signWith(SECRET_KEY) //서명하기
                .compact();
        return token;
    }
}

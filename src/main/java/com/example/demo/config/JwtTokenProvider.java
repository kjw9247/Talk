package com.example.demo.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.util.Date;

/*
JWT 토큰을 발급하는 스프링 컴포넌트(싱글톤)
이메일과 권한(ROLE)정보를 안전하게 암호화해서 토큰으로 반환
이 토큰으로 사용자의 인증/인가를 처리
토큰은 만료시간이 정해져 있어서 보안성 높이고 세션리스(session less)서비스 구현에
적합하다.

 */
@Component
public class JwtTokenProvider {
    private final String secretKey;//인코딩한 시크릿값
    private final int expiration;
    private final Key SECRET_KEY;
    public JwtTokenProvider(@Value("${jwt.secret}") String secretKey, @Value("${jwt.expiration}") int expiration) {
        this.secretKey = secretKey;
        this.expiration = expiration;
        this.SECRET_KEY = new SecretKeySpec(java.util.Base64.getDecoder().decode(secretKey), SignatureAlgorithm.HS512.getJcaName());
    }
    /*
    토큰 생성하는 메서드 구현
    Claims생성
    토큰 생성
    토큰 반환
    - 로그인 시점에 사용자의 이메일과 권한을 기반으로 토큰을 생성한다.
    - 이 토큰은 리액트에게 전달되어서 이 후 모든 요청에 인증 정보로 사용된다
     */
    public String generateToken(String email, String role) {
        //Claims는 jwt토큰의 payload부분 의미함
        //각종 정보들을 payload에 담을 수 있다.
        Claims claims = Jwts.claims().setSubject(email);//주된 정보는 이메일주소사용
        claims.put("role", role);
        Date now = new Date();
        String token = null;
        token = Jwts.builder().setClaims(claims)
                .setIssuedAt(now) //토큰 발행시간
                .setExpiration(new Date(now.getTime() + expiration*60*1000L))
                .signWith(SECRET_KEY)//앞서 만든 key로 HS512 알고리즘 으로 서명
                .compact();//JWT문자열 직렬화해서 반환
        return token;
    }
}

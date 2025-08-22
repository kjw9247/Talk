package com.example.demo.service;

import com.example.demo.vo.AccessTokenVO;
import com.example.demo.vo.NaverProfileVO;
import com.example.demo.vo.RedirectVO;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

/*
클라이언트 to 서버
window.location.href = auth_uri
서버 to 서버 0 - 8000번서버에서 네이버 서버 다시 요청을 하기
RestClient 사용한다(RestTemplate는 비추천이다
 */
@Log4j2
@Service
public class NaverService {
    //네이버 accessToken발급 받기
    @Value("${spring.security.oauth2.client.registration.naver.client-id}")
    private String naverClientId;
    @Value("${spring.security.oauth2.client.registration.naver.client-secret}")
    private String naverClientSecret;
    @Value("${spring.security.oauth2.client.registration.naver.redirect-uri}")
    private String naverRedirectUri;

    public AccessTokenVO getAccessToken(String code) {
        log.info("getAccessToken : " + code);
        RestClient restClient = RestClient.create();
        // 자동으로 form-data형식으로 맞춰줌
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("grant_type", "authorization_code");
        params.add("code", code);
        params.add("redirect_uri", naverRedirectUri);
        params.add("client_id", naverClientId);
        params.add("client_secret", naverClientSecret);
        ResponseEntity<AccessTokenVO> res = restClient.post()
                .uri("\"https://nid.naver.com/oauth2.0/token")
                .header("Content-Type", "application/x-www-form-urlencoded")
                .body(params)
                .retrieve()
                .toEntity(AccessTokenVO.class);
        System.out.println(res.getBody());

        return res.getBody();
    }// end of getAccessToken

    public NaverProfileVO getNaverProfile(String accessToken) {
        log.info("getNaverProfile : " + accessToken);
        RestClient restClient = RestClient.create();
        ResponseEntity<NaverProfileVO> res = restClient.get()
                .uri("\"https://openapi.naver.com/v1/nid/me")
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .toEntity(NaverProfileVO.class);
        System.out.println(res.getBody());
        return res.getBody();
    }
}
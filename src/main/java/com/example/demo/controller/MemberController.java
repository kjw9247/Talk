package com.example.demo.controller;

import com.example.demo.config.JwtTokenProvider;
import com.example.demo.model.Member;
import com.example.demo.service.MemberService;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

//기초
//한정된 재료를 가지고 설계를 변경해 본다. - 클래스 설계
//아키텍쳐 변화 ->  추가 작업들 -> 설계괜찮다 or 별로다.


@Log4j2
@AllArgsConstructor
@RestController
@RequestMapping("/member/*")
public class MemberController {
    private final MemberService memberService;
    private final JwtTokenProvider jwtTokenProvider;
    @PostMapping("insert")
    public ResponseEntity<Long> insertMember (@RequestBody Member pmember){
        Member rmember = memberService.insertMember(pmember);
        return new ResponseEntity<>(rmember.getId(), HttpStatus.CREATED);
    }// end of insertMember
    @PostMapping("doLogin")
    public ResponseEntity<Map> doLogin(@RequestBody Member pmember){
        // 이메일과 비번 검증하기
        Member rmember = memberService.login(pmember);
        // 로그인이 성공하면 id와 토큰을 응답으로 보낸다
        // 토큰에서 payload부분만 꺼내면 사용자 이메일정보와 role정보를 추가로
        // 알아내는게 가능하다 - 클라이언트 사이드
        // 일치하면 AccessToken 발급하기
        String jwtToken = jwtTokenProvider.generateToken(rmember.getEmail(), rmember.getRole().toString());
        // ("id":1, "token":"dfgklj390wekrhlsd2adfgh2345")
        Map<String, Object> loginInfo = new HashMap<>();
        loginInfo.put("id", rmember.getId());
        // jwtToken accessToken이다. 이 토큰안에 세 개의 영역이 있다
        // header, payload(data), signature
        // 위에서 발급된 토큰을 jwt.io에 Encode value에 붙여 넣고 Decode된
        // 정보를 확인해 보면 payload에 이메일 정보와 role정보를 확인할 수 있다
        loginInfo.put("token", jwtToken);
        // loginInfo.put("role", rmember.getRole());
        // loginInfo.put("email", rmember.getEmail());
        return new ResponseEntity<>(loginInfo, HttpStatus.OK);
    }// end of doLogin
    @GetMapping("list")
    public ResponseEntity<List<Member>> memberList() {
        List<Member> mlist = memberService.memberList();
        return new ResponseEntity<>(mlist, HttpStatus.OK);
    }
}


/*
{
    "id": 2711624325, -> 회원가입 여부를 체크할 때 사용
    "connected_at": "2023-03-18T13:59:25Z",
    "properties": {
        "nickname": "김승수",
        "profile_image": "http://k.kakaocdn.net/dn/tIbZ1/btqG61DwzpR/hpORMpZP4SeIbl50NxO8N0/img_640x640.jpg",
        "thumbnail_image": "http://k.kakaocdn.net/dn/tIbZ1/btqG61DwzpR/hpORMpZP4SeIbl50NxO8N0/img_110x110.jpg"
    },
    "kakao_account": {
        "profile_nickname_needs_agreement": false,
        "profile_image_needs_agreement": false,
        "profile": {
            "nickname": "김승수",
            "thumbnail_image_url": "http://k.kakaocdn.net/dn/tIbZ1/btqG61DwzpR/hpORMpZP4SeIbl50NxO8N0/img_110x110.jpg",
            "profile_image_url": "http://k.kakaocdn.net/dn/tIbZ1/btqG61DwzpR/hpORMpZP4SeIbl50NxO8N0/img_640x640.jpg",
            "is_default_image": false,
            "is_default_nickname": false
        },
        "has_email": true,
        "email_needs_agreement": false,
        "is_email_valid": true,
        "is_email_verified": true,
        "email": "kimjoy70@hotmail.com"
    }
}

 */
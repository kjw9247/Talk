package com.example.demo.controller;

import com.example.demo.config.JwtTokenProvider;
import com.example.demo.model.Member;
import com.example.demo.service.MemberService;
import com.example.demo.service.NaverService;
import com.example.demo.vo.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Log4j2
@RestController
@RequestMapping("/member")
public class MemberController {
    private final MemberService memberService;
    private final JwtTokenProvider jwtTokenProvider;
    private final NaverService naverService;
    public MemberController(MemberService memberService, JwtTokenProvider jwtTokenProvider, NaverService naverService) {
        this.memberService = memberService;
        this.jwtTokenProvider = jwtTokenProvider;
        this.naverService = naverService;
    }
    @PostMapping("/naver/doLogin")
    public ResponseEntity<Map> naverLogin (@RequestBody RedirectVO redirectVO){
        log.info("naverLogin");
        Map<String, Object> loginInfo = new HashMap<>();
        // accessToken에 대한 발급을 처리하는 코드
        AccessTokenVO accessTokenVO =
                naverService.getAccessToken(redirectVO.getCode());
        // 위에서 받아온 accessToken 을 파라미터로 넘겨서 프로필을 받아온다
        NaverProfileVO naverProfileVO =
                naverService.getNaverProfile(accessTokenVO.getAccess_token());
        /*
        // 만일 회원가입이 되어 있지 않다면 자동으로 회원가입 처리하기
        Member rmember =
                memberService.getMemberBySocialId(naverProfileVO.getResponse().getId());
        // rmember가 null이면 select결과가 없다 - 회원가입이 되어 있지 않다
        if(rmember == null){
            memberService.createOauth(naverProfileVO.getResponse().getId(), naverProfileVO.getResponse().getEmail(), "NAVER");
        }
        */
        String jwtToken = jwtTokenProvider.createToken(naverProfileVO.getResponse().getEmail(), "USER");
        loginInfo.put("id", naverProfileVO.getResponse().getId());
        loginInfo.put("token", jwtToken);
        return new ResponseEntity<>(loginInfo, HttpStatus.OK);
    }
    @PostMapping("/create")
    public ResponseEntity<?> memberCreate(@RequestBody MemberSaveReqVO memberSaveReqVO) {
        Member member = memberService.create(memberSaveReqVO);
        return new ResponseEntity<>(member.getId(), HttpStatus.CREATED);
    }

    @PostMapping("/doLogin")
    public ResponseEntity<?> doLogin(@RequestBody MemberLoginReqVO memberLoginReqVO) {
        //email, pasword 검증
        Member member = memberService.login(memberLoginReqVO);
        //일치하면 access토큰 발급
        //아래서 발급받은 토큰을 jwt.io에 Encoded에 붙여넣고 Decoded된 정보확인할것.
        String jwtToken = jwtTokenProvider.createToken(member.getEmail(), member.getRole().toString());
        //{"id":1, "token":"abcwerklwerwerklwe"}
        Map<String,Object> loginInfo = new HashMap<>();
        loginInfo.put("id", member.getId());
        loginInfo.put("token", jwtToken);
        loginInfo.put("name", member.getName());
        loginInfo.put("email", member.getEmail());
        return new ResponseEntity<>(loginInfo, HttpStatus.OK);
    }
    //postman에서 회원목록 조회시 doLogin요청에서 아래 내용 추가하기
    /*
    var jsonData = pm.response.json();
    pm.environment.set("my_totken", jsonData.token);
     */
    @GetMapping("/list")
    public ResponseEntity<?> memberList() {
        List<MemberListResVO> dtos = memberService.findAll();
        return new ResponseEntity<>(dtos, HttpStatus.OK);
    }
}

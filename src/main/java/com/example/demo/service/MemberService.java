package com.example.demo.service;

import com.example.demo.model.Member;
import com.example.demo.repository.MemberRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/*
의존성 주입 방식
1. Autowired 사용 - setter 객체 주입법 코드 - 레거시
2. final 사용 - 생성자 객체 주입법 코드
*/
@Log4j2
@AllArgsConstructor
@Service
public class MemberService {
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    public Member insertMember(Member pmember) {
        // 이미 가입되어 있는 이메일 검증한다
        // Optional 에는 isPresent()가 내장되어 있음
        if(memberRepository.findByEmail(pmember.getEmail()).isPresent()){
            throw new IllegalArgumentException("입력받은 이메일이 존재합니다.");
        }
        Member newMember = Member.builder()
                .email(pmember.getEmail())
                .name(pmember.getName())
                .password(passwordEncoder.encode(pmember.getPassword()))
                .build();
        Member rmember = memberRepository.save(newMember);
        return rmember;
    }

    public Member login(Member pmember) {
        Member rmember = memberRepository.findByEmail(pmember.getEmail())
                .orElseThrow(()-> new EntityNotFoundException("존재하지 않는 이메일입니다."));
            if(!passwordEncoder.matches(pmember.getPassword(), rmember.getPassword())){
                throw new IllegalArgumentException(("비밀번호가 일치하지 않습니다."));
            }
            log.info(rmember);
            return rmember;

    }

    public List<Member> memberList() {
        List<Member> mlist = memberRepository.findAll();
        return mlist;
    }
}

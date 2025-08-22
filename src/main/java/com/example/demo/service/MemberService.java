package com.example.demo.service;

import com.example.demo.model.Member;
import com.example.demo.repository.MemberRepository;
import com.example.demo.vo.MemberListResVO;
import com.example.demo.vo.MemberLoginReqVO;
import com.example.demo.vo.MemberSaveReqVO;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class MemberService {
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    public MemberService(MemberRepository memberRepository, PasswordEncoder passwordEncoder) {
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Member create(MemberSaveReqVO memberSaveReqVO) {
        //이미 가입되어 있는 이메일 검증
        //Optional 에는 isPresent() 가 내장되어 있다.
        if(memberRepository.findByEmail(memberSaveReqVO.getEmail()).isPresent()){
            throw new IllegalArgumentException("이미 존재하는 이메일 입니다.");
        }
        Member newMember = Member.builder()
                        .name(memberSaveReqVO.getName())
                        .email(memberSaveReqVO.getEmail())
                        .password(passwordEncoder.encode(memberSaveReqVO.getPassword()))
                        .build();
        Member member = memberRepository.save(newMember);
        return member;
    }

    public Member login(MemberLoginReqVO memberLoginReqVO) {
        Member member = memberRepository.findByEmail(memberLoginReqVO.getEmail())
                .orElseThrow(()->new EntityNotFoundException("존재하지 않는 이메일 입니다."));
        if(!passwordEncoder.matches(memberLoginReqVO.getPassword(), member.getPassword())){
            throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
        }
        return member;
    }

    public List<MemberListResVO> findAll() {
        List<Member> members = memberRepository.findAll();
        List<MemberListResVO> memberListResDtos = new ArrayList<>();
        for(Member member : members){
            MemberListResVO memberListResDto = new MemberListResVO();
            memberListResDto.setId(member.getId());
            memberListResDto.setName(member.getName());
            memberListResDto.setEmail(member.getEmail());
            memberListResDtos.add(memberListResDto);
        }//end of for
        return memberListResDtos;
    }//end of findAll
}

package com.example.demo.repository;

import com.example.demo.model.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {
    // 인터페이스에 선언된 메서드는 모두 추상 메서드이다
    // 그래서 구현체 클래스가 필요한데 Spring JPA대신 해줌
    // select * from member where email = x
    Optional<Member> findByEmail(String email);
}

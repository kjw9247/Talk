package com.example.demo.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Builder // 생성자에 대한 오버로딩 생략함 - 생성 가능한 생성자 모드를 굳이 만들지 않는다
@AllArgsConstructor // 모든생성자
@NoArgsConstructor // 디폴트생성자
@Data // getter와 setter
public class Member {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // auto increment
    private String name;
    @Column(nullable = false, unique = true)
    private String email;
    private String password;
    // 입력이 없을 땐 기본값으로 USER를 적용함
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Role role = Role.USER;

}

package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
public class TalkRoom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    @Builder.Default //디폴트값 N을 위해 Default까지 붙임.
    private String isGroupChat="N";
    //아래 설정은 TalkRoom이 삭제되는 경우를 고려한 코드이다.
    @OneToMany(mappedBy = "talkRoom", cascade = CascadeType.REMOVE)
    private List<TalkParticipant> talkParticipants = new ArrayList<>();
    //orphanRemoval은 삭제되는 테이블과 관련된 또 다른 테이블(자식테이블)도 삭제하는 옵션이다.
    @OneToMany(mappedBy = "talkRoom", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<TalkMessage> talkMessages = new ArrayList<>();
    @CreationTimestamp //자동으로 생성되는 어노테이션
    private LocalDateTime createdTime;
    @UpdateTimestamp
    private LocalDateTime updatedTime;
}

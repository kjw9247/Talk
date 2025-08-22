package com.example.demo.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
public class ReadStatus{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    //LAZY옵션은 ChatRoom을 참조해야할 때 조회하겠다.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "talk_room_id", nullable = false)
    private TalkRoom talkRoom;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "talk_message_id", nullable = false)
    private TalkMessage talkMessage;
    @Column(nullable = false)
    private Boolean isRead;
    public void updateIsRead(boolean isRead) {
        this.isRead = isRead;
    }
    @CreationTimestamp //자동으로 생성되는 어노테이션
    private LocalDateTime createdTime;
    @UpdateTimestamp
    private LocalDateTime updatedTime;
}
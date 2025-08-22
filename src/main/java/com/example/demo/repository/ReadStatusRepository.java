package com.example.demo.repository;

import com.example.demo.model.Member;
import com.example.demo.model.ReadStatus;
import com.example.demo.model.TalkRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReadStatusRepository extends JpaRepository<ReadStatus, Long> {
    List<ReadStatus> findByTalkRoomAndMember(TalkRoom talkRoom, Member member);

    Long countByTalkRoomAndMemberAndIsReadFalse(TalkRoom talkRoom, Member member);
}

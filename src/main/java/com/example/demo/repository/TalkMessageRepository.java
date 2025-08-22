package com.example.demo.repository;

import com.example.demo.model.TalkMessage;
import com.example.demo.model.TalkRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TalkMessageRepository extends JpaRepository<TalkMessage, Long> {
    List<TalkMessage> findByTalkRoomOrderByCreatedTimeAsc(TalkRoom talkRoom);
}

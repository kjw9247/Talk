package com.example.demo.repository;

import com.example.demo.model.TalkRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TalkRoomRepository extends JpaRepository<TalkRoom, Long> {
    List<TalkRoom> findByIsGroupChat(String isGroupChat);
}

package com.example.demo.repository;

import com.example.demo.model.Member;
import com.example.demo.model.TalkParticipant;
import com.example.demo.model.TalkRoom;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TalkParticipantRepository extends JpaRepository<TalkParticipant,Long> {
    //참여자 채팅방 목록 가져오기
    List<TalkParticipant> findByTalkRoom(TalkRoom talkRoom);

    Optional<TalkParticipant> findByTalkRoomAndMember(TalkRoom talkRoom, Member member);
    //모든 참여자 가져오기
    List<TalkParticipant> findAllByMember(Member member);
    //JPQL을 사용함 - 조인문을 사용하기 위해서
    @Query("SELECT cp1.talkRoom FROM TalkParticipant cp1 JOIN TalkParticipant cp2 ON cp1.talkRoom.id=cp2.talkRoom.id WHERE cp1.member.id= :myId AND cp2.member.id= :otherMemberId AND cp1.talkRoom.isGroupChat='N'")
    Optional<TalkRoom> findExistingPrivateRoom(@Param("myId") Long myId, @Param("otherMemberId") Long otherMemberId);
}

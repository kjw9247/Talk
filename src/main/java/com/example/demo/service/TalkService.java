package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import com.example.demo.vo.MyTalkListResVO;
import com.example.demo.vo.TalkMessageVO;
import com.example.demo.vo.TalkRoomListResVO;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Log4j2
@Service
@Transactional
public class TalkService {
    private final TalkParticipantRepository talkParticipantRepository;
    private final TalkRoomRepository talkRoomRepository;
    private final TalkMessageRepository talkMessageRepository;
    private final ReadStatusRepository readStatusRepository;
    private final MemberRepository memberRepository;

    public TalkService(TalkParticipantRepository talkParticipantRepository, TalkRoomRepository talkRoomRepository, TalkMessageRepository talkMessageRepository, ReadStatusRepository readStatusRepository, MemberRepository memberRepository) {
        this.talkParticipantRepository = talkParticipantRepository;
        this.talkRoomRepository = talkRoomRepository;
        this.talkMessageRepository = talkMessageRepository;
        this.readStatusRepository = readStatusRepository;
        this.memberRepository = memberRepository;
    }
    //1.첫번째로 작성 하기 -> 2. 채팅방 만드는 코드 작성한다
    //채팅방 만들기와 채팅방 목록 가져오기, 그리고 채팅방 참여하기 가 구현되어 있어야
    //아래 코드가 작동된다
    public void saveMessage(Long roomId, TalkMessageVO talkMessageVO) {
        //채팅방 조회
        TalkRoom talkRoom = talkRoomRepository.findById(roomId).orElseThrow(() ->
                new EntityNotFoundException("채팅방을 찾을 수 없다."));
        //보낸사람 조회
        Member sender = memberRepository.findByEmail(talkMessageVO.getSenderEmail()).orElseThrow(() ->
                new EntityNotFoundException("보낸 사람을 찾을 수 없다"));
        //메시지 저장 - 메시지 저장 위해서 채팅방과 보낸사람 조회를 함
        TalkMessage talkMessage = TalkMessage.builder()
                .talkRoom(talkRoom)
                .member(sender)
                .content(talkMessageVO.getMessage())
                .build();
        talkMessageRepository.save(talkMessage);
        //사용자 별로 읽음 여부 저장
        //참여자 목록을 DB에서 가져온다. - 참여자 별로 메시지를 읽었는지 여부를 확인해야 함
        List<TalkParticipant> talkParticipants = talkParticipantRepository.findByTalkRoom(talkRoom);
        //참여자 목록을 꺼내서 읽음 여부를 처리해줘야 한다
        for (TalkParticipant cp : talkParticipants) {
            ReadStatus readStatus = ReadStatus.builder()
                    .talkRoom(talkRoom)
                    .member(cp.getMember())
                    .talkMessage(talkMessage)
                    //보낸사람과 다르면 false 보낸사람과 같으면 true
                    .isRead(cp.getMember().equals(sender)) //보낸사람에 대해서 true설정
                    .build();
            readStatusRepository.save(readStatus);
        }//end of for
    }//end of saveMessage
    //2. 채팅방 만들기 구현
    //public void createGroupRoom(String roomName) {
    public void createGroupRoom(Map<String,Object> map) {
        log.info("createGroupRoom: ");
        //방을 만드는 사람은 방에 참여자로 등록한다.- 방을 만드는 사람 정보를 찾아야 한다.
        //로그인을 한 후에 사용하는 채팅이므로 Authentication안에 이메일 정보와 role정보가 들어있다.
        String myEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        myEmail = map.get("email").toString();
        log.info("Authentication에 있는 이메일 정보 : "+myEmail);
        Member member = memberRepository.findByEmail(myEmail).orElseThrow(() -> new EntityNotFoundException("Member cannot be found"));
        //채팅방 생성
        TalkRoom talkRoom = TalkRoom.builder()
                .name(map.get("roomName").toString())
                .isGroupChat("Y")
                .build();
        talkRoomRepository.save(talkRoom);
        //채팅 참여자로 개설자를 추가
        TalkParticipant chatParticipant = TalkParticipant.builder()
                .talkRoom(talkRoom)
                .member(member)
                .build();
        talkParticipantRepository.save(chatParticipant);
    }//end of createGroupRoom
    //세번째 - 그룹채팅목록 조회
    public List<TalkRoomListResVO> getGroupchatRooms() {
        //단체 채팅방만 조회해야 한다. 파라미터 Y가 단체 채팅방이다
        List<TalkRoom> talkRooms = talkRoomRepository.findByIsGroupChat("Y");
        List<TalkRoomListResVO> dtos = new ArrayList<>();
        for(TalkRoom cr : talkRooms) {
            TalkRoomListResVO dto = TalkRoomListResVO.builder()
                    .roomId((cr.getId()))
                    .roomName(cr.getName())
                    .build();
            dtos.add(dto);
        }//end of for
        return dtos;
    }
    //네번째 - 그룹채팅방 참여
    //public void addParticipantToGroupChat(Long roomId) {
    public void addParticipantToGroupChat(Map<String,Object> pmap, Long  roomId) {
        log.info("addParticipantToGroupChat roomId = {}", roomId);
        //채팅방 조회
        TalkRoom talkRoom = talkRoomRepository.findById(roomId).orElseThrow(() -> new EntityNotFoundException("Room cannot be found"));
        log.info(talkRoom.toString());
        //member 조회
        //Member member = memberRepository.findByEmail(SecurityContextHolder.getContext().getAuthentication().getName()).orElseThrow(() -> new EntityNotFoundException("Member cannot be found"));
        Member member = memberRepository.findByEmail(pmap.get("email").toString()).orElseThrow(() -> new EntityNotFoundException("Member cannot be found"));
        //1:1채팅방 구현을 위해 추가되는 부분 - 그룹채팅일때만 참여가 가능하게 구현함.
        if(talkRoom.getIsGroupChat().equals("N")) {
            throw new IllegalArgumentException("그룹채팅이 아닙니다.");
        }
        //이미 참여자 인지 검증한다. - 사람과 방을 기준으로 찾아본다
        Optional<TalkParticipant> participant = talkParticipantRepository.findByTalkRoomAndMember(talkRoom, member);
        if(!participant.isPresent()) {//앞에 !있는지 유무체크 - 참여자가 아니라면 아래 진행함.
            //TalkParticipant객체생성 후 저장 -  이 부분은 메소드로 분리함.
            addParticipantToRoom(talkRoom, member);
        }
    }//end of addParticipantToGroupChat
    //ChatParticipant객체생성 후 저장 -  이 부분은 메소드로 분리함.
    public void addParticipantToRoom(TalkRoom talkRoom, Member member) {
        TalkParticipant talkParticipant = TalkParticipant.builder()
                .talkRoom(talkRoom)
                .member(member)
                .build();
        talkParticipantRepository.save(talkParticipant);
    }//end of addParticipantToRoom

    public List<TalkMessageVO> getChatHistory(Map<String,Object> pmap, Long roomId) {
        log.info("getChatHistory roomId = {}", roomId);
        //이 방에 참여자가 아니면 들어가면 안된다.
        // 내가 해당 채팅방의 참여자가 아닐 경우 에러
        //채팅방 조회
        TalkRoom talkRoom = talkRoomRepository.findById(roomId).orElseThrow(() -> new EntityNotFoundException("Room cannot be found"));
        //member 조회
        //Member member = memberRepository.findByEmail(SecurityContextHolder.getContext().getAuthentication().getName()).orElseThrow(() -> new EntityNotFoundException("Member cannot be found"));
        Member member = memberRepository.findByEmail(pmap.get("email").toString()).orElseThrow(() -> new EntityNotFoundException("Member cannot be found"));
        List<TalkParticipant> chatParticipants = talkParticipantRepository.findByTalkRoom(talkRoom);
        boolean check = false;//내가 채팅방에 들어 있는지 여부
        for (TalkParticipant cp : chatParticipants) {
            if(cp.getMember().equals(member)) {
                check = true;
            }
        }//end of for
        if(!check)  throw new IllegalArgumentException("본인이 속하지 않은 채팅방 입니다.");
        //특정 room에 대한 message 조회
        List<TalkMessage> chatMessages = talkMessageRepository.findByTalkRoomOrderByCreatedTimeAsc(talkRoom);
        List<TalkMessageVO> chatMessageDtos = new ArrayList<>();
        for(TalkMessage cm : chatMessages) {
            TalkMessageVO chatMessageDto = TalkMessageVO.builder()
                    .message(cm.getContent())
                    .senderEmail(cm.getMember().getEmail())
                    .build();
            chatMessageDtos.add(chatMessageDto);
        }//end of for
        return chatMessageDtos;
    }//end of getChatHistory
    //subscribe할 때 부터 참여자 인지 아닌지 검증하기 위해 추가된 코드임. step5에서 추가됨.
    //아래 코드는 ChatService에서 호출하고 있음.
    public boolean isRoomParticipant(String email, Long roomId) {
        //채팅방 조회
        TalkRoom talkRoom = talkRoomRepository.findById(roomId).orElseThrow(() -> new EntityNotFoundException("Room cannot be found"));
        //member 조회
        Member member = memberRepository.findByEmail(email).orElseThrow(() -> new EntityNotFoundException("Member cannot be found"));
        List<TalkParticipant> chatParticipants = talkParticipantRepository.findByTalkRoom(talkRoom);
        for(TalkParticipant cp : chatParticipants) {
            if(cp.getMember().equals(member)) {
                return true;
            }
        }//end of for
        return false;
    }//end of isRoomParticipant
    //여섯번째 - 메시지 읽음 처리
    public void messageRead(Map<String,Object> pmap, Long roomId) {
        log.info("messageRead" + pmap.get("email").toString());
        //어떤 사람이 roomId에 있는 모든 메시지를 읽었다고 처리함.
        //채팅방 조회
        TalkRoom talkRoom = talkRoomRepository.findById(roomId).orElseThrow(() -> new EntityNotFoundException("Room cannot be found"));
        //member 조회
        Member member = memberRepository.findByEmail(pmap.get("email").toString()).orElseThrow(() -> new EntityNotFoundException("Member cannot be found"));
        List<ReadStatus> readStatuses = readStatusRepository.findByTalkRoomAndMember(talkRoom, member);
        for(ReadStatus rs : readStatuses) {
            //update에 대해서는 별도로 save처리 안해줘도 된다. 이것을 더티체킹이라함.
            //영속성 컨텍스트에 로드된 엔티티 객체들에 대해 객체의 속성이 원래 상태와 비교하여
            //변경되었는지를 확인하는 과정을 말함.
            rs.updateIsRead(true);

        }//end of for
    }

    public List<MyTalkListResVO> getMyChatRooms() {
        Member member = memberRepository.findByEmail(SecurityContextHolder.getContext().getAuthentication().getName()).orElseThrow(() -> new EntityNotFoundException("Member cannot be found"));
        List<TalkParticipant> chatParticipants = talkParticipantRepository.findAllByMember(member);
        List<MyTalkListResVO> chatListResDtos = new ArrayList<>();
        for(TalkParticipant cp : chatParticipants) {
            //갯수를 구하는데 단톡방으로 필터링하고 회원정보로 필터링하고 읽기여부가 false인 것의 수를 구한다
            Long count = readStatusRepository.countByTalkRoomAndMemberAndIsReadFalse(cp.getTalkRoom(), member);
            MyTalkListResVO dto = MyTalkListResVO.builder()
                    .roomId(cp.getTalkRoom().getId())
                    .roomName(cp.getTalkRoom().getName())
                    .isGroupChat(cp.getTalkRoom().getIsGroupChat())
                    .unReadCount(count)
                    .build();
            chatListResDtos.add(dto);
        }//end of for
        return chatListResDtos;
    }//end of getMyChatRooms

    public void leaveGroupTalkRoom(Map<String, Object> pmap, Long roomId) {
        // select * from talk_room where roomId = 1 -> null
        TalkRoom talkRoom = talkRoomRepository.findById(roomId).orElseThrow(() ->
                new EntityNotFoundException("Room can not found"));
        // member조회
        Member member = memberRepository.findByEmail(pmap.get("email").toString()).orElseThrow(() ->
                new EntityNotFoundException("Member can not found"));
        // 단체 톡일 경우에만 의미가 있다 / 개인톡일 경우에는 나가기 구현 없다
        if(talkRoom.getIsGroupChat().equals("N")){
            throw new IllegalArgumentException("단톡방이 아닙니다");
        }
        // 참여자 객체를 찾아온다
        TalkParticipant tp = talkParticipantRepository.findByTalkRoomAndMember(talkRoom, member).orElseThrow(() ->
                new EntityNotFoundException("참여자를 찾을 수 없습니다"));
        talkParticipantRepository.delete(tp);
        // 남은 참여자가 있는지 확인하기
        List<TalkParticipant> participants = talkParticipantRepository.findByTalkRoom(talkRoom);
        // 만일 남은 참여자가 하나도 없다면 방정보를 삭제한다
        if(participants.isEmpty()){
            talkRoomRepository.delete(talkRoom);
        }
    }// end of leaveGroupTalkRoom
}

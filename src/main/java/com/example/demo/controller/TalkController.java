package com.example.demo.controller;

import com.example.demo.service.TalkService;
import com.example.demo.vo.MyTalkListResVO;
import com.example.demo.vo.TalkMessageVO;
import com.example.demo.vo.TalkRoomListResVO;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Log4j2
@RestController
@RequestMapping("/talk")
public class TalkController {
    private final TalkService talkService;

    public TalkController(TalkService talkService) {
        this.talkService = talkService;
    }
    //2.메시지 저장하기 작성 후 아래 코드 작성하기
    //그룹 채팅방 개설
    @PostMapping("/room/group/create")
    //public ResponseEntity<?> createGroupRoom(@RequestParam String roomName) {
    public ResponseEntity<?> createGroupRoom(@RequestBody Map<String,Object> map) {
        log.info("createGroupRoom: " + map);
        talkService.createGroupRoom(map);
        return ResponseEntity.ok().build();//특별히 리턴할게 없을 때 이렇게 쓴다.
    }//end of createGroupRoom

    //그룹 채팅 목록 조회 - 세번째 작업
    @GetMapping("/room/group/list")
    public ResponseEntity<?> getGroupChatRooms() {
        log.info("getGroupChatRooms");
        List<TalkRoomListResVO> talkRooms = talkService.getGroupchatRooms();
        return new ResponseEntity<>(talkRooms, HttpStatus.OK);
    }//end of getGroupChatRooms

    //그룹 채팅방 참여 - 네번째 작업
    @PostMapping("/room/group/{roomId}/join")
    //public ResponseEntity<?> joinGroupChatRoom(@PathVariable Long roomId) {
    public ResponseEntity<?> joinGroupChatRoom(@RequestBody Map<String,Object> pmap, @PathVariable("roomId") Long roomId) {
        log.info("joinGroupChatRoom");
        //내가 그룹채팅방에 참여하는 것이므로 roomId만 넘긴다.
        //나는 이미 로그인을 한 상태이므로 authentication에 내 이메일정보가 들어있다.
        talkService.addParticipantToGroupChat(pmap, roomId);
        return ResponseEntity.ok().build();//특별히 리턴할게 없을 때 이렇게 쓴다.
    }

    //이전 메시지 조회 - 다섯번째
    @GetMapping("/history/{roomId}")
    public ResponseEntity<?> getChatHistory(@RequestParam Map<String,Object> pmap,@PathVariable Long roomId) {
        log.info("getChatHistory");
        List<TalkMessageVO> chatMessageDtos = talkService.getChatHistory(pmap, roomId);
        return new ResponseEntity<>(chatMessageDtos, HttpStatus.OK);
    }//end of getChatHistory

    //채팅메시지 읽음처리 - 여섯번째
    //보내는 시점에 메시지를 읽었는지 처리하는 방법이 있을 것이다.
    //누가 subscribe를 하고 있는지를 체크해서 읽었는지 처리하는 것은 복잡하다
    //여기서는 좀 더 쉬운 방법으로 화면을 이동하거나 채팅화면을 나갈 때 읽음 처리한다
    //특정 roomId에 쌓여 있는 메시지는 모두 읽었다고 처리한다
    @PostMapping("/room/{roomId}/read")
    public ResponseEntity<?> messageRead(@RequestBody Map<String,Object> pmap, @PathVariable Long roomId) {
        log.info("messageRead");
        talkService.messageRead(pmap,roomId);
        return ResponseEntity.ok().build();
    }//end of messageRead

    //내 채팅방 목록 조회 : roomId, roomName, 그룹채팅 여부, 메시지 읽음개수
    @GetMapping("/my/rooms")
    public ResponseEntity<?> getMyChatRooms() {
        log.info("getMyChatRooms");
        List<MyTalkListResVO> myChatListResDtos = talkService.getMyChatRooms();
        return new ResponseEntity<>(myChatListResDtos, HttpStatus.OK);
    }//end of getMyChatRooms

    //단톡방에서 나가기
    //1:1채팅 나가기는 의미가 없으므로 나가기 기능을 막아 둔다
    //내가 채팅한 것은 남긴다. 그리고 읽음 여부도 남긴다
    //참여자 객체는 삭제한다. 모두가 나갔다면 모든 엔티티를 삭제한다.
    @DeleteMapping("/room/group/{roomId}/leave")
    public ResponseEntity<?> leaveGroupRooms(@RequestParam Map<String, Object> pmap, @PathVariable Long roomId){
        log.info("leaveGroupRooms");
        talkService.leaveGroupTalkRoom(pmap, roomId);
        return ResponseEntity.ok().build();
    }


    //개인 채팅방 개설 또는 기존 roomId 리턴

}

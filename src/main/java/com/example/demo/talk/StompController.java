package com.example.demo.talk;

import com.example.demo.service.TalkService;
import com.example.demo.vo.TalkMessageVO;
import lombok.AllArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Controller;

@AllArgsConstructor
@Controller
public class StompController {
    //새로운 메시지가 발행되면 이 클래스에서 확인 할 수 있다
    //
    private final TalkService talkService;
    private final SimpMessageSendingOperations simpleMessageSendingOperations;

    //방법1 - MessageMapping(수신)과 SendTo(topic에 메시지 전달) 한꺼번에 처리
    /*
    @MessageMapping("/{roomId}") //클라이언트에서 특정 publish/roomId형태로 메시지를 발행시 MessageMapping 수신
    @SendTo("/topic/{roomId}") //해당 roomId에 메시지를 발행하여 구독중인 클라이언트에게 메시지 전송
    //DestinationVariable : @MessageMapping어노테이션으로 정의된 Websocket Controller내에서만 사용
    public String sendMessage(@DestinationVariable Long roomId, String message) {
        System.out.println("Sending message: " + message);
        //message를 반환하면 SendTo 자리에 message가 발행된다.
        return message;
    }
    */
    //방법2 - MessageMapping어노테이션만 활용. SendTo는 사용하지 않고 처리하는 방법으로 변경함.
    //방법1은 메시지만 보여주는 코드로 테스트했고 방법2에서는 누가 보내는 메시지인지를 추가함.
    //방법2가 좀 더 유연하게 처리할 수 있어서 변경하게 되었음.
    //TalkMessageReqDto에는 보낸사람 이메일과 보낸 메시지 담는 객체 추가
    @MessageMapping("/{roomId}")
    public void sendMessage(@DestinationVariable Long roomId, TalkMessageVO talkMessageVO) {
        System.out.println("Sending message: " + talkMessageVO.getMessage());
        //@SendTo("/topic/{roomId}")사용 대신에 아래 코드 사용함. 변경사항시 유연하게 대처가능하게 변경함
        //채팅창에 입력한 메시지를 저장하는 코드 추가
        talkService.saveMessage(roomId, talkMessageVO);
        simpleMessageSendingOperations.convertAndSend("/topic/"+roomId, talkMessageVO);
    }
}
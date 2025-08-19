package com.example.demo.talk;

import com.example.demo.vo.TalkMessageVO;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Controller;

@Log4j2
@AllArgsConstructor
@Controller
public class StompController {
    // private final SimpMessageSendingOperations messagingTemplate;
    // 방법 1 - MessageMapping(수신)과 SendTo(topic에 전달) 한꺼번에 처리
    // 위 방법은 파라미터로 추가적인 클래스 전달이 어렵다
    // 그래서 SImpMessageSendingOperation클래스 사용하려고 한다
    @MessageMapping("/{roomId}")
    @SendTo("/topic/{roomId}") // 해당 방 ID에 메세지를 발행해서 구속중인 클라이언트에게 전송해준다
    // public void sendMessage(@DestinationVariable Long roomId, TalkMessageVO tmVO){
    public String sendMessage(@DestinationVariable Long roomId, String message){
        // log.info("Sending message: " + roomId + " to " + tmVO.getMessage());
        // message를 반환하면 SendTo자리에 message 발생된다
        return message;
    } // end of sendMessage
}

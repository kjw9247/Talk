package com.example.demo.talk;

import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Log4j2
//connect로 웹소켓 연결요청이 들어왔을 때 이를 처리할 클래스
@Component
public class SimpleWebSocketHandler extends TextWebSocketHandler {
    //2.연결된 세션 관리 : 스레드 safe한 set사용한다.
    //세션 안에는 브라우저 정보, 사용자 맥정보,
    private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();
    //1.연결이 되면 어떻게 할건지 구현 - 메모리에 Set자료구조에 사용자 연결정보 저장
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.add(session);
        System.out.println("Connected : " + session.getId());
    }
    //3. 메시지가 들어왔을 때 어떻게 할 것인가를 처리함
    //사용자에게 메시지를 보내준다.
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        //payload안에 메시지가 담겨 있는 것이다.
        String payload = message.getPayload();
        System.out.println("received message : " + payload);
        for (WebSocketSession session2 : sessions) {
            //검증 조건은 열려 있는 곳에 메시지를 보낸다
            if (session2.isOpen()) {
                session2.sendMessage(new TextMessage(payload));
            }
        }

    }// end of handleTextMessage
    //4.연결이 끊어지면 제외시켜주기, 세션 삭제
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.remove(session);
        System.out.println("Disconnected : " + session.getId());
    }

}
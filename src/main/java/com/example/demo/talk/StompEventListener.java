package com.example.demo.talk;

import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/*
이 클래스를 통해서 콘솔에 출력되는 정보를 확인하기
stomp활용시 테스트나 디버깅 시 출력해 볼 때 사용할 클래스 임.
커넥션 객체가 적절하게 제거되고 있는지 확인하는 것이 중요함.
스프링과 stomp는 기본적으로 세션관리를 내부적으로 처리함
연결 해제 이벤트를 기록하고 연결된 세션 수를 실시간으로 확인할 목적으로
작성해 본다.
 */
@Component
public class StompEventListener {
    private final Set<String> sessions = ConcurrentHashMap.newKeySet();
    @EventListener
    public void connectHandler(SessionConnectedEvent event) {
        StompHeaderAccessor  accessor = StompHeaderAccessor.wrap(event.getMessage());
        sessions.add(accessor.getSessionId());
        System.out.println("connect session ID"+ accessor.getSessionId());
        System.out.println("total sessions : " + sessions.size());
    }
    @EventListener
    public void disConnectHandler(SessionDisconnectEvent event) {
        StompHeaderAccessor  accessor = StompHeaderAccessor.wrap(event.getMessage());
        sessions.remove(accessor.getSessionId());
        System.out.println("disconnect session ID"+ accessor.getSessionId());
        System.out.println("total sessions : " + sessions.size());
    }
}
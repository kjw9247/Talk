package com.example.demo.talk;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class StompWebSocketConfig implements WebSocketMessageBrokerConfigurer {
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // 발행자가 "/topic"의 경로로 메시지를 수신해야 함을 설정함
        config.enableSimpleBroker("/topic");
        //-> /publish/1의 형태로 메시지를 발행해야 함을 설정하는 코드다
        //-> /publish로 시작하는 url패턴으로 메세지가 발행되면 @Controller 객체의
        // @MessageMapping 메서드로 라우팅이 된다
        config.setApplicationDestinationPrefixes("/app");
    }
    // ws:// 가아닌 http:// 앤드포인트를 사용할 수 있게 해주는 socketJS라이브러리를
    // 통한 요청을 허용해 주기 위한 설정이다
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/connect")
                .setAllowedOrigins("http://localhost:3000")
                .withSockJS(); // 커넥션을 맺는 경로 설정.
    }
    // 아래 추가는 채팅시 로그인이 아닌 상태에서도 채팅이 진행되는것을 제한시킬
    // 목적으로 추가
    // 일단 채팅 사용은 authentication을 가질 수 없어서 filter를 그냥 통과하도록 처리한다
    // 커넥트를 맺고 메세지를 발행하고 구독을 하게 한다
    // Todo
    // 필터를 지나고 나면 낚아채서 토큰이 발행되어 있는지 여부를 검증하는 로직을 추가 해야한다
    // 웹소켓 요청(connect, subscribe, disconnect) 등의 요청시에는 http header등
    // http의 메세지를 넣을수가 있고, 이를 interceptor를 통해 가로채 검증을 할 수 있다
    /*
    @Override
    public void configureClientInboundChannel(ChannelRegistration registration){
        registration.interceptors();
    }
    */

}

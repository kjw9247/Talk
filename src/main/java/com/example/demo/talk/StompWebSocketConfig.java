package com.example.demo.talk;

import com.example.demo.talk.StompHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker // 구독 발행 모델 적용이 가능하다 pub/sub
public class StompWebSocketConfig implements WebSocketMessageBrokerConfigurer {
    private final StompHandler stompHandler;
    public StompWebSocketConfig(StompHandler stompHandler) {
        this.stompHandler = stompHandler;
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/connect")
                //.setAllowedOrigins("http://localhost:8000")
                .setAllowedOriginPatterns("*") // CORS 허용
                //ws://가 아닌 http:// 엔드포인트를 사용할 수 있게 해주는 sockJs라이브러리를 통한
                //요청을 허용하는 설정임.
                .withSockJS();
    }
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        //->  /publish/1 형태로 메시지 발행해야 함을 설정.
        //-> /publish로 시작하는 url패턴으로 메시지가 발행되면 @Controller객체의
        //@MessageMapping메소드로 라우팅이 된다.
        registry.setApplicationDestinationPrefixes("/publish");
        //-> /topic/1 형태로 메시지를 수신(subscribe)해야 함을 설정.
        registry.enableSimpleBroker("/topic");
    }
    //아래 추가는 채팅시에 로그인이 아닌 상태에서도 채팅이 진행되는 것을 제한시킬
    //목적으로 추가되었다.
    //현재까지는 채팅 사용은 authentication을 가질 수 없어 filter를 그냥 통과하도록 처리함.
    //커넥트를 맺고 메시지를 발행하고 구독을 하게 하였다.
    //필터를 지나치고 나면 낚아채서 토큰이 발행되어 있는지 여부를 검증하는 로직을 만든다.
    //웹소켓요청(connect, subscribe, disconnect)등의 요청시에는 http header등 http의
    //메시지를 넣어올 수 있고,  이를 interceptor를 통해 가로채 검증할 수 있음.
    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(stompHandler);
    }
}

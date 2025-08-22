package com.example.demo.talk;

//인증 작업을 진행하는 클래스이다.

import com.example.demo.service.TalkService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.stereotype.Component;
// 토큰에 대한 검증을 담당한다
// 토큰을 검증하는 과정은 인가 과정에 중요한 한 부분이다
// 요청 URL /talk/** 모두 권한이 있어야 서비스 이용이 가능하다
// SecurityConfig.java에서 /talk/** permitAll()로 처리하였다
// talk과 관련된 모든 요청에 대해서 토큰 검증은 공통 과정이므로
// 인터셉터를 통해서 일괄 적용하도록 클래스를 추가하였다
@Component
//@AllArgsConstructor
public class StompHandler implements ChannelInterceptor {
    @Value("${jwt.secretKey}")
    private String secretKey;
    private final TalkService chatService;
    public StompHandler(TalkService chatService) {
        this.chatService = chatService;
    }
    //connect하기 전에, subscribe하기 전에, disconnect하기 전에 무조건 이 메소드를
    //경유함.
    //사용자의 요청은 파라미터인 message안에 담겨 있다.
    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        //accessor에서 토큰을 꺼낼 수 있다.
        final StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);
        //connect를 먼저 하고 다음에 subscribe 하고 그리고 disconnect가 들어온다.
        //connect요청시에만 토큰을 검증하겠다.
        if(StompCommand.CONNECT.equals(accessor.getCommand())){
            System.out.println("connect요청시 토큰 요청 검증");
            String bearerToken = accessor.getFirstNativeHeader("Authorization");
            String token = bearerToken.substring(7);
            //토큰 검증 및 claims 추출
            Jwts.parserBuilder().setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            System.out.println("토큰 검증 완료");
            System.out.println(message);
            System.out.println(message.getHeaders());
        }
        //subscribe('/topic/${roomId}')일 때
        //이 사용자가 이 채팅방에 참여자 인지 아닌지를 검증하겠다
        if(StompCommand.SUBSCRIBE.equals(accessor.getCommand())){
            System.out.println("subscribe 토큰 검증");
            String bearerToken = accessor.getFirstNativeHeader("Authorization");
            String token = bearerToken.substring(7);
            //토큰 검증 및 claims 추출
            Claims claims = Jwts.parserBuilder().setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            String email = claims.getSubject();//이메일 정보를 꺼낸다
            //참여하고자 하는 ROOM도 꺼낼 수 있다.
            String roomId = accessor.getDestination().split("/")[2];
            if(!chatService.isRoomParticipant(email, Long.parseLong(roomId))){
                throw new AuthenticationServiceException("해당 room에 권한이 없습니다.");
            }
        }
        return message;
    }
}


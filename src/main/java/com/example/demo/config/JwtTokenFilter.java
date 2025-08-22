package com.example.demo.config;

import io.jsonwebtoken.*;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component //싱글톤으로 만들때 사용
public class JwtTokenFilter extends GenericFilter {
    @Value("${jwt.secretKey}")
    private String secretKey;
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String token = httpRequest.getHeader("Authorization");
        try {
            //토큰이 안들어 있으면 그냥 지나간다.
            if (token != null) {
                if (!token.substring(0, 7).equals("Bearer ")) {//띄어쓰기와 맨앞에 ! 주의할것.
                    throw new AuthenticationServiceException("Bearer 형식이 아닙니다.");
                }
                String jwtToken = token.substring(7);
                //토큰 검증 및 claims 추출
                Claims claims = Jwts.parserBuilder().setSigningKey(secretKey)
                        .build()
                        .parseClaimsJws(jwtToken)
                        .getBody();
                //Authentication 객체 생성
                List<GrantedAuthority> authorities = new ArrayList<>();
                authorities.add(new SimpleGrantedAuthority("ROLE_"+claims.get("role")));
                //User의 세번째 생성자 파라미터에는 권한이 들어감.
                UserDetails userDetails = new User(claims.getSubject(), "", authorities);
                Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, "", userDetails.getAuthorities());
                //Authentication객체는 SecurityContextHolder안에 SecurityContext안에 들어있음.
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
            //아래코드가 있어야 filter 체인 으로 이동한다.
            filterChain.doFilter(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            //에러이면 이 자리에서 사용자에게 응답을 준다.
            httpResponse.setStatus(HttpStatus.UNAUTHORIZED.value());
            httpResponse.setContentType("application/json");
            httpResponse.getWriter().write("invalid token");
        }
    }//end of doFilter
}
/*
위 코드는 JWT를 헤더에서 읽어 검증하고 유효하면 SecurityContext에 인증 정보를 심어주는
스프링 시큐리티 커스텀 필터 입니다.

무엇을 하는 필터 인가?(동작 순서)
1. Authorization 헤더 추출
2. 값이 있고 "Bearer "로 시작하면 토큰 부분만 분리
3. io.jsonwebtoken.Jwts로 서명 검증 및 Claims 파싱
4. Claims 에서 subject(사용자 식별자), role을 꺼내 권한 컬렉션 생성
5. UsernamePasswordAuthenticationToken 만들어 SecurityContextHolder 에 저장
6. 체인 진행(fiterChain.doFilter)
7. 검증 실패시 401 UNAuthorized로 "invalid token" 응답

코드에서 좋은 점
- 필터 단계에서 인증 주입 : 이후 컨트롤러에서 @AuthenticationPrincipal 등으로
사용자 정보를 활용 가능함
- 예외시 즉시 401 응답


 */
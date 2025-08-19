package com.example.demo.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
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

//로그인을 한 후 서버에 접속할 때 마다 토큰을 달고 들어오는데 그 토큰을 검증하는 클래스이다.
@Component
public class JwtTokenFilter extends GenericFilter {
    @Value("${jwt.secret}") //yml에 있는 secret값 주입받기
    private String secretKey;
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String token = httpRequest.getHeader("Authorization");
        try{

            //token이 null이라는 건 토큰을 넣지 않았다는 것임.
            if (token != null) {
                if(!token.substring(0, 7).equals("Bearer ")) {//Bearer 를 붙이는게 컨벤션이다.
                    throw new AuthenticationServiceException("Bearer 형식이 아닙니다.");
                }
                //검증을 할 때는 Bearer를 떼어내고 검증해야 한다.
                String jwtToken = token.substring(7);
                Claims claims = Jwts.parserBuilder()
                        .setSigningKey(secretKey)
                        .build()
                        .parseClaimsJws(jwtToken)
                        .getBody();//검증을 하고 Claims를 꺼내는 메서드임
                List<GrantedAuthority> authorities = new ArrayList<>();//권한이 여러가지 일 수 있으므로 List에 담아줌.
                authorities.add(new SimpleGrantedAuthority("ROLE_" + claims.get("role")));
                UserDetails userDetails = new User(claims.getSubject(), "", authorities);
                Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, jwtToken, userDetails.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
            //아래 코드는 필터를 갔다가 다시 FilterChain으로 돌아오게 하는 코드임.
            //토큰에 대한 확인이 되었으니 다시 Security프로세스로 다시 돌아가는 것이다.
            filterChain.doFilter(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            httpResponse.setStatus(HttpStatus.UNAUTHORIZED.value());//401응답줌
            httpResponse.setContentType("application/json");
            httpResponse.getWriter().write("invalid token");
        }


    }
}

package com.tylin.security.filters;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tylin.jwt.util.JwtTokenProvider;
import com.tylin.security.domain.param.UserLoginParam;
import com.tylin.security.handler.JsonAuthenticationFailureHandler;
import com.tylin.security.handler.JsonAuthenticationSuccessHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Slf4j
public class JsonLoginAuthenticationFilter extends UsernamePasswordAuthenticationFilter {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public JsonLoginAuthenticationFilter(AuthenticationManager authenticationManager, JwtTokenProvider jwtTokenProvider) {
        super.setAuthenticationManager(authenticationManager);

        this.setAuthenticationSuccessHandler(new JsonAuthenticationSuccessHandler(jwtTokenProvider));
        this.setAuthenticationFailureHandler(new JsonAuthenticationFailureHandler());

        // 设置登录 URL
        this.setFilterProcessesUrl("/api/auth/login");
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request,
                                                HttpServletResponse response) throws AuthenticationException {
        try {
            UserLoginParam loginParam = objectMapper.readValue(request.getInputStream(), UserLoginParam.class);
            UsernamePasswordAuthenticationToken authRequest =
                    new UsernamePasswordAuthenticationToken(loginParam.getUsername(), loginParam.getPassword());

            setDetails(request, authRequest);

            return this.getAuthenticationManager().authenticate(authRequest);

        } catch (IOException e) {
            throw new RuntimeException("解析登录请求失败", e);
        }
    }


}

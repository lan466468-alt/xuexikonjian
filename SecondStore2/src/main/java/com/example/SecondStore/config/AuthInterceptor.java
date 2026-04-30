package com.example.SecondStore.config;

import com.baomidou.mybatisplus.extension.api.R;
import com.example.SecondStore.util.TokenUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final TokenUtil tokenUtil;

    public AuthInterceptor(TokenUtil tokenUtil) {
        this.tokenUtil = tokenUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        AuthRequired authRequired = handlerMethod.getMethodAnnotation(AuthRequired.class);
        if (authRequired == null) {
            authRequired = handlerMethod.getBeanType().getAnnotation(AuthRequired.class);
        }
        if (authRequired == null) {
            return true;
        }

        String token = resolveToken(request);
        if (token == null || token.trim().isEmpty()) {
            writeUnauthorized(response, "登录已过期，请重新登录");
            return false;
        }

        TokenUtil.TokenPayload payload = tokenUtil.verify(token);
        if (payload == null) {
            writeUnauthorized(response, "登录凭证无效，请重新登录");
            return false;
        }

        String[] roles = authRequired.roles();
        if (roles.length > 0 && Arrays.stream(roles).noneMatch(role -> role.equals(payload.getRole()))) {
            writeUnauthorized(response, "当前账号无权执行该操作");
            return false;
        }

        request.setAttribute("authRole", payload.getRole());
        request.setAttribute("authUserId", payload.getUserId());
        return true;
    }

    private String resolveToken(HttpServletRequest request) {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization != null && authorization.startsWith("Bearer ")) {
            return authorization.substring(7);
        }
        return request.getHeader("X-Token");
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(R.failed(message)));
    }
}

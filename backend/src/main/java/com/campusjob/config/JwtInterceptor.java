package com.campusjob.config;

import com.campusjob.common.Const;
import com.campusjob.common.Result;
import com.campusjob.common.UserContext;
import com.campusjob.entity.SysUser;
import com.campusjob.mapper.SysUserMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

/**
 * JWT 拦截器：校验令牌、核对账号状态与密码指纹、写入当前登录人、校验管理员权限
 * 白名单：/api/auth/**、GET /api/job/page、GET /api/job/{id}、GET /api/notice/page
 */
@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final SysUserMapper userMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if (isWhiteList(request)) {
            return true;
        }
        // 跨域预检请求不带令牌，直接放行，由 CORS 配置决定是否允许
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            return reject(response, 401, "登录已过期，请重新登录");
        }
        Claims claims = jwtUtil.parse(header.substring(7));
        if (claims == null) {
            return reject(response, 401, "登录已过期，请重新登录");
        }

        Long userId = Long.valueOf(claims.getSubject());
        Integer role = claims.get("role", Integer.class);

        // 禁用账号立即失效：管理员禁用后，已签发的令牌不再可用
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            return reject(response, 401, "登录已过期，请重新登录");
        }
        if (user.getStatus() == null || user.getStatus() == Const.USER_DISABLED) {
            return reject(response, 401, "账号已被禁用，请联系管理员");
        }
        // 改密码后旧令牌失效：令牌内 pv 与当前密码密文指纹不一致
        String pv = claims.get("pv", String.class);
        if (pv == null || !pv.equals(JwtUtil.fingerprint(user.getPassword()))) {
            return reject(response, 401, "登录状态已失效，请重新登录");
        }

        UserContext.set(userId, role);

        String uri = request.getRequestURI();
        if (uri.startsWith("/api/admin") && role != Const.ROLE_ADMIN) {
            return reject(response, 403, "无权限访问该接口");
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private boolean isWhiteList(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String method = request.getMethod();
        if (uri.startsWith("/api/auth/")) {
            return true;
        }
        if ("GET".equalsIgnoreCase(method)) {
            if (uri.equals("/api/job/page") || uri.equals("/api/notice/page")) {
                return true;
            }
            if (uri.matches("^/api/job/\\d+$")) {
                return true;
            }
        }
        return false;
    }

    private boolean reject(HttpServletResponse response, int code, String msg) throws Exception {
        response.setStatus(code);
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(objectMapper.writeValueAsString(Result.fail(code, msg)));
        return false;
    }
}

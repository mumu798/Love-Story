package com.couple.website.filter;

import com.couple.website.service.AuthService;
import com.couple.website.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private AuthService authService;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        final String requestTokenHeader = request.getHeader("Authorization");
        
        String username = null;
        String jwtToken = null;
        
        // JWT令牌格式："Bearer token"
        if (requestTokenHeader != null && requestTokenHeader.startsWith("Bearer ")) {
            jwtToken = requestTokenHeader.substring(7);
            try {
                username = jwtUtil.getUsernameFromToken(jwtToken);
            } catch (Exception e) {
                logger.warn("无法获取JWT令牌中的用户名: " + e.getMessage());
            }
        } else {
            logger.debug("JWT令牌不以Bearer开头");
        }
        
        // 验证令牌
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            
            // 验证令牌是否有效
            if (jwtUtil.validateToken(jwtToken, username)) {
                
                // 获取用户角色
                String role = jwtUtil.getRoleFromToken(jwtToken);
                Long userId = jwtUtil.getUserIdFromToken(jwtToken);
                
                // 创建权限列表
                List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                    new SimpleGrantedAuthority("ROLE_" + role)
                );
                
                // 创建认证令牌
                UsernamePasswordAuthenticationToken authToken = 
                    new UsernamePasswordAuthenticationToken(username, null, authorities);
                
                // 设置详细信息
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                
                // 将用户ID添加到请求属性中，方便后续使用
                request.setAttribute("userId", userId);
                request.setAttribute("username", username);
                request.setAttribute("role", role);
                
                // 设置安全上下文
                SecurityContextHolder.getContext().setAuthentication(authToken);
                
                logger.debug("用户 " + username + " 认证成功");
            } else {
                logger.warn("JWT令牌验证失败，用户: " + username);
            }
        }
        
        filterChain.doFilter(request, response);
    }
    
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();
        
        // 跳过不需要认证的路径
        return path.startsWith("/api/auth/") || 
               path.startsWith("/api/health") || 
               path.startsWith("/api/status") || 
               path.startsWith("/uploads/") || 
               path.equals("/error");
    }
}
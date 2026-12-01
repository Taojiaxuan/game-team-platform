package com.gameteam.web;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 登录检查过滤器：未登录访问受保护资源时重定向到登录页。
 * 放行白名单：登录接口/登录页、实验一 /hello、健康检查 /health、静态资源。
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    private static final String[] WHITE = {"/login", "/login.jsp", "/hello", "/health", "/css/", "/js/"};

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String path = req.getRequestURI().substring(req.getContextPath().length());
        for (String w : WHITE) {
            if (path.startsWith(w)) { // 白名单放行
                chain.doFilter(request, response);
                return;
            }
        }
        if (req.getSession().getAttribute("loginUser") == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp"); // 未登录拦截
            return;
        }
        chain.doFilter(request, response);
    }
}

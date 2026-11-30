package com.gameteam.web;

import com.gameteam.common.BusinessException;
import com.gameteam.common.Result;
import com.gameteam.util.JsonUtil;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;

/**
 * Servlet 基类：统一 JSON 输出、请求体解析、参数解析与异常处理。
 */
public abstract class BaseServlet extends HttpServlet {

    protected void writeJson(HttpServletResponse resp, Result<?> result) throws IOException {
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(JsonUtil.GSON.toJson(result));
    }

    protected <T> T readJson(HttpServletRequest req, Class<T> clazz) throws IOException {
        req.setCharacterEncoding("UTF-8");
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        String body = sb.toString().trim();
        if (body.isEmpty()) {
            return null;
        }
        return JsonUtil.GSON.fromJson(body, clazz);
    }

    protected Long queryLong(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    protected Integer queryInt(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    protected Long parseId(String pathInfo) {
        if (pathInfo == null || pathInfo.equals("/")) {
            return null;
        }
        String s = pathInfo.startsWith("/") ? pathInfo.substring(1) : pathInfo;
        int slash = s.indexOf('/');
        if (slash >= 0) {
            s = s.substring(0, slash);
        }
        try {
            return Long.parseLong(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    protected void handleError(HttpServletResponse resp, Exception e) throws IOException {
        if (e instanceof BusinessException) {
            BusinessException be = (BusinessException) e;
            writeJson(resp, Result.error(be.getCode(), be.getMessage()));
        } else {
            log("请求处理异常", e);
            writeJson(resp, Result.error(500, "系统异常：" + e.getMessage()));
        }
    }
}

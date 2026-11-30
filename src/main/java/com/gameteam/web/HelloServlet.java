package com.gameteam.web;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Logger;

/**
 * 实验一示例 Servlet：映射 /hello，返回服务器时间与自定义信息，并打印生命周期日志。
 * 访问示例：/game-team-platform/hello?name=Tom（上下文以实际部署为准）。
 */
@WebServlet(name = "hello", urlPatterns = "/hello", loadOnStartup = 1)
public class HelloServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(HelloServlet.class.getName());

    @Override
    public void init() throws ServletException {
        LOG.info("[HelloServlet] init()：Servlet 实例已创建并初始化");
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        LOG.info("[HelloServlet] service()：收到 " + req.getMethod() + " " + req.getRequestURI());
        super.service(req, resp); // HttpServlet 按 method 分发到 doGet/doPost
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");              // 请求参数按 UTF-8 解析
        resp.setContentType("text/html;charset=UTF-8"); // 响应声明 HTML + UTF-8

        String name = req.getParameter("name");
        if (name == null || name.trim().isEmpty()) {
            name = "访客";
        }

        String now = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        PrintWriter out = resp.getWriter();
        out.println("<!DOCTYPE html><html><head><meta charset=\"UTF-8\"><title>hello</title></head><body>");
        out.println("<h2>你好，" + name + "！</h2>");
        out.println("<p>当前服务器时间：" + now + "</p>");
        out.println("<p>运行环境：Java EE 8（javax.servlet）+ Tomcat 9</p>");
        out.println("</body></html>");
    }

    @Override
    public void destroy() {
        LOG.info("[HelloServlet] destroy()：实例即将销毁");
    }
}

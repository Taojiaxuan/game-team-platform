<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>登录 - 游戏战队与赛事报名平台</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: -apple-system, "Segoe UI", "Microsoft YaHei", sans-serif;
               min-height: 100vh; display: flex; align-items: center; justify-content: center;
               background: linear-gradient(135deg, #4f6ef7, #7a5cf0); }
        .card { background: #fff; width: 360px; max-width: 92vw; padding: 32px 28px;
                border-radius: 14px; box-shadow: 0 20px 50px rgba(0,0,0,.25); }
        .card h2 { font-size: 18px; color: #2b2f3a; text-align: center; margin-bottom: 6px; }
        .card .sub { text-align: center; color: #8a91a3; font-size: 12px; margin-bottom: 22px; }
        .form-row { margin-bottom: 14px; }
        .form-row label { display: block; font-size: 12px; color: #8a91a3; margin-bottom: 6px; }
        .form-row input { width: 100%; padding: 10px 12px; border: 1px solid #e5e8f0;
                          border-radius: 8px; font-size: 14px; outline: none; }
        .form-row input:focus { border-color: #4f6ef7; }
        .btn { width: 100%; padding: 10px; border: none; border-radius: 8px; cursor: pointer;
               background: #4f6ef7; color: #fff; font-size: 15px; margin-top: 6px; }
        .btn:hover { background: #3d56d4; }
        .err { background: #fdecec; color: #e5484d; font-size: 12px; padding: 8px 10px;
               border-radius: 6px; margin-bottom: 14px; text-align: center; }
        .hint { text-align: center; color: #b0b5c3; font-size: 12px; margin-top: 16px; }
    </style>
</head>
<body>
<div class="card">
    <h2>🎮 游戏战队与赛事报名平台</h2>
    <div class="sub">请登录后使用</div>

    <c:if test="${not empty err}">
        <div class="err"><c:out value="${err}" /></div>
    </c:if>

    <form method="post" action="${ctx}/login">
        <div class="form-row">
            <label>用户名</label>
            <input name="username" placeholder="请输入用户名" autocomplete="username" required>
        </div>
        <div class="form-row">
            <label>密码</label>
            <input type="password" name="password" placeholder="请输入密码" autocomplete="current-password" required>
        </div>
        <button class="btn" type="submit">登录</button>
    </form>

    <div class="hint">演示账号：admin / 123456</div>
</div>
</body>
</html>

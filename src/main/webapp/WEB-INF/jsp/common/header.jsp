<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%--
  公共页头：文档头、公共样式、顶部导航、公共 JS 工具函数、<main> 开始标签。
  使用方式：页面先把 pageTitle / activeTab 放入 request 域，再 <jsp:include page="common/header.jsp" />。
--%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${pageTitle} - 游戏战队与赛事报名平台</title>
    <style>
        :root {
            --primary: #4f6ef7; --primary-dark: #3d56d4; --bg: #f5f7fb; --card: #ffffff;
            --border: #e5e8f0; --text: #2b2f3a; --muted: #8a91a3;
            --danger: #e5484d; --success: #18a058; --warning: #f0a020;
        }
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: -apple-system, "Segoe UI", "Microsoft YaHei", sans-serif; background: var(--bg); color: var(--text); font-size: 14px; }
        header { background: linear-gradient(135deg, #4f6ef7, #7a5cf0); color: #fff; padding: 20px 32px; display: flex; align-items: center; justify-content: space-between; box-shadow: 0 2px 10px rgba(0,0,0,.08); }
        header h1 { font-size: 20px; font-weight: 600; }
        header .sub { font-size: 12px; opacity: .85; margin-top: 4px; }
        nav { display: flex; gap: 6px; padding: 0 32px; background: var(--card); border-bottom: 1px solid var(--border); }
        nav a { text-decoration: none; padding: 14px 20px; font-size: 15px; color: var(--muted); border-bottom: 2px solid transparent; transition: all .15s; }
        nav a:hover { color: var(--text); }
        nav a.active { color: var(--primary); border-bottom-color: var(--primary); font-weight: 600; }
        main { max-width: 1200px; margin: 24px auto; padding: 0 24px; }
        .toolbar { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; flex-wrap: wrap; }
        .toolbar h2 { font-size: 17px; margin-right: auto; }
        .btn { border: none; padding: 8px 16px; border-radius: 6px; cursor: pointer; font-size: 13px; background: var(--primary); color: #fff; transition: all .15s; }
        .btn:hover { background: var(--primary-dark); }
        .btn.ghost { background: #fff; color: var(--text); border: 1px solid var(--border); }
        .btn.ghost:hover { border-color: var(--primary); color: var(--primary); }
        .btn.sm { padding: 4px 10px; font-size: 12px; }
        .btn.danger { background: var(--danger); }
        .btn.success { background: var(--success); }
        .btn.warning { background: var(--warning); }
        .btn:disabled { opacity: .5; cursor: not-allowed; }
        select, input, textarea { padding: 8px 10px; border: 1px solid var(--border); border-radius: 6px; font-size: 13px; font-family: inherit; outline: none; background: #fff; }
        select:focus, input:focus, textarea:focus { border-color: var(--primary); }
        .card { background: var(--card); border: 1px solid var(--border); border-radius: 10px; overflow: hidden; }
        table { width: 100%; border-collapse: collapse; }
        th, td { padding: 12px 14px; text-align: left; border-bottom: 1px solid var(--border); }
        th { background: #fafbfe; color: var(--muted); font-weight: 600; font-size: 12px; white-space: nowrap; }
        tr:last-child td { border-bottom: none; }
        tr:hover td { background: #fafbff; }
        td .ops { display: flex; gap: 6px; }
        .badge { display: inline-block; padding: 2px 8px; border-radius: 10px; font-size: 12px; }
        .badge.green { background: #e6f7ee; color: var(--success); }
        .badge.red { background: #fdecec; color: var(--danger); }
        .badge.yellow { background: #fdf3e0; color: var(--warning); }
        .badge.blue { background: #e8f0fe; color: var(--primary); }
        .badge.gray { background: #eef0f4; color: var(--muted); }
        .empty { text-align: center; color: var(--muted); padding: 40px; }
        .mask { position: fixed; inset: 0; background: rgba(0,0,0,.4); display: none; align-items: center; justify-content: center; z-index: 100; }
        .mask.show { display: flex; }
        .modal { background: #fff; border-radius: 12px; width: 480px; max-width: 92vw; max-height: 90vh; overflow: auto; padding: 24px; box-shadow: 0 10px 40px rgba(0,0,0,.2); }
        .modal h3 { margin-bottom: 18px; font-size: 16px; }
        .form-row { margin-bottom: 14px; }
        .form-row label { display: block; margin-bottom: 6px; color: var(--muted); font-size: 12px; }
        .form-row input, .form-row select, .form-row textarea { width: 100%; }
        .form-row textarea { resize: vertical; min-height: 60px; }
        .modal .footer { display: flex; justify-content: flex-end; gap: 10px; margin-top: 20px; }
        .toast { position: fixed; top: 24px; left: 50%; transform: translateX(-50%); background: #333; color: #fff; padding: 10px 20px; border-radius: 8px; font-size: 13px; z-index: 200; display: none; opacity: 0; transition: opacity .2s; }
        .toast.show { display: block; opacity: 1; }
        .toast.error { background: var(--danger); }
        .toast.success { background: var(--success); }
        /* 首页 */
        .hero { text-align: center; padding: 32px 0 8px; }
        .hero h2 { font-size: 22px; margin-bottom: 8px; }
        .hero p { color: var(--muted); }
        .modules { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 18px; margin: 28px 0; }
        .module-card { display: block; text-decoration: none; color: var(--text); background: var(--card); border: 1px solid var(--border); border-radius: 12px; padding: 26px 22px; transition: all .18s; }
        .module-card:hover { transform: translateY(-3px); border-color: var(--primary); box-shadow: 0 10px 26px rgba(79,110,247,.15); }
        .module-card .icon { font-size: 30px; margin-bottom: 12px; }
        .module-card .m-title { font-size: 16px; font-weight: 600; margin-bottom: 6px; }
        .module-card .m-desc { font-size: 12px; color: var(--muted); line-height: 1.6; }
    </style>
</head>
<body>
<header>
    <div>
        <h1>🎮 游戏战队与赛事报名平台</h1>
        <div class="sub">战队 · 队员 · 赛事 · 报名 一站式管理</div>
    </div>
    <div class="sub">
        <c:if test="${not empty sessionScope.loginUser}">
            当前用户：<strong><c:out value="${sessionScope.loginUser}" /></strong> ·
            <a href="${ctx}/logout" style="color:#fff;text-decoration:underline;">注销</a>
        </c:if>
    </div>
</header>

<nav>
    <a href="${ctx}/" class="${activeTab == 'index' ? 'active' : ''}">首页</a>
    <a href="${ctx}/team" class="${activeTab == 'team' ? 'active' : ''}">战队管理</a>
    <a href="${ctx}/member" class="${activeTab == 'member' ? 'active' : ''}">队员管理</a>
    <a href="${ctx}/tournament" class="${activeTab == 'tournament' ? 'active' : ''}">赛事管理</a>
    <a href="${ctx}/registration" class="${activeTab == 'registration' ? 'active' : ''}">报名管理</a>
</nav>

<main>
<script>
    var CTX = '${ctx}';

    function $(id) { return document.getElementById(id); }

    function esc(s) {
        if (s == null) return '';
        return String(s).replace(/[&<>"']/g, function (c) {
            return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c];
        });
    }

    function showToast(msg, type) {
        type = type || 'success';
        var t = $('toast');
        t.textContent = msg;
        t.className = 'toast show ' + type;
        clearTimeout(t._timer);
        t._timer = setTimeout(function () { t.className = 'toast ' + type; }, 2200);
    }

    async function api(path, options) {
        options = options || {};
        var config = Object.assign({ headers: {} }, options);
        if (config.body && typeof config.body === 'object') {
            config.headers['Content-Type'] = 'application/json';
            config.body = JSON.stringify(config.body);
        }
        var res = await fetch(CTX + path, config);
        var data = await res.json();
        if (data.code !== 200) throw new Error(data.message || '请求失败');
        return data.data;
    }

    function openModal(tplId) {
        var tpl = $(tplId);
        var modal = $('modal');
        modal.innerHTML = '';
        if (tpl && tpl.content) modal.appendChild(tpl.content.cloneNode(true));
        $('mask').classList.add('show');
    }

    function closeModal() { $('mask').classList.remove('show'); }
</script>

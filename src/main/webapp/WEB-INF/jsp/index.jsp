<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="首页" scope="request" />
<c:set var="activeTab" value="index" scope="request" />
<jsp:include page="common/header.jsp" />

<div class="hero">
    <h2>欢迎使用游戏战队与赛事报名平台</h2>
    <p>选择下方模块开始管理（列表由 JSTL 服务端渲染，操作调用 REST 接口）</p>
</div>

<div class="modules">
    <a class="module-card" href="${ctx}/team">
        <div class="icon">🛡️</div>
        <div class="m-title">战队管理</div>
        <div class="m-desc">维护战队信息，查看战队人数，支持增删改查</div>
    </a>
    <a class="module-card" href="${ctx}/member">
        <div class="icon">👤</div>
        <div class="m-title">队员管理</div>
        <div class="m-desc">维护队员信息，可按战队筛选，设置队内角色</div>
    </a>
    <a class="module-card" href="${ctx}/tournament">
        <div class="icon">🏆</div>
        <div class="m-title">赛事管理</div>
        <div class="m-desc">维护赛事时间、人数要求与报名上限，可按状态筛选</div>
    </a>
    <a class="module-card" href="${ctx}/registration">
        <div class="icon">📝</div>
        <div class="m-title">报名管理</div>
        <div class="m-desc">战队报名赛事，审核通过或拒绝报名记录</div>
    </a>
</div>

<jsp:include page="common/footer.jsp" />

<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="报名管理" scope="request" />
<c:set var="activeTab" value="registration" scope="request" />
<jsp:include page="common/header.jsp" />

<div class="toolbar">
    <h2>报名记录</h2>
    <button class="btn" onclick="openRegisterModal()">＋ 战队报名</button>
</div>

<div class="card">
    <table>
        <thead>
        <tr><th>ID</th><th>赛事</th><th>战队</th><th>游戏项目</th><th>报名时间</th><th>状态</th><th>操作</th></tr>
        </thead>
        <tbody>
        <c:forEach var="r" items="${registrations}">
            <tr>
                <td>${r.id}</td>
                <td><strong><c:out value="${empty r.tournamentName ? '-' : r.tournamentName}" /></strong></td>
                <td><c:out value="${empty r.teamName ? '-' : r.teamName}" /></td>
                <td><c:out value="${empty r.gameName ? '-' : r.gameName}" /></td>
                <td>
                    <c:choose>
                        <c:when test="${empty r.registerTime}">-</c:when>
                        <c:otherwise>${fn:replace(fn:substring(r.registerTime, 0, 16), 'T', ' ')}</c:otherwise>
                    </c:choose>
                </td>
                <td>
                    <c:choose>
                        <c:when test="${r.status == 0}"><span class="badge yellow">待审核</span></c:when>
                        <c:when test="${r.status == 1}"><span class="badge green">已通过</span></c:when>
                        <c:when test="${r.status == 2}"><span class="badge red">已拒绝</span></c:when>
                        <c:otherwise><span class="badge gray">未知</span></c:otherwise>
                    </c:choose>
                </td>
                <td>
                    <div class="ops">
                        <c:choose>
                            <c:when test="${r.status == 0}">
                                <button class="btn sm success" onclick="review(${r.id}, 1)">通过</button>
                                <button class="btn sm danger" onclick="review(${r.id}, 2)">拒绝</button>
                            </c:when>
                            <c:otherwise>
                                <button class="btn sm ghost" onclick="delReg(${r.id})">删除</button>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty registrations}">
            <tr><td colspan="7" class="empty">暂无报名记录</td></tr>
        </c:if>
        </tbody>
    </table>
</div>

<template id="register-tpl">
    <h3>战队报名</h3>
    <div class="form-row"><label>选择赛事 *</label>
        <select id="f-tournament">
            <c:forEach var="t" items="${openTournaments}">
                <option value="${t.id}"><c:out value="${t.name}" />（需 ${t.teamSize} 人/队）</option>
            </c:forEach>
        </select>
    </div>
    <div class="form-row"><label>选择战队 *</label>
        <select id="f-team">
            <c:forEach var="t" items="${teams}">
                <option value="${t.id}"><c:out value="${t.name}" />（${t.memberCount} 人）</option>
            </c:forEach>
        </select>
    </div>
    <div class="footer">
        <button class="btn ghost" onclick="closeModal()">取消</button>
        <button class="btn" onclick="submitRegister()">提交报名</button>
    </div>
</template>

<script>
    function openRegisterModal() {
        openModal('register-tpl');
        if ($('f-tournament').options.length === 0) {
            closeModal();
            showToast('当前没有「报名中」的赛事', 'error');
            return;
        }
        if ($('f-team').options.length === 0) {
            closeModal();
            showToast('暂无可报名的战队', 'error');
        }
    }

    async function submitRegister() {
        var tournamentId = $('f-tournament').value;
        var teamId = $('f-team').value;
        try {
            await api('/api/registration/register?tournamentId=' + tournamentId + '&teamId=' + teamId,
                { method: 'POST' });
            closeModal();
            showToast('报名成功');
            location.reload();
        } catch (e) {
            showToast(e.message, 'error');
        }
    }

    async function review(id, status) {
        try {
            await api('/api/registration/review/' + id + '?status=' + status, { method: 'PUT' });
            showToast(status === 1 ? '已通过' : '已拒绝');
            location.reload();
        } catch (e) {
            showToast(e.message, 'error');
        }
    }

    async function delReg(id) {
        if (!confirm('确定删除该报名记录？')) return;
        try {
            await api('/api/registration/' + id, { method: 'DELETE' });
            showToast('删除成功');
            location.reload();
        } catch (e) {
            showToast(e.message, 'error');
        }
    }
</script>

<jsp:include page="common/footer.jsp" />

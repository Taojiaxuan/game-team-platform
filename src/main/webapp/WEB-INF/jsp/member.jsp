<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="队员管理" scope="request" />
<c:set var="activeTab" value="member" scope="request" />
<jsp:include page="common/header.jsp" />

<div class="toolbar">
    <h2>队员列表</h2>
    <form method="get" action="${ctx}/member">
        <select name="teamId" onchange="this.form.submit()">
            <option value="">全部战队</option>
            <c:forEach var="t" items="${teams}">
                <option value="${t.id}" ${teamId == t.id ? 'selected' : ''}><c:out value="${t.name}" /></option>
            </c:forEach>
        </select>
    </form>
    <button class="btn" onclick="openMemberModal()">＋ 新增队员</button>
</div>

<div class="card">
    <table>
        <thead>
        <tr><th>ID</th><th>姓名</th><th>游戏昵称</th><th>所属战队</th><th>队内角色</th><th>联系方式</th><th>操作</th></tr>
        </thead>
        <tbody>
        <c:forEach var="m" items="${members}">
            <tr>
                <td>${m.id}</td>
                <td><strong><c:out value="${m.name}" /></strong></td>
                <td><c:out value="${empty m.gameId ? '-' : m.gameId}" /></td>
                <td>
                    <c:choose>
                        <c:when test="${empty teamNames[m.teamId]}">-</c:when>
                        <c:otherwise><c:out value="${teamNames[m.teamId]}" /></c:otherwise>
                    </c:choose>
                </td>
                <td>
                    <c:choose>
                        <c:when test="${m.role == '队长'}"><span class="badge blue"><c:out value="${m.role}" /></span></c:when>
                        <c:when test="${empty m.role}"><span class="badge gray">-</span></c:when>
                        <c:otherwise><span class="badge gray"><c:out value="${m.role}" /></span></c:otherwise>
                    </c:choose>
                </td>
                <td><c:out value="${empty m.phone ? '-' : m.phone}" /></td>
                <td>
                    <div class="ops">
                        <button class="btn sm" onclick="openMemberModal(this)"
                                data-id="${m.id}"
                                data-name="<c:out value='${m.name}' />"
                                data-game-id="<c:out value='${m.gameId}' />"
                                data-team-id="${m.teamId}"
                                data-role="<c:out value='${m.role}' />"
                                data-phone="<c:out value='${m.phone}' />">编辑</button>
                        <button class="btn sm danger" onclick="delMember(${m.id})">删除</button>
                    </div>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty members}">
            <tr><td colspan="7" class="empty">暂无队员</td></tr>
        </c:if>
        </tbody>
    </table>
</div>

<template id="member-tpl">
    <h3 id="modal-title">新增队员</h3>
    <div class="form-row"><label>姓名 *</label><input id="f-name"></div>
    <div class="form-row"><label>游戏昵称 / ID</label><input id="f-gameId"></div>
    <div class="form-row"><label>所属战队 *</label>
        <select id="f-teamId">
            <c:forEach var="t" items="${teams}">
                <option value="${t.id}"><c:out value="${t.name}" /></option>
            </c:forEach>
        </select>
    </div>
    <div class="form-row"><label>队内角色</label>
        <select id="f-role">
            <option value="队长">队长</option>
            <option value="副队长">副队长</option>
            <option value="队员">队员</option>
        </select>
    </div>
    <div class="form-row"><label>联系方式</label><input id="f-phone"></div>
    <div class="footer">
        <button class="btn ghost" onclick="closeModal()">取消</button>
        <button class="btn" onclick="saveMember()">保存</button>
    </div>
</template>

<script>
    var memberEditingId = null;

    function openMemberModal(btn) {
        openModal('member-tpl');
        if (btn && btn.dataset.id) {
            memberEditingId = Number(btn.dataset.id);
            $('modal-title').textContent = '编辑队员';
            $('f-name').value = btn.dataset.name || '';
            $('f-gameId').value = btn.dataset.gameId || '';
            $('f-teamId').value = btn.dataset.teamId || '';
            $('f-role').value = btn.dataset.role || '队员';
            $('f-phone').value = btn.dataset.phone || '';
        } else {
            memberEditingId = null;
            $('modal-title').textContent = '新增队员';
            $('f-role').value = '队员';
        }
    }

    async function saveMember() {
        var body = {
            name: $('f-name').value.trim(),
            gameId: $('f-gameId').value.trim(),
            teamId: Number($('f-teamId').value),
            role: $('f-role').value,
            phone: $('f-phone').value.trim()
        };
        try {
            if (memberEditingId) {
                body.id = memberEditingId;
                await api('/api/member', { method: 'PUT', body: body });
            } else {
                await api('/api/member', { method: 'POST', body: body });
            }
            closeModal();
            showToast('保存成功');
            location.reload();
        } catch (e) {
            showToast(e.message, 'error');
        }
    }

    async function delMember(id) {
        if (!confirm('确定删除该队员？')) return;
        try {
            await api('/api/member/' + id, { method: 'DELETE' });
            showToast('删除成功');
            location.reload();
        } catch (e) {
            showToast(e.message, 'error');
        }
    }
</script>

<jsp:include page="common/footer.jsp" />

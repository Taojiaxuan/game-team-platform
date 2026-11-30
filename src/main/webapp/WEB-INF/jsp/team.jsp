<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="战队管理" scope="request" />
<c:set var="activeTab" value="team" scope="request" />
<jsp:include page="common/header.jsp" />

<div class="toolbar">
    <h2>战队列表</h2>
    <button class="btn" onclick="openTeamModal()">＋ 新建战队</button>
</div>

<div class="card">
    <table>
        <thead>
        <tr><th>ID</th><th>战队名称</th><th>标签</th><th>队长</th><th>联系方式</th><th>人数</th><th>操作</th></tr>
        </thead>
        <tbody>
        <c:forEach var="t" items="${teams}">
            <tr>
                <td>${t.id}</td>
                <td><strong><c:out value="${t.name}" /></strong></td>
                <td><c:out value="${empty t.tag ? '-' : t.tag}" /></td>
                <td><c:out value="${empty t.captainName ? '-' : t.captainName}" /></td>
                <td><c:out value="${empty t.contactPhone ? '-' : t.contactPhone}" /></td>
                <td>${t.memberCount} 人</td>
                <td>
                    <div class="ops">
                        <button class="btn sm" onclick="openTeamModal(this)"
                                data-id="${t.id}"
                                data-name="<c:out value='${t.name}' />"
                                data-tag="<c:out value='${t.tag}' />"
                                data-captain="<c:out value='${t.captainName}' />"
                                data-phone="<c:out value='${t.contactPhone}' />"
                                data-desc="<c:out value='${t.description}' />">编辑</button>
                        <button class="btn sm danger" onclick="delTeam(${t.id})">删除</button>
                    </div>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty teams}">
            <tr><td colspan="7" class="empty">暂无战队</td></tr>
        </c:if>
        </tbody>
    </table>
</div>

<template id="team-tpl">
    <h3 id="modal-title">新建战队</h3>
    <div class="form-row"><label>战队名称 *</label><input id="f-name"></div>
    <div class="form-row"><label>战队标签 / 口号</label><input id="f-tag"></div>
    <div class="form-row"><label>队长姓名 *</label><input id="f-captain"></div>
    <div class="form-row"><label>联系方式</label><input id="f-phone"></div>
    <div class="form-row"><label>战队介绍</label><textarea id="f-desc"></textarea></div>
    <div class="footer">
        <button class="btn ghost" onclick="closeModal()">取消</button>
        <button class="btn" onclick="saveTeam()">保存</button>
    </div>
</template>

<script>
    var teamEditingId = null;

    function openTeamModal(btn) {
        openModal('team-tpl');
        if (btn && btn.dataset.id) {
            teamEditingId = Number(btn.dataset.id);
            $('modal-title').textContent = '编辑战队';
            $('f-name').value = btn.dataset.name || '';
            $('f-tag').value = btn.dataset.tag || '';
            $('f-captain').value = btn.dataset.captain || '';
            $('f-phone').value = btn.dataset.phone || '';
            $('f-desc').value = btn.dataset.desc || '';
        } else {
            teamEditingId = null;
            $('modal-title').textContent = '新建战队';
        }
    }

    async function saveTeam() {
        var body = {
            name: $('f-name').value.trim(),
            tag: $('f-tag').value.trim(),
            captainName: $('f-captain').value.trim(),
            contactPhone: $('f-phone').value.trim(),
            description: $('f-desc').value.trim()
        };
        try {
            if (teamEditingId) {
                body.id = teamEditingId;
                await api('/api/team', { method: 'PUT', body: body });
            } else {
                await api('/api/team', { method: 'POST', body: body });
            }
            closeModal();
            showToast('保存成功');
            location.reload();
        } catch (e) {
            showToast(e.message, 'error');
        }
    }

    async function delTeam(id) {
        if (!confirm('确定删除该战队？其队员与报名记录将一并删除。')) return;
        try {
            await api('/api/team/' + id, { method: 'DELETE' });
            showToast('删除成功');
            location.reload();
        } catch (e) {
            showToast(e.message, 'error');
        }
    }
</script>

<jsp:include page="common/footer.jsp" />

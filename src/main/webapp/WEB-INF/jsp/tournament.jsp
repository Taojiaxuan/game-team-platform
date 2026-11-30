<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="赛事管理" scope="request" />
<c:set var="activeTab" value="tournament" scope="request" />
<jsp:include page="common/header.jsp" />

<div class="toolbar">
    <h2>赛事列表</h2>
    <form method="get" action="${ctx}/tournament">
        <select name="status" onchange="this.form.submit()">
            <option value="">全部状态</option>
            <option value="0" ${status == 0 ? 'selected' : ''}>未开始</option>
            <option value="1" ${status == 1 ? 'selected' : ''}>报名中</option>
            <option value="2" ${status == 2 ? 'selected' : ''}>进行中</option>
            <option value="3" ${status == 3 ? 'selected' : ''}>已结束</option>
        </select>
    </form>
    <button class="btn" onclick="openTournamentModal()">＋ 新建赛事</button>
</div>

<div class="card">
    <table>
        <thead>
        <tr><th>ID</th><th>赛事名称</th><th>游戏项目</th><th>报名截止</th><th>人数/队</th><th>上限</th><th>状态</th><th>操作</th></tr>
        </thead>
        <tbody>
        <c:forEach var="t" items="${tournaments}">
            <tr>
                <td>${t.id}</td>
                <td><strong><c:out value="${t.name}" /></strong></td>
                <td><c:out value="${t.gameName}" /></td>
                <td>
                    <c:choose>
                        <c:when test="${empty t.registrationDeadline}">-</c:when>
                        <c:otherwise>${fn:replace(fn:substring(t.registrationDeadline, 0, 16), 'T', ' ')}</c:otherwise>
                    </c:choose>
                </td>
                <td>${t.teamSize} 人/队</td>
                <td>${t.maxTeams} 队</td>
                <td>
                    <c:choose>
                        <c:when test="${t.status == 0}"><span class="badge gray">未开始</span></c:when>
                        <c:when test="${t.status == 1}"><span class="badge green">报名中</span></c:when>
                        <c:when test="${t.status == 2}"><span class="badge blue">进行中</span></c:when>
                        <c:when test="${t.status == 3}"><span class="badge red">已结束</span></c:when>
                        <c:otherwise><span class="badge gray">未知</span></c:otherwise>
                    </c:choose>
                </td>
                <td>
                    <div class="ops">
                        <button class="btn sm" onclick="openTournamentModal(this)"
                                data-id="${t.id}"
                                data-name="<c:out value='${t.name}' />"
                                data-game="<c:out value='${t.gameName}' />"
                                data-start="${t.startTime}"
                                data-end="${t.endTime}"
                                data-deadline="${t.registrationDeadline}"
                                data-size="${t.teamSize}"
                                data-max="${t.maxTeams}"
                                data-status="${t.status}"
                                data-desc="<c:out value='${t.description}' />">编辑</button>
                        <button class="btn sm danger" onclick="delTournament(${t.id})">删除</button>
                    </div>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty tournaments}">
            <tr><td colspan="8" class="empty">暂无赛事</td></tr>
        </c:if>
        </tbody>
    </table>
</div>

<template id="tournament-tpl">
    <h3 id="modal-title">新建赛事</h3>
    <div class="form-row"><label>赛事名称 *</label><input id="f-name"></div>
    <div class="form-row"><label>游戏项目 *</label><input id="f-game"></div>
    <div class="form-row"><label>比赛开始时间</label><input type="datetime-local" step="1" id="f-start"></div>
    <div class="form-row"><label>比赛结束时间</label><input type="datetime-local" step="1" id="f-end"></div>
    <div class="form-row"><label>报名截止时间</label><input type="datetime-local" step="1" id="f-deadline"></div>
    <div class="form-row"><label>每队人数要求 *</label><input type="number" id="f-size" value="5"></div>
    <div class="form-row"><label>报名战队上限 *</label><input type="number" id="f-max" value="16"></div>
    <div class="form-row"><label>状态</label>
        <select id="f-status">
            <option value="0">未开始</option>
            <option value="1">报名中</option>
            <option value="2">进行中</option>
            <option value="3">已结束</option>
        </select>
    </div>
    <div class="form-row"><label>赛事描述</label><textarea id="f-desc"></textarea></div>
    <div class="footer">
        <button class="btn ghost" onclick="closeModal()">取消</button>
        <button class="btn" onclick="saveTournament()">保存</button>
    </div>
</template>

<script>
    var tournamentEditingId = null;

    function toServerDate(v) {
        if (!v) return null;
        // datetime-local 值为 yyyy-MM-ddTHH:mm（16 位），后端 Jackson 按 yyyy-MM-dd HH:mm:ss 解析
        return v.replace('T', ' ') + (v.length === 16 ? ':00' : '');
    }

    function openTournamentModal(btn) {
        openModal('tournament-tpl');
        if (btn && btn.dataset.id) {
            tournamentEditingId = Number(btn.dataset.id);
            $('modal-title').textContent = '编辑赛事';
            $('f-name').value = btn.dataset.name || '';
            $('f-game').value = btn.dataset.game || '';
            $('f-start').value = btn.dataset.start || '';
            $('f-end').value = btn.dataset.end || '';
            $('f-deadline').value = btn.dataset.deadline || '';
            $('f-size').value = btn.dataset.size || 5;
            $('f-max').value = btn.dataset.max || 16;
            $('f-status').value = btn.dataset.status || '0';
            $('f-desc').value = btn.dataset.desc || '';
        } else {
            tournamentEditingId = null;
            $('modal-title').textContent = '新建赛事';
        }
    }

    async function saveTournament() {
        var body = {
            name: $('f-name').value.trim(),
            gameName: $('f-game').value.trim(),
            startTime: toServerDate($('f-start').value),
            endTime: toServerDate($('f-end').value),
            registrationDeadline: toServerDate($('f-deadline').value),
            teamSize: Number($('f-size').value),
            maxTeams: Number($('f-max').value),
            status: Number($('f-status').value),
            description: $('f-desc').value.trim()
        };
        try {
            if (tournamentEditingId) {
                body.id = tournamentEditingId;
                await api('/api/tournament', { method: 'PUT', body: body });
            } else {
                await api('/api/tournament', { method: 'POST', body: body });
            }
            closeModal();
            showToast('保存成功');
            location.reload();
        } catch (e) {
            showToast(e.message, 'error');
        }
    }

    async function delTournament(id) {
        if (!confirm('确定删除该赛事？其报名记录将一并删除。')) return;
        try {
            await api('/api/tournament/' + id, { method: 'DELETE' });
            showToast('删除成功');
            location.reload();
        } catch (e) {
            showToast(e.message, 'error');
        }
    }
</script>

<jsp:include page="common/footer.jsp" />

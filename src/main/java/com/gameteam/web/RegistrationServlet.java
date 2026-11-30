package com.gameteam.web;

import com.gameteam.common.Result;
import com.gameteam.service.RegistrationService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 报名 REST 接口：
 * GET  /api/registration/list
 * POST /api/registration/register?tournamentId=&teamId=
 * PUT  /api/registration/review/{id}?status=
 * DEL  /api/registration/{id}
 */
@WebServlet("/api/registration/*")
public class RegistrationServlet extends BaseServlet {

    private final RegistrationService service = new RegistrationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            writeJson(resp, Result.success(service.list()));
        } catch (Exception e) {
            handleError(resp, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String p = req.getPathInfo();
            if (p == null || !p.equals("/register")) {
                writeJson(resp, Result.error(400, "非法路径"));
                return;
            }
            Long tournamentId = queryLong(req.getParameter("tournamentId"));
            Long teamId = queryLong(req.getParameter("teamId"));
            if (tournamentId == null || teamId == null) {
                writeJson(resp, Result.error(400, "缺少参数 tournamentId / teamId"));
                return;
            }
            writeJson(resp, Result.success("报名成功", service.register(tournamentId, teamId)));
        } catch (Exception e) {
            handleError(resp, e);
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String p = req.getPathInfo();
            if (p == null || !p.startsWith("/review/")) {
                writeJson(resp, Result.error(400, "非法路径"));
                return;
            }
            Long id = parseId(p.substring("/review".length()));
            Integer status = queryInt(req.getParameter("status"));
            if (id == null) {
                writeJson(resp, Result.error(400, "非法的报名ID"));
                return;
            }
            writeJson(resp, Result.success("审核完成", service.review(id, status)));
        } catch (Exception e) {
            handleError(resp, e);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Long id = parseId(req.getPathInfo());
            if (id == null) {
                writeJson(resp, Result.error(400, "非法的报名ID"));
                return;
            }
            service.delete(id);
            writeJson(resp, Result.success());
        } catch (Exception e) {
            handleError(resp, e);
        }
    }
}

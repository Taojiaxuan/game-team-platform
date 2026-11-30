package com.gameteam.web;

import com.gameteam.common.Result;
import com.gameteam.entity.Tournament;
import com.gameteam.service.TournamentService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 赛事 REST 接口：/api/tournament/list?status=、/api/tournament/{id}、/api/tournament。
 */
@WebServlet("/api/tournament/*")
public class TournamentServlet extends BaseServlet {

    private final TournamentService service = new TournamentService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String p = req.getPathInfo();
            if (p == null || p.equals("/") || p.equals("/list")) {
                Integer status = queryInt(req.getParameter("status"));
                writeJson(resp, Result.success(service.list(status)));
            } else {
                Long id = parseId(p);
                if (id == null) {
                    writeJson(resp, Result.error(400, "非法的赛事ID"));
                    return;
                }
                writeJson(resp, Result.success(service.get(id)));
            }
        } catch (Exception e) {
            handleError(resp, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Tournament tournament = readJson(req, Tournament.class);
            writeJson(resp, Result.success("创建成功", service.create(tournament)));
        } catch (Exception e) {
            handleError(resp, e);
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Tournament tournament = readJson(req, Tournament.class);
            writeJson(resp, Result.success("更新成功", service.update(tournament)));
        } catch (Exception e) {
            handleError(resp, e);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Long id = parseId(req.getPathInfo());
            if (id == null) {
                writeJson(resp, Result.error(400, "非法的赛事ID"));
                return;
            }
            service.delete(id);
            writeJson(resp, Result.success());
        } catch (Exception e) {
            handleError(resp, e);
        }
    }
}

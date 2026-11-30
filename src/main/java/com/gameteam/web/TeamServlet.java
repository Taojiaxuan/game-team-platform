package com.gameteam.web;

import com.gameteam.common.Result;
import com.gameteam.entity.Team;
import com.gameteam.service.TeamService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 战队 REST 接口：/api/team/list、/api/team/{id}、/api/team。
 */
@WebServlet("/api/team/*")
public class TeamServlet extends BaseServlet {

    private final TeamService service = new TeamService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String p = req.getPathInfo();
            if (p == null || p.equals("/") || p.equals("/list")) {
                writeJson(resp, Result.success(service.list()));
            } else {
                Long id = parseId(p);
                if (id == null) {
                    writeJson(resp, Result.error(400, "非法的战队ID"));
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
            Team team = readJson(req, Team.class);
            writeJson(resp, Result.success("创建成功", service.create(team)));
        } catch (Exception e) {
            handleError(resp, e);
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Team team = readJson(req, Team.class);
            writeJson(resp, Result.success("更新成功", service.update(team)));
        } catch (Exception e) {
            handleError(resp, e);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Long id = parseId(req.getPathInfo());
            if (id == null) {
                writeJson(resp, Result.error(400, "非法的战队ID"));
                return;
            }
            service.delete(id);
            writeJson(resp, Result.success());
        } catch (Exception e) {
            handleError(resp, e);
        }
    }
}

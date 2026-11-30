package com.gameteam.web;

import com.gameteam.common.Result;
import com.gameteam.entity.Member;
import com.gameteam.service.MemberService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 队员 REST 接口：/api/member/list?teamId=、/api/member/{id}、/api/member。
 */
@WebServlet("/api/member/*")
public class MemberServlet extends BaseServlet {

    private final MemberService service = new MemberService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String p = req.getPathInfo();
            if (p == null || p.equals("/") || p.equals("/list")) {
                Long teamId = queryLong(req.getParameter("teamId"));
                writeJson(resp, Result.success(service.list(teamId)));
            } else {
                Long id = parseId(p);
                if (id == null) {
                    writeJson(resp, Result.error(400, "非法的队员ID"));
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
            Member member = readJson(req, Member.class);
            writeJson(resp, Result.success("创建成功", service.create(member)));
        } catch (Exception e) {
            handleError(resp, e);
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Member member = readJson(req, Member.class);
            writeJson(resp, Result.success("更新成功", service.update(member)));
        } catch (Exception e) {
            handleError(resp, e);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Long id = parseId(req.getPathInfo());
            if (id == null) {
                writeJson(resp, Result.error(400, "非法的队员ID"));
                return;
            }
            service.delete(id);
            writeJson(resp, Result.success());
        } catch (Exception e) {
            handleError(resp, e);
        }
    }
}

package com.gameteam.web;

import com.gameteam.service.MemberService;
import com.gameteam.service.RegistrationService;
import com.gameteam.service.TeamService;
import com.gameteam.service.TournamentService;
import com.gameteam.vo.TeamVO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 页面 Servlet：服务端渲染 JSP 列表页（对应原 PageController）。
 * 增删改由页面 JS 调用 /api/** 接口完成。
 */
@WebServlet({"/", "/team", "/team/list", "/member", "/tournament", "/registration"})
public class PageServlet extends HttpServlet {

    private final TeamService teamService = new TeamService();
    private final MemberService memberService = new MemberService();
    private final TournamentService tournamentService = new TournamentService();
    private final RegistrationService registrationService = new RegistrationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String path = req.getServletPath();
        try {
            switch (path) {
                case "/team":
                case "/team/list": {
                    req.setAttribute("teams", teamService.list());
                    req.getRequestDispatcher("/WEB-INF/jsp/team.jsp").forward(req, resp);
                    break;
                }
                case "/member": {
                    Long teamId = parseLong(req.getParameter("teamId"));
                    List<TeamVO> teams = teamService.list();
                    req.setAttribute("members", memberService.list(teamId));
                    req.setAttribute("teams", teams);
                    req.setAttribute("teamNames", teams.stream()
                            .collect(Collectors.toMap(TeamVO::getId, TeamVO::getName, (a, b) -> a)));
                    req.setAttribute("teamId", teamId);
                    req.getRequestDispatcher("/WEB-INF/jsp/member.jsp").forward(req, resp);
                    break;
                }
                case "/tournament": {
                    Integer status = parseInt(req.getParameter("status"));
                    req.setAttribute("tournaments", tournamentService.list(status));
                    req.setAttribute("status", status);
                    req.getRequestDispatcher("/WEB-INF/jsp/tournament.jsp").forward(req, resp);
                    break;
                }
                case "/registration": {
                    req.setAttribute("registrations", registrationService.list());
                    req.setAttribute("openTournaments", tournamentService.list(1));
                    req.setAttribute("teams", teamService.list());
                    req.getRequestDispatcher("/WEB-INF/jsp/registration.jsp").forward(req, resp);
                    break;
                }
                default: {
                    req.getRequestDispatcher("/WEB-INF/jsp/index.jsp").forward(req, resp);
                }
            }
        } catch (Exception e) {
            throw new ServletException("页面加载失败", e);
        }
    }

    private Long parseLong(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer parseInt(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

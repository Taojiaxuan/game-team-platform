package com.gameteam.service;

import com.gameteam.common.BusinessException;
import com.gameteam.dao.MemberDao;
import com.gameteam.dao.RegistrationDao;
import com.gameteam.dao.TeamDao;
import com.gameteam.dao.TournamentDao;
import com.gameteam.entity.Registration;
import com.gameteam.entity.Team;
import com.gameteam.entity.Tournament;
import com.gameteam.vo.RegistrationVO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 报名业务逻辑（JDBC 实现，无 Spring）。
 */
public class RegistrationService {

    private final RegistrationDao registrationDao = new RegistrationDao();
    private final TournamentDao tournamentDao = new TournamentDao();
    private final TeamDao teamDao = new TeamDao();
    private final MemberDao memberDao = new MemberDao();

    /** 报名列表，附带赛事与战队信息。 */
    public List<RegistrationVO> list() {
        return registrationDao.listVO();
    }

    /**
     * 战队报名参加赛事。校验规则：
     * 1. 赛事存在且处于「报名中」状态；
     * 2. 未过报名截止时间；
     * 3. 战队存在；
     * 4. 战队队员人数满足赛事要求；
     * 5. 已报名（未拒绝）的战队数量未达上限；
     * 6. 同一战队不能重复报名同一赛事。
     */
    public Registration register(Long tournamentId, Long teamId) {
        Tournament tournament = tournamentDao.getById(tournamentId);
        if (tournament == null) {
            throw new BusinessException("赛事不存在");
        }
        if (tournament.getStatus() == null || tournament.getStatus() != 1) {
            throw new BusinessException("该赛事当前不在报名阶段");
        }
        if (tournament.getRegistrationDeadline() != null
                && LocalDateTime.now().isAfter(tournament.getRegistrationDeadline())) {
            throw new BusinessException("报名已截止");
        }

        Team team = teamDao.getById(teamId);
        if (team == null) {
            throw new BusinessException("战队不存在");
        }

        int memberCount = memberDao.countByTeam(teamId);
        if (tournament.getTeamSize() != null && memberCount < tournament.getTeamSize()) {
            throw new BusinessException("队员人数不足，该赛事要求每队至少 "
                    + tournament.getTeamSize() + " 人，当前 " + memberCount + " 人");
        }

        long registered = registrationDao.countActive(tournamentId);
        if (tournament.getMaxTeams() != null && registered >= tournament.getMaxTeams()) {
            throw new BusinessException("报名战队数量已达上限");
        }

        if (registrationDao.exists(tournamentId, teamId)) {
            throw new BusinessException("该战队已报名此赛事，请勿重复报名");
        }

        Registration registration = new Registration();
        registration.setTournamentId(tournamentId);
        registration.setTeamId(teamId);
        registration.setStatus(0);
        registration.setRegisterTime(LocalDateTime.now());
        registrationDao.insert(registration);
        return registration;
    }

    /** 审核报名：通过(1) / 拒绝(2)。 */
    public Registration review(Long id, Integer status) {
        if (status == null || (status != 1 && status != 2)) {
            throw new BusinessException("审核状态只能为 1(通过) 或 2(拒绝)");
        }
        Registration registration = registrationDao.getById(id);
        if (registration == null) {
            throw new BusinessException("报名记录不存在");
        }
        registrationDao.updateStatus(id, status);
        registration.setStatus(status);
        return registration;
    }

    public void delete(Long id) {
        if (registrationDao.getById(id) == null) {
            throw new BusinessException("报名记录不存在");
        }
        registrationDao.deleteById(id);
    }
}

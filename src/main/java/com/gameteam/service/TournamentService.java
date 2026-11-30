package com.gameteam.service;

import com.gameteam.common.BusinessException;
import com.gameteam.dao.TournamentDao;
import com.gameteam.entity.Tournament;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 赛事业务逻辑（JDBC 实现，无 Spring）。
 */
public class TournamentService {

    private final TournamentDao tournamentDao = new TournamentDao();

    /** 赛事列表，可按状态筛选。 */
    public List<Tournament> list(Integer status) {
        return tournamentDao.list(status);
    }

    public Tournament get(Long id) {
        Tournament tournament = tournamentDao.getById(id);
        if (tournament == null) {
            throw new BusinessException("赛事不存在");
        }
        return tournament;
    }

    public Tournament create(Tournament tournament) {
        validate(tournament);
        tournament.setId(null);
        tournament.setCreateTime(LocalDateTime.now());
        tournamentDao.insert(tournament);
        return tournament;
    }

    public Tournament update(Tournament tournament) {
        if (tournament.getId() == null || tournamentDao.getById(tournament.getId()) == null) {
            throw new BusinessException("赛事不存在");
        }
        validate(tournament);
        tournamentDao.update(tournament);
        return tournamentDao.getById(tournament.getId());
    }

    /** 删除赛事，同时删除其报名记录。 */
    public void delete(Long id) {
        if (tournamentDao.getById(id) == null) {
            throw new BusinessException("赛事不存在");
        }
        tournamentDao.deleteCascade(id);
    }

    private void validate(Tournament t) {
        if (t.getName() == null || t.getName().isBlank()) {
            throw new BusinessException("赛事名称不能为空");
        }
        if (t.getGameName() == null || t.getGameName().isBlank()) {
            throw new BusinessException("游戏项目不能为空");
        }
        if (t.getStartTime() != null && t.getEndTime() != null && t.getEndTime().isBefore(t.getStartTime())) {
            throw new BusinessException("结束时间不能早于开始时间");
        }
        if (t.getMaxTeams() == null || t.getMaxTeams() <= 0) {
            throw new BusinessException("报名战队上限必须大于 0");
        }
        if (t.getTeamSize() == null || t.getTeamSize() <= 0) {
            throw new BusinessException("每队人数要求必须大于 0");
        }
    }
}

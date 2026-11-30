package com.gameteam.service;

import com.gameteam.common.BusinessException;
import com.gameteam.dao.MemberDao;
import com.gameteam.dao.TeamDao;
import com.gameteam.entity.Member;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 队员业务逻辑（JDBC 实现，无 Spring）。
 */
public class MemberService {

    private final MemberDao memberDao = new MemberDao();
    private final TeamDao teamDao = new TeamDao();

    /** 队员列表，可按战队筛选。 */
    public List<Member> list(Long teamId) {
        return memberDao.list(teamId);
    }

    public Member get(Long id) {
        Member member = memberDao.getById(id);
        if (member == null) {
            throw new BusinessException("队员不存在");
        }
        return member;
    }

    public Member create(Member member) {
        if (member.getName() == null || member.getName().isBlank()) {
            throw new BusinessException("姓名不能为空");
        }
        if (member.getTeamId() == null || teamDao.getById(member.getTeamId()) == null) {
            throw new BusinessException("所属战队不存在");
        }
        member.setId(null);
        member.setCreateTime(LocalDateTime.now());
        memberDao.insert(member);
        return member;
    }

    public Member update(Member member) {
        if (member.getId() == null || memberDao.getById(member.getId()) == null) {
            throw new BusinessException("队员不存在");
        }
        if (member.getTeamId() != null && teamDao.getById(member.getTeamId()) == null) {
            throw new BusinessException("所属战队不存在");
        }
        memberDao.update(member);
        return memberDao.getById(member.getId());
    }

    public void delete(Long id) {
        if (memberDao.getById(id) == null) {
            throw new BusinessException("队员不存在");
        }
        memberDao.deleteById(id);
    }

    /** 统计某战队队员数量，供报名校验使用。 */
    public int countByTeam(Long teamId) {
        return memberDao.countByTeam(teamId);
    }
}

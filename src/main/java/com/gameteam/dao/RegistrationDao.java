package com.gameteam.dao;

import com.gameteam.entity.Registration;
import com.gameteam.util.DBUtil;
import com.gameteam.vo.RegistrationVO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * 报名数据访问（JDBC）。
 */
public class RegistrationDao {

    /** 报名列表，附带赛事名称、游戏项目、战队名称。 */
    public List<RegistrationVO> listVO() {
        String sql = "SELECT r.id, r.tournament_id, r.team_id, r.status, r.register_time, "
                + "t.name AS tournament_name, t.game_name, tm.name AS team_name "
                + "FROM registration r "
                + "LEFT JOIN tournament t ON r.tournament_id=t.id "
                + "LEFT JOIN team tm ON r.team_id=tm.id "
                + "ORDER BY r.register_time DESC, r.id DESC";
        List<RegistrationVO> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                RegistrationVO vo = new RegistrationVO();
                vo.setId(rs.getLong("id"));
                vo.setTournamentId(rs.getLong("tournament_id"));
                vo.setTeamId(rs.getLong("team_id"));
                vo.setStatus(rs.getInt("status"));
                Timestamp ts = rs.getTimestamp("register_time");
                vo.setRegisterTime(ts == null ? null : ts.toLocalDateTime());
                vo.setTournamentName(rs.getString("tournament_name"));
                vo.setGameName(rs.getString("game_name"));
                vo.setTeamName(rs.getString("team_name"));
                list.add(vo);
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询报名列表失败", e);
        }
        return list;
    }

    public Registration getById(Long id) {
        String sql = "SELECT id,tournament_id,team_id,status,register_time FROM registration WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Registration r = new Registration();
                r.setId(rs.getLong("id"));
                r.setTournamentId(rs.getLong("tournament_id"));
                r.setTeamId(rs.getLong("team_id"));
                r.setStatus(rs.getInt("status"));
                Timestamp ts = rs.getTimestamp("register_time");
                r.setRegisterTime(ts == null ? null : ts.toLocalDateTime());
                return r;
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询报名记录失败", e);
        }
    }

    public void insert(Registration r) {
        String sql = "INSERT INTO registration(tournament_id,team_id,status,register_time) VALUES(?,?,?,?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, r.getTournamentId());
            ps.setLong(2, r.getTeamId());
            ps.setInt(3, r.getStatus() != null ? r.getStatus() : 0);
            ps.setTimestamp(4, Timestamp.valueOf(r.getRegisterTime()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    r.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("新增报名失败", e);
        }
    }

    public void updateStatus(Long id, Integer status) {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE registration SET status=? WHERE id=?")) {
            ps.setInt(1, status);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新报名状态失败", e);
        }
    }

    public void deleteById(Long id) {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM registration WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("删除报名记录失败", e);
        }
    }

    /** 统计某赛事已报名（未拒绝，status<>2）的战队数量。 */
    public long countActive(Long tournamentId) {
        String sql = "SELECT COUNT(*) FROM registration WHERE tournament_id=? AND status<>2";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, tournamentId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("统计报名数量失败", e);
        }
    }

    /** 是否已存在同一战队对同一赛事的报名记录。 */
    public boolean exists(Long tournamentId, Long teamId) {
        String sql = "SELECT COUNT(*) FROM registration WHERE tournament_id=? AND team_id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, tournamentId);
            ps.setLong(2, teamId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("校验重复报名失败", e);
        }
    }
}

package com.gameteam.dao;

import com.gameteam.entity.Member;
import com.gameteam.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 队员数据访问（JDBC）。
 */
public class MemberDao {

    private static final String COLS = "id,team_id,name,game_id,role,phone,create_time";

    public List<Member> list(Long teamId) {
        StringBuilder sql = new StringBuilder("SELECT " + COLS + " FROM member");
        if (teamId != null) {
            sql.append(" WHERE team_id=?");
        }
        sql.append(" ORDER BY create_time DESC, id DESC");
        List<Member> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            if (teamId != null) {
                ps.setLong(1, teamId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询队员列表失败", e);
        }
        return list;
    }

    public Member getById(Long id) {
        String sql = "SELECT " + COLS + " FROM member WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询队员失败", e);
        }
    }

    public int countByTeam(Long teamId) {
        String sql = "SELECT COUNT(*) FROM member WHERE team_id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, teamId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("统计队员数量失败", e);
        }
    }

    public void insert(Member m) {
        String sql = "INSERT INTO member(team_id,name,game_id,role,phone,create_time) VALUES(?,?,?,?,?,?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, m.getTeamId());
            ps.setString(2, m.getName());
            ps.setString(3, m.getGameId());
            ps.setString(4, m.getRole());
            ps.setString(5, m.getPhone());
            ps.setTimestamp(6, Timestamp.valueOf(m.getCreateTime()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    m.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("新增队员失败", e);
        }
    }

    public void update(Member m) {
        String sql = "UPDATE member SET team_id=?, name=?, game_id=?, role=?, phone=? WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, m.getTeamId());
            ps.setString(2, m.getName());
            ps.setString(3, m.getGameId());
            ps.setString(4, m.getRole());
            ps.setString(5, m.getPhone());
            ps.setLong(6, m.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新队员失败", e);
        }
    }

    public void deleteById(Long id) {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM member WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("删除队员失败", e);
        }
    }

    private Member map(ResultSet rs) throws SQLException {
        Member m = new Member();
        m.setId(rs.getLong("id"));
        m.setTeamId(rs.getLong("team_id"));
        m.setName(rs.getString("name"));
        m.setGameId(rs.getString("game_id"));
        m.setRole(rs.getString("role"));
        m.setPhone(rs.getString("phone"));
        Timestamp ts = rs.getTimestamp("create_time");
        m.setCreateTime(ts == null ? null : ts.toLocalDateTime());
        return m;
    }
}

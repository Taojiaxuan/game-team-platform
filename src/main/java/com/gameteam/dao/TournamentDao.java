package com.gameteam.dao;

import com.gameteam.entity.Tournament;
import com.gameteam.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 赛事数据访问（JDBC）。
 */
public class TournamentDao {

    private static final String COLS =
            "id,name,game_name,start_time,end_time,registration_deadline,"
                    + "max_teams,team_size,status,description,create_time";

    public List<Tournament> list(Integer status) {
        StringBuilder sql = new StringBuilder("SELECT " + COLS + " FROM tournament");
        if (status != null) {
            sql.append(" WHERE status=?");
        }
        sql.append(" ORDER BY create_time DESC, id DESC");
        List<Tournament> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            if (status != null) {
                ps.setInt(1, status);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询赛事列表失败", e);
        }
        return list;
    }

    public Tournament getById(Long id) {
        String sql = "SELECT " + COLS + " FROM tournament WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询赛事失败", e);
        }
    }

    public void insert(Tournament t) {
        String sql = "INSERT INTO tournament(name,game_name,start_time,end_time,registration_deadline,"
                + "max_teams,team_size,status,description,create_time) VALUES(?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getName());
            ps.setString(2, t.getGameName());
            setTs(ps, 3, t.getStartTime());
            setTs(ps, 4, t.getEndTime());
            setTs(ps, 5, t.getRegistrationDeadline());
            ps.setInt(6, t.getMaxTeams() != null ? t.getMaxTeams() : 16);
            ps.setInt(7, t.getTeamSize() != null ? t.getTeamSize() : 5);
            ps.setInt(8, t.getStatus() != null ? t.getStatus() : 0);
            ps.setString(9, t.getDescription());
            ps.setTimestamp(10, Timestamp.valueOf(t.getCreateTime()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    t.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("新增赛事失败", e);
        }
    }

    public void update(Tournament t) {
        String sql = "UPDATE tournament SET name=?, game_name=?, start_time=?, end_time=?, "
                + "registration_deadline=?, max_teams=?, team_size=?, status=?, description=? WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, t.getName());
            ps.setString(2, t.getGameName());
            setTs(ps, 3, t.getStartTime());
            setTs(ps, 4, t.getEndTime());
            setTs(ps, 5, t.getRegistrationDeadline());
            ps.setInt(6, t.getMaxTeams() != null ? t.getMaxTeams() : 16);
            ps.setInt(7, t.getTeamSize() != null ? t.getTeamSize() : 5);
            ps.setInt(8, t.getStatus() != null ? t.getStatus() : 0);
            ps.setString(9, t.getDescription());
            ps.setLong(10, t.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新赛事失败", e);
        }
    }

    /** 删除赛事，并级联删除其报名记录（同一事务）。 */
    public void deleteCascade(Long id) {
        try (Connection c = DBUtil.getConnection()) {
            boolean oldAuto = c.getAutoCommit();
            c.setAutoCommit(false);
            try (PreparedStatement delReg = c.prepareStatement("DELETE FROM registration WHERE tournament_id=?");
                 PreparedStatement delT = c.prepareStatement("DELETE FROM tournament WHERE id=?")) {
                delReg.setLong(1, id);
                delReg.executeUpdate();
                delT.setLong(1, id);
                delT.executeUpdate();
                c.commit();
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(oldAuto);
            }
        } catch (SQLException e) {
            throw new RuntimeException("删除赛事失败", e);
        }
    }

    private Tournament map(ResultSet rs) throws SQLException {
        Tournament t = new Tournament();
        t.setId(rs.getLong("id"));
        t.setName(rs.getString("name"));
        t.setGameName(rs.getString("game_name"));
        t.setStartTime(toLdt(rs.getTimestamp("start_time")));
        t.setEndTime(toLdt(rs.getTimestamp("end_time")));
        t.setRegistrationDeadline(toLdt(rs.getTimestamp("registration_deadline")));
        t.setMaxTeams(rs.getInt("max_teams"));
        t.setTeamSize(rs.getInt("team_size"));
        t.setStatus(rs.getInt("status"));
        t.setDescription(rs.getString("description"));
        t.setCreateTime(toLdt(rs.getTimestamp("create_time")));
        return t;
    }

    private static void setTs(PreparedStatement ps, int idx, LocalDateTime ldt) throws SQLException {
        if (ldt != null) {
            ps.setTimestamp(idx, Timestamp.valueOf(ldt));
        } else {
            ps.setNull(idx, Types.TIMESTAMP);
        }
    }

    private static LocalDateTime toLdt(Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }
}

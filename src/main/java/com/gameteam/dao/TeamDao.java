package com.gameteam.dao;

import com.gameteam.entity.Team;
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
 * 战队数据访问（JDBC）。
 */
public class TeamDao {

    private static final String COLS =
            "id,name,tag,captain_name,contact_phone,description,create_time";

    public List<Team> listAll() {
        String sql = "SELECT " + COLS + " FROM team ORDER BY create_time DESC, id DESC";
        List<Team> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询战队列表失败", e);
        }
        return list;
    }

    public Team getById(Long id) {
        String sql = "SELECT " + COLS + " FROM team WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询战队失败", e);
        }
    }

    public boolean existsByName(String name, Long excludeId) {
        String sql = "SELECT COUNT(*) FROM team WHERE name=?"
                + (excludeId != null ? " AND id<>?" : "");
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            if (excludeId != null) {
                ps.setLong(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("校验战队名称失败", e);
        }
    }

    public void insert(Team t) {
        String sql = "INSERT INTO team(name,tag,captain_name,contact_phone,description,create_time) "
                + "VALUES(?,?,?,?,?,?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getName());
            ps.setString(2, t.getTag());
            ps.setString(3, t.getCaptainName());
            ps.setString(4, t.getContactPhone());
            ps.setString(5, t.getDescription());
            ps.setTimestamp(6, Timestamp.valueOf(t.getCreateTime()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    t.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("新增战队失败", e);
        }
    }

    public void update(Team t) {
        String sql = "UPDATE team SET name=?, tag=?, captain_name=?, contact_phone=?, description=? "
                + "WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, t.getName());
            ps.setString(2, t.getTag());
            ps.setString(3, t.getCaptainName());
            ps.setString(4, t.getContactPhone());
            ps.setString(5, t.getDescription());
            ps.setLong(6, t.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新战队失败", e);
        }
    }

    /** 删除战队，并级联删除其队员与报名记录（同一事务）。 */
    public void deleteCascade(Long id) {
        try (Connection c = DBUtil.getConnection()) {
            boolean oldAuto = c.getAutoCommit();
            c.setAutoCommit(false);
            try (PreparedStatement delReg = c.prepareStatement("DELETE FROM registration WHERE team_id=?");
                 PreparedStatement delMem = c.prepareStatement("DELETE FROM member WHERE team_id=?");
                 PreparedStatement delTeam = c.prepareStatement("DELETE FROM team WHERE id=?")) {
                delReg.setLong(1, id);
                delReg.executeUpdate();
                delMem.setLong(1, id);
                delMem.executeUpdate();
                delTeam.setLong(1, id);
                delTeam.executeUpdate();
                c.commit();
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(oldAuto);
            }
        } catch (SQLException e) {
            throw new RuntimeException("删除战队失败", e);
        }
    }

    private Team map(ResultSet rs) throws SQLException {
        Team t = new Team();
        t.setId(rs.getLong("id"));
        t.setName(rs.getString("name"));
        t.setTag(rs.getString("tag"));
        t.setCaptainName(rs.getString("captain_name"));
        t.setContactPhone(rs.getString("contact_phone"));
        t.setDescription(rs.getString("description"));
        t.setCreateTime(toLdt(rs.getTimestamp("create_time")));
        return t;
    }

    private static LocalDateTime toLdt(Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }
}

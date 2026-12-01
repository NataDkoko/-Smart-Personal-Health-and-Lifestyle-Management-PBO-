package com.kelompok.healthapp.repository;

import com.kelompok.healthapp.model.log.SleepLog;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class JdbcSleepLogRepository extends JdbcRepository<SleepLog> {

    @Override
    protected String table() {
        return "sleep_logs";
    }

    @Override
    protected void upsert(Connection con, SleepLog s) throws SQLException {
        String sql = "INSERT INTO sleep_logs (id, user_id, sleep_time, wake_time) VALUES (?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE user_id=VALUES(user_id), "
                + "sleep_time=VALUES(sleep_time), wake_time=VALUES(wake_time)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getId());
            ps.setString(2, s.getUserId());
            ps.setTimestamp(3, Timestamp.valueOf(s.getSleepTime()));
            ps.setTimestamp(4, Timestamp.valueOf(s.getWakeTime()));
            ps.executeUpdate();
        }
    }

    @Override
    protected SleepLog map(ResultSet rs, Connection con) throws SQLException {
        SleepLog s = new SleepLog(rs.getTimestamp("sleep_time").toLocalDateTime(),
                rs.getTimestamp("wake_time").toLocalDateTime());
        s.setId(rs.getString("id"));
        s.setUserId(rs.getString("user_id"));
        return s;
    }
}
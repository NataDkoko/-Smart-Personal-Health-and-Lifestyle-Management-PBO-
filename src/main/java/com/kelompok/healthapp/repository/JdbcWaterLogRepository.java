package com.kelompok.healthapp.repository;

import com.kelompok.healthapp.model.log.WaterLog;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class JdbcWaterLogRepository extends JdbcRepository<WaterLog> {

    @Override
    protected String table() {
        return "water_logs";
    }

    @Override
    protected void upsert(Connection con, WaterLog w) throws SQLException {
        String sql = "INSERT INTO water_logs (id, user_id, volume_ml, log_date) VALUES (?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE user_id=VALUES(user_id), "
                + "volume_ml=VALUES(volume_ml), log_date=VALUES(log_date)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, w.getId());
            ps.setString(2, w.getUserId());
            ps.setInt(3, w.getVolumeMl());
            ps.setDate(4, Date.valueOf(w.getDate()));
            ps.executeUpdate();
        }
    }

    @Override
    protected WaterLog map(ResultSet rs, Connection con) throws SQLException {
        WaterLog w = new WaterLog(rs.getInt("volume_ml"), rs.getDate("log_date").toLocalDate());
        w.setId(rs.getString("id"));
        w.setUserId(rs.getString("user_id"));
        return w;
    }
}
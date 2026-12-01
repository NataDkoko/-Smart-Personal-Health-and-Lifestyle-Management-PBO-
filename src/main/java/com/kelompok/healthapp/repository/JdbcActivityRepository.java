package com.kelompok.healthapp.repository;

import com.kelompok.healthapp.model.activity.Activity;
import com.kelompok.healthapp.model.activity.CardioActivity;
import com.kelompok.healthapp.model.activity.FlexibilityActivity;
import com.kelompok.healthapp.model.activity.StrengthActivity;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class JdbcActivityRepository extends JdbcRepository<Activity> {

    @Override
    protected String table() {
        return "activities";
    }

    @Override
    protected void upsert(Connection con, Activity a) throws SQLException {
        String sql = "INSERT INTO activities (id, user_id, type, name, minutes, log_date) "
                + "VALUES (?,?,?,?,?,?) ON DUPLICATE KEY UPDATE user_id=VALUES(user_id), "
                + "type=VALUES(type), name=VALUES(name), minutes=VALUES(minutes), "
                + "log_date=VALUES(log_date)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, a.getId());
            ps.setString(2, a.getUserId());
            ps.setString(3, typeOf(a));
            ps.setString(4, a.getName());
            ps.setInt(5, a.getDurationMinutes());
            ps.setDate(6, Date.valueOf(a.getDate()));
            ps.executeUpdate();
        }
    }

    @Override
    protected Activity map(ResultSet rs, Connection con) throws SQLException {
        String name = rs.getString("name");
        int minutes = rs.getInt("minutes");
        LocalDate date = rs.getDate("log_date").toLocalDate();

        Activity a = switch (rs.getString("type")) {
            case "CARDIO" -> new CardioActivity(name, minutes, date);
            case "STRENGTH" -> new StrengthActivity(name, minutes, date);
            default -> new FlexibilityActivity(name, minutes, date);
        };
        a.setId(rs.getString("id"));
        a.setUserId(rs.getString("user_id"));
        return a;
    }

    private String typeOf(Activity a) {
        if (a instanceof CardioActivity) return "CARDIO";
        if (a instanceof StrengthActivity) return "STRENGTH";
        return "FLEXIBILITY";
    }
}
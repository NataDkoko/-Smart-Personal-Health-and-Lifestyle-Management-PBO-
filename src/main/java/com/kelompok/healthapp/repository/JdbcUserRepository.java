package com.kelompok.healthapp.repository;

import com.kelompok.healthapp.model.ActivityLevel;
import com.kelompok.healthapp.model.Gender;
import com.kelompok.healthapp.model.HealthProfile;
import com.kelompok.healthapp.model.User;
import com.kelompok.healthapp.model.goal.GainWeightGoal;
import com.kelompok.healthapp.model.goal.Goal;
import com.kelompok.healthapp.model.goal.LoseWeightGoal;
import com.kelompok.healthapp.model.goal.MaintainWeightGoal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

public class JdbcUserRepository extends JdbcRepository<User> {

    @Override
    protected String table() {
        return "users";
    }

    @Override
    protected void upsert(Connection con, User u) throws SQLException {
        String sql = "INSERT INTO users (id, name, age, gender, height_cm, weight_kg, "
                + "activity_level, goal_type, goal_target_weight) VALUES (?,?,?,?,?,?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE name=VALUES(name), age=VALUES(age), "
                + "gender=VALUES(gender), height_cm=VALUES(height_cm), weight_kg=VALUES(weight_kg), "
                + "activity_level=VALUES(activity_level), goal_type=VALUES(goal_type), "
                + "goal_target_weight=VALUES(goal_target_weight)";
        HealthProfile p = u.getProfile();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getId());
            ps.setString(2, u.getName());
            ps.setInt(3, p.getAge());
            ps.setString(4, p.getGender().name());
            ps.setDouble(5, p.getHeightCm());
            ps.setDouble(6, p.getWeightKg());
            ps.setString(7, p.getActivityLevel().name());
            Goal g = u.getGoal();
            if (g == null) {
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.DOUBLE);
            } else {
                ps.setString(8, goalType(g));
                ps.setDouble(9, g.getTargetWeightKg());
            }
            ps.executeUpdate();
        }
    }

    @Override
    protected User map(ResultSet rs, Connection con) throws SQLException {
        HealthProfile profile = new HealthProfile(
                rs.getInt("age"),
                Gender.valueOf(rs.getString("gender")),
                rs.getDouble("height_cm"),
                rs.getDouble("weight_kg"),
                ActivityLevel.valueOf(rs.getString("activity_level")));
        User user = new User(rs.getString("id"), rs.getString("name"), profile);

        String type = rs.getString("goal_type");
        if (type != null) {
            double target = rs.getDouble("goal_target_weight");
            switch (type) {
                case "LOSE" -> user.setGoal(new LoseWeightGoal(target));
                case "GAIN" -> user.setGoal(new GainWeightGoal(target));
                default -> user.setGoal(new MaintainWeightGoal(target));
            }
        }
        return user;
    }

    private String goalType(Goal g) {
        if (g instanceof LoseWeightGoal) return "LOSE";
        if (g instanceof GainWeightGoal) return "GAIN";
        return "MAINTAIN";
    }
}
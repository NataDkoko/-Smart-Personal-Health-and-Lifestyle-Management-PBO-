package com.kelompok.healthapp.repository;

import com.kelompok.healthapp.model.nutrition.FoodItem;
import com.kelompok.healthapp.model.nutrition.Meal;
import com.kelompok.healthapp.model.nutrition.MealType;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class JdbcMealRepository extends JdbcRepository<Meal> {

    @Override
    protected String table() {
        return "meals";
    }

    @Override
    protected void upsert(Connection con, Meal m) throws SQLException {
        con.setAutoCommit(false);
        try {
            String sql = "INSERT INTO meals (id, user_id, meal_type, log_date) VALUES (?,?,?,?) "
                    + "ON DUPLICATE KEY UPDATE user_id=VALUES(user_id), "
                    + "meal_type=VALUES(meal_type), log_date=VALUES(log_date)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, m.getId());
                ps.setString(2, m.getUserId());
                ps.setString(3, m.getType().name());
                ps.setDate(4, Date.valueOf(m.getDate()));
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM food_items WHERE meal_id = ?")) {
                ps.setString(1, m.getId());
                ps.executeUpdate();
            }
            String insertFood = "INSERT INTO food_items (meal_id, name, calories_per_portion, portions) "
                    + "VALUES (?,?,?,?)";
            try (PreparedStatement ps = con.prepareStatement(insertFood)) {
                for (FoodItem f : m.getFoods()) {
                    ps.setString(1, m.getId());
                    ps.setString(2, f.getName());
                    ps.setDouble(3, f.getCaloriesPerPortion());
                    ps.setDouble(4, f.getPortions());
                    ps.executeUpdate();
                }
            }
            con.commit();
        } catch (SQLException e) {
            con.rollback();
            throw e;
        }
    }

    @Override
    protected Meal map(ResultSet rs, Connection con) throws SQLException {
        Meal meal = new Meal(MealType.valueOf(rs.getString("meal_type")),
                rs.getDate("log_date").toLocalDate());
        meal.setId(rs.getString("id"));
        meal.setUserId(rs.getString("user_id"));

        String sql = "SELECT name, calories_per_portion, portions FROM food_items "
                + "WHERE meal_id = ? ORDER BY id";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, meal.getId());
            try (ResultSet fr = ps.executeQuery()) {
                while (fr.next()) {
                    meal.addFood(fr.getString("name"),
                            fr.getDouble("calories_per_portion"),
                            fr.getDouble("portions"));
                }
            }
        }
        return meal;
    }
}
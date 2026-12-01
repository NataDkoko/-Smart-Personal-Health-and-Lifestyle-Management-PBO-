package com.kelompok.healthapp.repository;

import com.kelompok.healthapp.exception.StorageException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class JdbcRepository<T> implements Repository<T> {

    protected abstract String table();

    protected abstract T map(ResultSet rs, Connection con) throws SQLException;

    protected abstract void upsert(Connection con, T item) throws SQLException;

    @Override
    public void save(T item) {
        try (Connection con = DatabaseConnection.get()) {
            upsert(con, item);
        } catch (SQLException e) {
            throw new StorageException("Gagal menyimpan ke tabel " + table(), e);
        }
    }

    @Override
    public List<T> findAll() {
        String sql = "SELECT * FROM " + table();
        try (Connection con = DatabaseConnection.get();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<T> result = new ArrayList<>();
            while (rs.next()) {
                result.add(map(rs, con));
            }
            return result;
        } catch (SQLException e) {
            throw new StorageException("Gagal membaca tabel " + table(), e);
        }
    }

    @Override
    public Optional<T> findById(String id) {
        String sql = "SELECT * FROM " + table() + " WHERE id = ?";
        try (Connection con = DatabaseConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs, con)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new StorageException("Gagal membaca tabel " + table(), e);
        }
    }

    @Override
    public boolean delete(String id) {
        String sql = "DELETE FROM " + table() + " WHERE id = ?";
        try (Connection con = DatabaseConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new StorageException("Gagal menghapus dari tabel " + table(), e);
        }
    }
}
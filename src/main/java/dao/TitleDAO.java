package com.banking.dao;

import com.banking.db.DBConnection;
import com.banking.model.Title;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TitleDAO {

    public void insert(Title title) {
        String sql = "INSERT INTO TITLES (code, label) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, title.getCode());
            stmt.setString(2, title.getLabel());
            stmt.executeUpdate();
            System.out.println("Title inserted: " + title.getCode());

        } catch (SQLException e) {
            System.out.println("Insert error: " + e.getMessage());
        }
    }

    public List<Title> getAll() {
        List<Title> list = new ArrayList<>();
        String sql = "SELECT * FROM TITLES";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt   = conn.createStatement();
             ResultSet rs     = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Title t = new Title(
                        rs.getInt("id"),
                        rs.getString("code"),
                        rs.getString("label")
                );
                list.add(t);
            }

        } catch (SQLException e) {
            System.out.println("Select error: " + e.getMessage());
        }

        return list;
    }

    public void update(int id, String newLabel) {
        String sql = "UPDATE TITLES SET label = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newLabel);
            stmt.setInt(2, id);
            stmt.executeUpdate();
            System.out.println("Title updated, id=" + id);

        } catch (SQLException e) {
            System.out.println("Update error: " + e.getMessage());
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM TITLES WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            System.out.println("Title deleted, id=" + id);

        } catch (SQLException e) {
            System.out.println("Delete error: " + e.getMessage());
        }
    }
}
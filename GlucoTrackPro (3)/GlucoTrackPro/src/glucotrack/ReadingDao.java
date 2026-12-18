package glucotrack;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class ReadingDao {

    public static void add(int userId, Reading r) throws SQLException {
        String sql = "INSERT INTO readings (level, reading_date, reading_time, meal, notes, user_id) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Database.connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, r.getLevel());
            ps.setObject(2, r.getDate());
            ps.setObject(3, r.getTime());
            ps.setString(4, r.getMeal());
            ps.setString(5, r.getNotes());
            ps.setInt(6, userId);
            ps.executeUpdate();
        }
    }

    public static ArrayList<Reading> getAll(int userId) throws SQLException {
        ArrayList<Reading> list = new ArrayList<>();
        String sql = "SELECT * FROM readings WHERE user_id = ? ORDER BY id";
        try (Connection con = Database.connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Reading(rs.getInt("id"), rs.getInt("level"),
                        rs.getObject("reading_date", LocalDate.class),
                        rs.getObject("reading_time", LocalTime.class),
                        rs.getString("meal"), rs.getString("notes")));
            }
        }
        return list;
    }

    public static void update(Reading r) throws SQLException {
        String sql = "UPDATE readings SET level = ?, reading_date = ?, reading_time = ?, meal = ?, notes = ? WHERE id = ?";
        try (Connection con = Database.connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, r.getLevel());
            ps.setObject(2, r.getDate());
            ps.setObject(3, r.getTime());
            ps.setString(4, r.getMeal());
            ps.setString(5, r.getNotes());
            ps.setInt(6, r.getId());
            ps.executeUpdate();
        }
    }

    public static void delete(int id) throws SQLException {
        String sql = "DELETE FROM readings WHERE id = ?";
        try (Connection con = Database.connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}

// Author: Jordan Lu
// Class: CSCI 5448
// Program: IronTrack
// Purpose: handles personal record persistence
// Last Modified: 7/22/2025

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PersonalRecordDAO {
    /* ======= DAO Pattern =======
    each DAO class exposes simple CRUD methods (insert…, update…, getAll…, etc.)
    all JDBC/SQL code lives inside those methods
    callers never see DriverManager, PreparedStatement or SQL strings, just domain objects
    */ 
    private Connection conn;

    public PersonalRecordDAO() {
        conn = DatabaseManager.getInstance().getConnection();
        createTableIfNotExists();
    }

    // make sure personal_records table exists
    private void createTableIfNotExists() {
        try (Statement stmt = conn.createStatement()) {
            // 1) create it fresh if it never existed
            stmt.executeUpdate("""
          create table if not exists personal_records (
            exercise   text primary key,
            maxWeight  real,
            maxReps    integer,
            recordDate text
          );
        """);

            // 2) for older tables missing recordDate, try adding that column
            try {
                stmt.executeUpdate("alter table personal_records add column recordDate text");
            } catch (SQLException e) {
                // 
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // insert a new pr entry
    public void insert(PersonalRecord pr) {
        String sql = "insert into personal_records (exercise, maxWeight, maxReps) values (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pr.getExercise());
            ps.setDouble(2, pr.getMaxWeight());
            ps.setInt(3, pr.getMaxReps());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // update an existing pr entry
    public void update(PersonalRecord pr) {
        String sql = "update personal_records set maxWeight = ?, maxReps = ? where exercise = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, pr.getMaxWeight());
            ps.setInt(2, pr.getMaxReps());
            ps.setString(3, pr.getExercise());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // check if a pr exists for the given exercise
    public boolean exists(String exercise) {
        String sql = "select 1 from personal_records where exercise = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, exercise);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // fetch all pr entries
    public List<PersonalRecord> getAllPersonalRecords() {
    // use a LinkedHashMap to preserve insertion order
    Map<String, PersonalRecord> map = new LinkedHashMap<>();
    String sql = "select exercise, maxWeight, maxReps, recordDate from personal_records";
    try (Statement stmt = conn.createStatement();
         ResultSet rs = stmt.executeQuery(sql)) {
        while (rs.next()) {
            String ex      = rs.getString("exercise");
            double weight  = rs.getDouble("maxWeight");
            int reps       = rs.getInt("maxReps");
            String dateStr = rs.getString("recordDate");
            LocalDate date = dateStr == null 
                             ? LocalDate.now() 
                             : LocalDate.parse(dateStr);

            // build a PR object for this row
            PersonalRecord pr = new PersonalRecord(ex, weight, reps, date);

            // key on lowercase name to collapse casevariants
            String key = ex.toLowerCase();
            PersonalRecord existing = map.get(key);

            // if there’s no existing entry, or this one is strictly
            // overwrite the map entry
            if (existing == null
             || pr.getMaxWeight() > existing.getMaxWeight()
             || (pr.getMaxWeight() == existing.getMaxWeight()
                 && pr.getMaxReps() > existing.getMaxReps())) {
                map.put(key, pr);
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    // return the deduped list
    return new ArrayList<>(map.values());
}

    // remove a pr entry if needed
    public void delete(String exercise) {
        String sql = "delete from personal_records where exercise = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, exercise);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // delete a record
    public void deleteRecord(String exercise) {
        String sql = "delete from personal_records where lower(exercise)=lower(?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, exercise);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    // get exercise names
    public List<String> getAllExerciseNames() {
        List<String> names = new ArrayList<>();
        String sql = "select distinct exercise from workouts";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                names.add(rs.getString(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return names;
    }

}

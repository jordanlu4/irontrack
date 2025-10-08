// Author: Jordan Lu
// Class: CSCI 5448
// Program: IronTrack
// Purpose: DAO for Workout Entries
// Last Modified: 7/22/2025

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class WorkoutDAO {
    // holds the shared database connection
    private Connection conn;
    /* ======= DAO Pattern =======
    each DAO class exposes simple CRUD methods (insert…, update…, getAll…, etc.)
    all JDBC/SQL code lives inside those methods
    callers never see DriverManager, PreparedStatement or SQL strings, just domain objects
    */ 
    // on creation, grab the connection and make sure the table is there
    public WorkoutDAO() {
        conn = DatabaseManager.getInstance().getConnection();
        createTableIfNotExists();
    }

    // create the workouts table if it doesn't already exist
    private void createTableIfNotExists() {
        String sql = """
            create table if not exists workouts (
              id       integer primary key autoincrement,
              exercise text,
              sets     integer,
              reps     integer,
              weight   real,
              date     text
            );
            """;
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            // something went wrong creating the table
            e.printStackTrace();
        }
    }

    // insert a new workout record into the database
    public void insertWorkout(Workout w) {
        String sql = "insert into workouts(exercise, sets, reps, weight, date) values(?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, w.getExercise());
            ps.setInt   (2, w.getSets());
            ps.setInt   (3, w.getReps());
            ps.setDouble(4, w.getWeight());
            ps.setString(5, w.getDate().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            // log any errors during insert
            e.printStackTrace();
        }
    }

    // update an existing workout by its id
    public void updateWorkout(Workout w) {
        String sql = "update workouts set exercise=?, sets=?, reps=?, weight=?, date=? where id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, w.getExercise());
            ps.setInt   (2, w.getSets());
            ps.setInt   (3, w.getReps());
            ps.setDouble(4, w.getWeight());
            ps.setString(5, w.getDate().toString());
            ps.setInt   (6, w.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            // log any errors during update
            e.printStackTrace();
        }
    }

    // delete a workout from the database using its id
    public void deleteWorkout(int id) {
        String sql = "delete from workouts where id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            // log any errors during delete
            e.printStackTrace();
        }
    }

    // get every workout, ordered by date
    public List<Workout> getAllWorkouts() {
        List<Workout> list = new ArrayList<>();
        String sql = "select * from workouts order by date";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int       id  = rs.getInt("id");
                String  ex    = rs.getString("exercise");
                int       s   = rs.getInt("sets");
                int       r   = rs.getInt("reps");
                double    w   = rs.getDouble("weight");
                LocalDate d   = LocalDate.parse(rs.getString("date"));
                list.add(new Workout(id, ex, s, r, w, d));
            }
        } catch (SQLException e) {
            // log any errors during query
            e.printStackTrace();
        }
        return list;
    }

    //fetch workouts whose date is between start and end, inclusive 

    public List<Workout> getWorkoutsByDateRange(LocalDate start, LocalDate end) {
        List<Workout> list = new ArrayList<>();
        String sql = "select * from workouts where date between ? and ? order by date";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, start.toString());
            ps.setString(2, end.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int       id  = rs.getInt("id");
                    String  ex    = rs.getString("exercise");
                    int       s   = rs.getInt("sets");
                    int       r   = rs.getInt("reps");
                    double    w   = rs.getDouble("weight");
                    LocalDate d   = LocalDate.parse(rs.getString("date"));
                    list.add(new Workout(id, ex, s, r, w, d));
                }
            }
        } catch (SQLException e) {
            // log any errors during date‑range query
            e.printStackTrace();
        }
        return list;
    }

     //fetch all distinct exercise names for the autocomplete dropdown 
    public List<String> getAllExerciseNames() {
        List<String> names = new ArrayList<>();
        String sql = "select distinct exercise from workouts order by exercise";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                names.add(rs.getString(1));
            }
        } catch (SQLException e) {
            // log any errors fetching names
            e.printStackTrace();
        }
        return names;
    }

 
    //fetch workouts for a single exercise (case‑insensitive) 
    public List<Workout> getWorkoutsByExercise(String exercise) {
        List<Workout> list = new ArrayList<>();
        String sql = "select * from workouts where lower(exercise)=lower(?) order by date";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, exercise);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int       id  = rs.getInt("id");
                    String  ex    = rs.getString("exercise");
                    int       s   = rs.getInt("sets");
                    int       r   = rs.getInt("reps");
                    double    w   = rs.getDouble("weight");
                    LocalDate d   = LocalDate.parse(rs.getString("date"));
                    list.add(new Workout(id, ex, s, r, w, d));
                }
            }
        } catch (SQLException e) {
            // log any errors in exercise‑specific query
            e.printStackTrace();
        }
        return list;
    }
}

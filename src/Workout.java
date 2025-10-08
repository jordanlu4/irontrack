// Author: Jordan Lu
// Class: CSCI 5448
// Program: IronTrack
// Purpose: Handles Workout numbers to put into DB
// Last Modified: 7/15/2025

import java.time.LocalDate;

public class Workout {

    // workout details
    private int id;
    private String exercise;
    private int sets;
    private int reps;
    private double weight;
    private LocalDate date;

    public Workout(String exercise, int sets, int reps, double weight, LocalDate date) {
        this.exercise = exercise;
        this.sets = sets;
        this.reps = reps;
        this.weight = weight;
        this.date = date;
    }

    // build a workout with all the needed info
    public Workout(int id, String exercise, int sets, int reps, double weight, LocalDate date) {
        this.id = id;
        this.exercise = exercise;
        this.sets = sets;
        this.reps = reps;
        this.weight = weight;
        this.date = date;
    }

    public int getId() {
        return id;
    }

    // calculate workout volume (used for recommendations)
    public double volume() {
        return sets * reps * weight;
    }

    // easy way to print a workout summary
    @Override
    public String toString() {
        return date + " - " + exercise + ": " + sets + "x" + reps + " @ " + weight + " lbs";
    }

    // simple getters
    public String getExercise() {
        return exercise;
    }

    public int getSets() {
        return sets;
    }

    public int getReps() {
        return reps;
    }

    public double getWeight() {
        return weight;
    }

    public LocalDate getDate() {
        return date;
    }
}

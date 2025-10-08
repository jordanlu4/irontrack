// Author: Jordan Lu
// Class: CSCI 5448
// Program: IronTrack
// Purpose: Handles potential PR
// Last Modified: 7/22/2025

import java.time.LocalDate;

public class PersonalRecord {

    // the exercise this record is tracking
    private String exercise;
    private LocalDate recordDate;
    // the best weight and rep count recorded
    private double maxWeight;
    private int maxReps;

    // set up the record with an exercise and its starting pr values
    public PersonalRecord(String exercise, double maxWeight, int maxReps, LocalDate recordDate) {
        this.exercise = exercise;
        this.maxWeight = maxWeight;
        this.maxReps = maxReps;
        this.recordDate = recordDate;
    }

    // check if a new workout beats the current pr
    public boolean isNewPR(Workout w) {
        return w.getExercise().equals(exercise)
                && (w.getWeight() > maxWeight || w.getReps() > maxReps);
    }

    // update the pr values if the workout improves them
    public void updateWithWorkout(Workout w) {
        if (w.getWeight() > maxWeight) {
            maxWeight = w.getWeight();
        }
        if (w.getReps() > maxReps) {
            maxReps = w.getReps();
        }
    }

    public void setRecordDate(LocalDate recordDate) {
        this.recordDate = recordDate;
    }

    // simple getters
    public String getExercise() {
        return exercise;
    }

    public double getMaxWeight() {
        return maxWeight;
    }

    public int getMaxReps() {
        return maxReps;
    }

    public LocalDate getRecordDate() {
        return recordDate;
    }
}

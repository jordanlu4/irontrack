// Author: Jordan Lu
// Class: CSCI 5448
// Program: IronTrack
// Purpose: Trackers PR
// Last Modified: 7/15/2025

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class PRTracker {
    private Map<String, PersonalRecord> recordMap = new HashMap<>();
    private PersonalRecordDAO prDao;

    public PRTracker(PersonalRecordDAO prDao) {
        this.prDao = prDao;
        // load existing pr entries (with dates) into the map
        for (PersonalRecord pr : prDao.getAllPersonalRecords()) {
            recordMap.put(pr.getExercise(), pr);
        }
    }

    // check and update pr for this workout (and persist)
    public void updateWithWorkout(Workout w) {
        String ex = w.getExercise();
        // default recordDate to this workout’s date if no pr exists yet
        PersonalRecord current = recordMap.getOrDefault(
            ex,
            new PersonalRecord(ex, 0, 0, w.getDate())
        );

        if (current.isNewPR(w)) {
            // update weight/reps and bump the pr date
            current.updateWithWorkout(w);
            current.setRecordDate(w.getDate());
            recordMap.put(ex, current);

            // persist change
            if (prDao.exists(ex)) {
                prDao.update(current);
            } else {
                prDao.insert(current);
            }
        }
    }

    // get the pr (with date) or a default one dated today
    public PersonalRecord getRecord(String exercise) {
        return recordMap.getOrDefault(
            exercise,
            new PersonalRecord(exercise, 0, 0, LocalDate.now())
        );
    }
}

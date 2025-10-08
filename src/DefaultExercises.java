// Author: Jordan Lu
// Class: CSCI 5448
// Program: IronTrack
// Purpose: provide the stock list of exercises
// Last Modified: 7/23/2025

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DefaultExercises {

    public static List<String> getDefaultExercises() {
        return List.of(
                "Barbell Bench Press",
                "Dumbell Bench Press",
                "Incline Barbell Bench Press",
                "Incline Dumbell Bench Press",
                "Front Squat",
                "Back Squat",
                "Hack Squat",
                "Dumbell Curl",
                "Barbell Curl",
                "Dumbell Lateral Raises",
                "Pull-Ups",
                "Weighted Pull-Ups",
                "Chest Flys Machine",
                "Chest Flys Cables",
                "Dip"
        );
    }

    private static final Map<String, String> videoLinks = new HashMap<>();

    static {
        videoLinks.put("Barbell Bench Press", "https://youtu.be/SCVCLChPQFY");
        videoLinks.put("Back Squat", "https://youtu.be/aclHkVaku9U");
        videoLinks.put("Deadlift", "https://youtu.be/op9kVnSso6Q");
        videoLinks.put("Overhead Press", "https://youtu.be/2yjwXTZQDDI");
        videoLinks.put("Barbell Row", "https://youtu.be/vT2GjY_Umpw");
    }

    public static String getDemoUrl(String exercise) {
        return videoLinks.get(exercise);
    }

    public static Map<String, String> getAllDemoUrls() {
        return Map.copyOf(videoLinks);
    }

    //article URLs keyed by article title
    private static final Map<String, String> articleLinks = new HashMap<>();

    static {
        articleLinks.put("Nutrition Article",
                "https://pmc.ncbi.nlm.nih.gov/articles/PMC10255595/");
        articleLinks.put("Rest Time Article",
                "https://pubmed.ncbi.nlm.nih.gov/19691365/#:~:text=When%20the%20training%20goal%20is,growth%20hormone%20during%20such%20workouts.");
    }

    public static String getArticleUrl(String title) {
        return articleLinks.get(title);
    }

    public static Map<String, String> getAllArticleUrls() {
        return Map.copyOf(articleLinks);
    }

}

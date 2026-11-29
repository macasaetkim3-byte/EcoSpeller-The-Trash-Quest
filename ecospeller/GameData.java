package ecospeller;

import java.util.ArrayList;

public class GameData {

    // Selected character
    public static int selectedCharacter = 0;

    // Player information
    public static int lives = 3;
    public static int score = 0;

    // Level 1 records
    public static int totalGarbageCollected = 0;
    public static int correctSpellingAnswers = 0;

    // Level 2 records
    public static int correctlySortedGarbage = 0;

    // Stores the names of collected garbage
    public static ArrayList<String> collectedGarbage = new ArrayList<>();

    // Reset all game data for a new game
    public static void resetGame() {

        selectedCharacter = 0;

        lives = 3;
        score = 0;

        totalGarbageCollected = 0;
        correctSpellingAnswers = 0;
        correctlySortedGarbage = 0;

        collectedGarbage.clear();
    }
}
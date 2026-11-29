
package ecospeller;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

public class HighScore {

    // File where the high score will be saved
    private static final String FILE_NAME =
            System.getProperty("user.home") + File.separator
            + "EcoSpellerHighScore.txt";

    // Retrieve the saved high score
    public static int getHighScore() {

        File file = new File(FILE_NAME);

        // Return 0 if no high score file exists yet
        if (!file.exists()) {
            return 0;
        }

        try (Scanner scanner = new Scanner(file)) {

            if (scanner.hasNextInt()) {
                return scanner.nextInt();
            }

        } catch (IOException e) {
            System.out.println("Error reading high score: "
                    + e.getMessage());
        }

        return 0;
    }

    // Save a new high score
    public static void saveHighScore(int score) {

        int currentHighScore = getHighScore();

        // Save only if the new score is higher
        if (score > currentHighScore) {

            try (FileWriter writer = new FileWriter(FILE_NAME)) {

                writer.write(String.valueOf(score));

            } catch (IOException e) {
                System.out.println("Error saving high score: "
                        + e.getMessage());
            }
        }
    }
}
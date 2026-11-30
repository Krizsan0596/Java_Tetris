package hu.krizsan.tetris;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedList;

import javax.swing.JOptionPane;

/**
 * Saves high scores to and loads them from {@code scores.sav} using Java serialization.
 * Displays dialogs when saving fails or a damaged save needs to be replaced.
 */
public class FileManager {
    /** Serialized leaderboard file path. */
    private static final String filename = "scores.sav";

    /**
     * Serializes the leaderboard to {@code filename}, replacing any existing save.
     * Reports write failures in a dialog.
     *
     * @param scores leaderboard entries to save
     */
    public void save(LinkedList<Score> scores) {
        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream(filename))) {
            out.writeObject(scores);
        } catch (Exception e) {
            System.out.println("Error during file write: " + e.getMessage());
            JOptionPane.showMessageDialog(
                    null,
                    "Could not save high scores.\n" + e.getMessage(),
                    "Save Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        System.out.println("Scores saved!");
    }

    /**
     * Loads saved scores, returning an empty list if no save exists.
     * On a read failure, offers to replace the save with an empty leaderboard.
     *
     * @return loaded entries, or an empty list if the save is missing or replacement is accepted
     * @throws ClassCastException if the saved object is not a list of scores and replacement is declined
     * @throws ClassNotFoundException if a saved class cannot be resolved and replacement is declined
     * @throws IOException if reading fails and replacement is declined
     */
    public LinkedList<Score> load() throws ClassCastException, ClassNotFoundException, IOException {
        try (ObjectInputStream in = new ObjectInputStream(
                new FileInputStream(filename))) {
            Object obj = in.readObject();

            if (!(obj instanceof LinkedList<?> list)) {
                throw new ClassCastException();
            }

            LinkedList<Score> scores = new LinkedList<>();

            for (Object item : list) {
                if (!(item instanceof Score score)) {
                    throw new ClassCastException();
                }

                scores.add(score);
            }

            System.out.println("Scores loaded!");
            return scores;
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            if (e instanceof FileNotFoundException && Files.notExists(Path.of(filename))) {
                System.out.println("No saved data found.");
                return new LinkedList<>();
            }

            System.out.println("Error during file read: " + e.getMessage());
            int choice = JOptionPane.showConfirmDialog(
                    null,
                    "Could not load high scores.\n" + e.getMessage()
                            + "\nOverwrite the save with an empty leaderboard?\nExisting scores will be lost.",
                    "Load Error",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (choice == JOptionPane.YES_OPTION) {
                LinkedList<Score> scores = new LinkedList<>();
                save(scores);
                return scores;
            }
            throw e;
        }
    }
}

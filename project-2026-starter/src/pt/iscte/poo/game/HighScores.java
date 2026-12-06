package pt.iscte.poo.game;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class HighScores {

    private static final String FILE_NAME = "highscores.txt";
    private static final int MAX_ENTRIES = 10;


    public static class Entry implements Comparable<Entry> {
        private final String name;
        private final long seconds;
        private final int moves;

        public Entry(String name, long seconds, int moves) {
            this.name = name.replace(";", " ").trim();
            this.seconds = seconds;
            this.moves = moves;
        }

        public long getScore() {
            return seconds + moves;
        }


        @Override
        public int compareTo(Entry other) {
            int c = Long.compare(getScore(), other.getScore());
            return c != 0 ? c : Long.compare(seconds, other.seconds);
        }

        String toFileLine() {
            return name + ";" + seconds + ";" + moves;
        }

        String toDisplay() {
            return String.format("%-15s %5d s %5d mov  (pontos: %d)", name, seconds, moves, getScore());
        }
    }

    private final List<Entry> entries = new ArrayList<>();

    
    public HighScores() {
        load();
    }

    private void load() {
        try (Scanner sc = new Scanner(new File(FILE_NAME))) {
            while (sc.hasNextLine()) {
                String[] p = sc.nextLine().split(";");
                try {
                    entries.add(new Entry(p[0], Long.parseLong(p[1].trim()), Integer.parseInt(p[2].trim())));
                } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                    
                }
            }
        } catch (FileNotFoundException e) {
            // ainda nao ha highscores
        }
        Collections.sort(entries);
    }

    public void add(Entry e) {
        entries.add(e);
        Collections.sort(entries);
        while (entries.size() > MAX_ENTRIES) {
            entries.remove(entries.size() - 1);
        }
    }

    public boolean save() {
        try (PrintWriter out = new PrintWriter(new File(FILE_NAME))) {
            entries.forEach(e -> out.println(e.toFileLine()));
            return true;
        } catch (FileNotFoundException e) {
            System.err.println("Nao foi possivel guardar os highscores: " + e.getMessage());
            return false;
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < entries.size(); i++) {
            sb.append(i + 1).append(". ").append(entries.get(i).toDisplay()).append("\n");
        }
        return sb.toString();
    }
}

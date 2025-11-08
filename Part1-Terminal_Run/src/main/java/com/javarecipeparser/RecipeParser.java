package com.javarecipeparser;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicInteger;
import java.io.File;

public class RecipeParser {
    private ArrayList<Ingredient> ingredientList = new ArrayList<>(); // Λίστα με τα υλικά της συνταγής
    private ArrayList<String> utencilsList = new ArrayList<>(); // Λίστα με τα σκεύη της συνταγής

    // Επιστρέφει iterator για τη λίστα των σκευών.
    public Iterator<String> getUtencilsIterator() {
        return utencilsList.iterator();
    }

    // Επιστρέφει iterator για τη λίστα των υλικών.
    public Iterator<Ingredient> getIngredientIterator() {
        return ingredientList.iterator();
    }

    // Κατασκευαστής που αρχικοποιεί τις λίστες των υλικών και των σκευών.
    public RecipeParser() {
        this.ingredientList = new ArrayList<>();
        this.utencilsList = new ArrayList<>();
    }

    // Αναλύει το αρχείο συνταγής και ενημερώνει τις λίστες υλικών και σκευών καθώς
    // και τον συνολικό χρόνο εκτέλεσης.
    public void parseCookFile(File file, AtomicInteger totalTime) {
        String red = "\033[0;31m";
        String reset = "\033[0m";
        totalTime.set(0); // Αρχικοποίηση του συνολικού χρόνου σε 0
        Scanner scanner = null;
        try {
            scanner = new Scanner(file);
        } catch (FileNotFoundException e) {
            System.out.println(red + "File not found" + file.getAbsolutePath() + reset);
            e.printStackTrace();
        }
        String fileContent = ""; // Περιεχόμενο του αρχείου σε μορφή String
        // Ανάγνωση όλου του περιεχομένου του αρχείου
        while (scanner.hasNextLine()) {
            fileContent = fileContent.concat(scanner.nextLine());
        }
        // Ανάλυση χαρακτήρα προς χαρακτήρα του περιεχομένου
        for (int i = 0; i < fileContent.length(); i++) {
            char c = fileContent.charAt(i);
            if (c == '@') { // Εντοπισμός υλικών
                ingredientList.add(addIngredient(findWord(fileContent, i + 1)));
            } else if (c == '#') { // Εντοπισμός σκευών
                String res = findWord(fileContent, i + 1);
                if (res.charAt(res.length() - 1) == '}') {
                    res = res.substring(0, res.length() - 2);
                }
                utencilsList.add(res);
            } else if (c == '~') { // Εντοπισμός χρόνου εκτέλεσης
                String str = findWord(fileContent, i + 1);
                str = str.substring(1, str.length() - 1); // Αφαίρεση αγκύλων
                String type = str.replaceAll("^[0-9 ]+", "");
                int time = Integer.parseInt(str.replaceAll("\\D+", ""));
                if (type.charAt(0) == 'h') { // Αν ο χρόνος είναι σε ώρες
                    time *= 60;
                }
                totalTime.addAndGet(time);
            }
        }
    }

    private static String findWord(String fileContent, int index) {
        char c = fileContent.charAt(index);
        int startOfWord = index;
        // Loop που τρέχει μέχρι να βρει } που σηματοδοτεί το τέλος ενός special string
        while (c != '}') {
            c = fileContent.charAt(index);
            // Εάν το loop βρει κάποιο άλλον special χαρακτήρα όπως @,#,~ σημαίνει ότι βρήκε
            // ένα άλλο string και άρα πρέπει η function να κάνει return το πρώτο string
            if (c == '@' || c == '#' || c == '~') {
                // Αν γίνει αυτό που περιγράφτηκε πάνω, το string είναι αναγκαστικά μία λέξη
                int endOfString = fileContent.indexOf(' ', startOfWord);
                // Μπορεί όμως να ακολουθείται από κάποια '.'',' και γι' αυτό καλείται η
                // παρακάτω μέθοδος
                return checkStringForPunctuation(fileContent.substring(startOfWord, endOfString));
            }
            index++;
        }
        return fileContent.substring(startOfWord, index);
    }

    private static String checkStringForPunctuation(String str) {
        int i = 1;
        while (i < str.length()) {
            if (!Character.isLetterOrDigit(str.charAt(i)) && !Character.isWhitespace(str.charAt(i))) {
                return str.substring(0, i);
            }
            i++;
        }
        return str;
    }

    // Προσθέτει ένα υλικό στη λίστα των υλικών.
    private static Ingredient addIngredient(String str) {
        String unit;
        double amount;
        String name;
        int i = 0;
        while (i < str.length()) {
            // Έλεγχος για { που σηματοδοτούν οτι τελείωσε το όνομα του προϊόντος
            if (str.charAt(i) == '{') {
                int index = i;
                while (i < str.length()) {
                    // Έλεγχος για αριθμούς
                    if (Character.isDigit(str.charAt(i))) {
                        // Αν βρει αριθμό, κρατάει το όνομα του προϊόντος που είναι απο 0
                        // μέχρι το index
                        name = str.substring(0, index);
                        // str = το υπόλοιπο string (χωρίς το όνομα)
                        str = str.substring(index + 1, str.length() - 1);
                        // Δημιουργία του temp (θα γίνει το ποσό του προϊόντος) που παίρνει το str
                        // και αφαιρεί οτιδήποτε δεν είναι αριθμός ή τελεία
                        String temp = str.replaceAll("[^0-9.]", "");
                        // αν υπαρχει εξτρα "." μεσα στις {} την αγνοει
                        if (temp.charAt(temp.length() - 1) == '.') {
                            temp = temp.substring(0, temp.length() - 2);
                        }
                        amount = Double.parseDouble(temp);
                        // unit παίρνει το str και αφαιρεί όλους τους αριθμούς, '.', '%'
                        unit = str.replaceAll("[0-9.%]", "");
                        return new Ingredient(name, unit.trim(), amount);
                    }
                    i++;
                }
                return new Ingredient(str.substring(0, index), " ", 0);
            }
            i++;
        }
        return new Ingredient(str, " ", 0);
    }
}

package com.javarecipeparser;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SplitLines {
    // Χωρίζει ένα κείμενο σε προτάσεις, παραλείποντας τη διαίρεση μέσα σε αγκύλες
    // {}.
    public static String[] splitExcludingBraces(String text, int numberOfPeople) {
        boolean insideBraces = false; // Μεταβλητή για τον έλεγχο αν βρισκόμαστε μέσα σε αγκύλες
        StringBuilder processedText = new StringBuilder(); // Χρησιμοποιείται για την επεξεργασία του κειμένου
        // Διατρέχει κάθε χαρακτήρα του κειμένου
        for (char c : text.toCharArray()) {
            if (c == '{') {
                insideBraces = true;
            } else if (c == '}') {
                insideBraces = false;
            }
            // Αν είμαστε μέσα σε αγκύλες ή ο χαρακτήρας δεν είναι '.', τον προσθέτουμε
            // αυτούσιο
            if (insideBraces || c != '.') {
                processedText.append(c);
            } else {
                // Αν βρεθεί '.', προσθέτουμε έναν ειδικό δείκτη για διαχωρισμό
                processedText.append("<SPLIT>");
            }
        }
        // Χωρίζουμε το επεξεργασμένο κείμενο στις θέσεις που έχουμε βάλει τον δείκτη
        // "<SPLIT>"
        String[] sentences = processedText.toString().split("<SPLIT>");
        // Αφαιρούμε τυχόν κενά πριν και μετά από κάθε πρόταση
        String regex = "@[\\p{L}\\d]+(?:\\s+[\\p{L}\\d]+)?\\{(\\d*\\.?\\d*)%?\\s*([\\p{L}\\d]*)\\}";

        Pattern pattern = Pattern.compile(regex);
        for (int i = 0; i < sentences.length; i++) {
            sentences[i] = sentences[i].trim();
            Matcher matcher = pattern.matcher(sentences[i]);
            StringBuffer updatedSentence = new StringBuffer();

            while (matcher.find()) {
                double originalValue = Double.parseDouble(matcher.group(1)); // Extract the number
                double newValue = originalValue * numberOfPeople; // Multiply
                String unit = matcher.group(2); // Extract unit

                // removes .0 if it exists
                String formattedValue = (newValue % 1 == 0) ? String.valueOf((int) newValue) : String.valueOf(newValue);

                String replacement;
                if (unit.isEmpty()) {
                    replacement = formattedValue;
                } else {
                    replacement = formattedValue + "% " + unit;
                }
                matcher.appendReplacement(updatedSentence,
                        matcher.group().replace(matcher.group(1) + (unit.isEmpty() ? "" : "% " + unit),
                                replacement));
            }

            matcher.appendTail(updatedSentence);
            sentences[i] = updatedSentence.toString();
        }
        return sentences; // Επιστρέφουμε τον πίνακα με τις προτάσεις
    }
}

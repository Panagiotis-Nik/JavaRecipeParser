package com.javarecipeparser;

public class SplitLines {
    // Χωρίζει ένα κείμενο σε προτάσεις, παραλείποντας τη διαίρεση μέσα σε αγκύλες
    // {}.
    public static String[] splitExcludingBraces(String text) {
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
        for (int i = 0; i < sentences.length; i++) {
            sentences[i] = sentences[i].trim();
        }
        return sentences; // Επιστρέφουμε τον πίνακα με τις προτάσεις
    }
}

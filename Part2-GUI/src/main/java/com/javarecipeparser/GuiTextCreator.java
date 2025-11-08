package com.javarecipeparser;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicInteger;

public class GuiTextCreator {
   // Μέθοδος για τη δημιουργία λίστας αγορών
   public static String shoppingListCreator(File filesArray[], AtomicInteger totalTime, int numberOfPeople,
         int[] selectedIndices) {
      // Δημιουργία πίνακα για τα επιλεγμένα αρχεία
      File[] selectedFiles = new File[selectedIndices.length];
      for (int i = 0; i < selectedIndices.length; i++) {
         selectedFiles[i] = filesArray[selectedIndices[i]];
      }

      String list = "";
      ShoppingList shoppingList = new ShoppingList();
      // Ανάλυση κάθε επιλεγμένου αρχείου για την προσθήκη υλικών στη λίστα αγορών
      for (File file : selectedFiles) {
         RecipeParser parser = new RecipeParser();
         parser.parseCookFile(file, totalTime);
         // Προσθήκη υλικών στη λίστα αγορών
         Iterator<Ingredient> it = parser.getIngredientIterator();
         shoppingList.createShoppingList(it);
      }

      // Καθαρισμός και εκτύπωση των υλικών
      Iterator<Ingredient> shoppingListIterator = shoppingList.getShoppingListIngredientIterator();
      MakeCleanIngredientsList cleanIngredientsList = new MakeCleanIngredientsList();
      cleanIngredientsList.cleanList(shoppingListIterator);
      Iterator<Ingredient> cleanIt = cleanIngredientsList.getCleanIngredientIterator();
      list = printIngredients(cleanIt, numberOfPeople); // Εκτύπωση των υλικών με βάση τον αριθμό των ατόμων

      return list;
   }

   // Μέθοδος για τη δημιουργία της συνταγής
   public static String recipeCreator(File filesArray[], AtomicInteger totalTime, int numberOfPeople, int index) {
      String recipe = "";

      // Δημιουργία και ανάλυση της συνταγής από το αρχείο
      RecipeParser parser = new RecipeParser();
      parser.parseCookFile(filesArray[index], totalTime);
      String execution = "";
      try {
         // Ανάγνωση του περιεχομένου του αρχείου συνταγής
         execution = Files.readString(filesArray[index].toPath());
      } catch (Exception e) {
         e.printStackTrace(); // Εκτύπωση σφάλματος αν δεν μπορέσει να διαβαστεί το αρχείο
      }

      // Δημιουργία τίτλου και συνταγής
      String fileName = filesArray[index].toString();
      fileName = Paths.get(fileName).getFileName().toString();
      fileName = fileName.replace(".cook", ""); // Αφαίρεση της κατάληξης .cook από το όνομα του αρχείου
      recipe += fileName + " recipe:" + "\n" + "\n";
      recipe += recipeMaker(parser, execution, totalTime, numberOfPeople); // Δημιουργία και προσθήκη συνταγής

      return recipe;
   }

   // Μέθοδος για τη δημιουργία της συνταγής με όλα τα στοιχεία
   public static String recipeMaker(RecipeParser parser, String execution, AtomicInteger totalTime, int people) {
      StringBuilder str = new StringBuilder();

      // Δημιουργία και καθαρισμός της λίστας υλικών
      MakeCleanIngredientsList clean = new MakeCleanIngredientsList();
      Iterator<Ingredient> tempIterator = parser.getIngredientIterator();
      clean.cleanList(tempIterator);
      // Εκτύπωση καθαρισμένης λίστας υλικών
      Iterator<Ingredient> cleanIt = clean.getCleanIngredientIterator();
      str.append(printIngredients(cleanIt, people));

      // Δημιουργία και καθαρισμός της λίστας σκευών
      MakeCleanUtencilsList uClean = new MakeCleanUtencilsList();
      Iterator<String> uTempIterator = parser.getUtencilsIterator();
      uClean.cleanList(uTempIterator);
      // Εκτύπωση καθαρισμένης λίστας σκευών
      Iterator<String> utencilsIterator = uClean.getCleanUtencilsIterator();
      while (utencilsIterator.hasNext()) {
         str.append(" - ").append(utencilsIterator.next()).append("\n");
      }

      // Εκτύπωση συνολικού χρόνου εκτέλεσης
      str.append("\nΧρόνος Εκτέλεσης: ").append(totalTime.get()).append(" λεπτά\n\n");

      // Ανάλυση και εκτύπωση των προτάσεων εκτέλεσης
      str.append(parseSentences(execution, people));

      return str.toString();
   }

   // Μέθοδος για την ανάλυση και εκτύπωση των προτάσεων εκτέλεσης
   private static String parseSentences(String text, int numberOfPeople) {
      String[] sentences = SplitLines.splitExcludingBraces(text, numberOfPeople); // Διαχωρισμός του κειμένου σε
                                                                                  // προτάσεις
      StringBuilder result = new StringBuilder();

      for (int i = 0; i < sentences.length; i++) {
         String sentence = sentences[i].trim();
         if (!sentence.isEmpty()) {
            String formattedSentence = (i + 1) + ". " + sentence + "\n"; // Μορφοποίηση της κάθε πρότασης
            result.append(formattedSentence); // Προσθήκη στην τελική έξοδο
            result.append("\n");
         }
      }

      return result.toString(); // Επιστροφή του κειμένου με τις προτάσεις
   }

   // Μέθοδος για την εκτύπωση των υλικών με βάση τον αριθμό των ατόμων
   private static String printIngredients(Iterator<Ingredient> it, int people) {
      StringBuilder output = new StringBuilder();
      while (it.hasNext()) {
         Ingredient temp = it.next();
         if (!(temp.getAmount() == 0)) { // Έλεγχος αν η ποσότητα είναι μηδέν
            output.append(" - ").append(temp.getName()).append(" ");
            // Αν η ποσότητα είναι ακέραιος αριθμός
            if (temp.getAmount() % 1 == 0) {
               output.append((int) temp.getAmount() * people).append(" ").append(temp.getUnit());
            } else { // Διαφορετικά, εκτύπωση με 2 δεκαδικά ψηφία
               output.append(String.format("%.2f %s", temp.getAmount() * people, temp.getUnit()));
            }
            output.append("\n");
         }
      }
      return output.toString(); // Επιστροφή της λίστας υλικών
   }

}

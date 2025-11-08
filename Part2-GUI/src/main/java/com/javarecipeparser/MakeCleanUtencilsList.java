package com.javarecipeparser;

import java.util.ArrayList;
import java.util.Iterator;

// Κλάση για την καθαρισμένη λίστα σκευών
public class MakeCleanUtencilsList implements MakeCleanList<String> {
   private ArrayList<String> cleanUtencilsList = new ArrayList<>();

   // Κατασκευαστής που αρχικοποιεί την καθαρισμένη λίστα σκευών
   public MakeCleanUtencilsList() {
      this.cleanUtencilsList = new ArrayList<>();
   }

   // Μέθοδος για την επιστροφή iterator της καθαρισμένης λίστας σκευών
   public Iterator<String> getCleanUtencilsIterator() {
      return cleanUtencilsList.iterator();
   }

   @Override
   public void cleanList(Iterator<String> it) {
      while (it.hasNext()) { // Επανάληψη για κάθε στοιχείο στη λίστα προς καθαρισμό
         String utencil = it.next(); // Ανάγνωση του τρέχοντος σκεύους
         boolean duplicate = false; // Μεταβλητή για τον έλεγχο διπλότυπων

         // Έλεγχος αν το σκεύος υπάρχει ήδη στην καθαρισμένη λίστα
         Iterator<String> tempIt = getCleanUtencilsIterator();
         while (tempIt.hasNext()) {
            String check = tempIt.next();
            if (utencil.equals(check)) { // Αν το σκεύος υπάρχει ήδη, ενημέρωση της μεταβλητής
               duplicate = true;
               break;
            }
         }

         // Προσθήκη του σκεύους στην καθαρισμένη λίστα αν δεν είναι διπλότυπο
         if (!duplicate) {
            cleanUtencilsList.add(utencil);
         }
      }
   }
}

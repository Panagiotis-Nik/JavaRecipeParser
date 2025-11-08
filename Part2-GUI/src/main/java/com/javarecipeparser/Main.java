package com.javarecipeparser;

import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.SwingUtilities;

public class Main {
   public static void main(String[] args) {
      // Μεταβλητή που αποθηκεύει τον συνολικό χρόνο
      AtomicInteger totalTime = new AtomicInteger(0);

      // Εκκίνηση του γραφικού περιβάλλοντος χρήστη (GUI) στην κύρια νήμα (event
      // dispatch thread)
      SwingUtilities.invokeLater(
            () -> new AppWindow(totalTime).setVisible(true));
   }
}

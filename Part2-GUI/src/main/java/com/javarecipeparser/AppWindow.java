package com.javarecipeparser;

import javax.swing.*;
import java.awt.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import gr.hua.dit.oop2.countdown.Countdown;
import gr.hua.dit.oop2.countdown.CountdownFactory;
import gr.hua.dit.oop2.countdown.Notifier;

public class AppWindow extends JFrame {
   // Μεταβλητές για τη διαχείριση των καρτελών στο γραφικό περιβάλλον
   private JPanel cardPanel;
   private CardLayout cardLayout;
   private String currentPanel;

   // Πίνακας αρχείων που επιλέγει ο χρήστης
   private File[] selectedFiles;

   // Μεταβλητές για τον αριθμό ατόμων και τον χρόνο εκτέλεσης
   private int numberOfPeople = 1;
   private AtomicInteger time;
   private List<String> recipeName = new ArrayList<>();

   public AppWindow(AtomicInteger time) {
      super("Recipe Explainer");
      this.time = time;

      // Διαμόρφωση παραθύρου
      setSize(850, 700);
      setLocationRelativeTo(null);
      setDefaultCloseOperation(EXIT_ON_CLOSE);
      setLayout(null);
      setResizable(false);

      // Ρύθμιση του διαχειριστή διάταξης καρτελών (CardLayout)
      cardLayout = new CardLayout();
      cardPanel = new JPanel(cardLayout);
      cardPanel.setBounds(0, 0, 850, 700);
      add(cardPanel);

      // Προσθήκη της αρχικής οθόνης (Main Menu)
      cardPanel.add(mainMenu(), "MainMenu");
      currentPanel = "MainMenu";
   }

   private JPanel mainMenu() {
      // Δημιουργία του κύριου μενού
      JPanel panel = new JPanel();
      panel.setBounds(0, 0, 850, 700);
      panel.setLayout(null);

      // Μήνυμα καλωσορίσματος
      JLabel welcomeLabel = new JLabel("Welcome to the Hua Cooking App");
      welcomeLabel.setBounds(280, 2, 300, 30);
      welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
      panel.add(welcomeLabel);

      // Οδηγίες για την εισαγωγή συνταγών
      JLabel instructionLabel = new JLabel("Press the button below to add recipes");
      instructionLabel.setBounds(260, 20, 600, 30);
      instructionLabel.setFont(new Font("Arial", Font.BOLD, 16));
      panel.add(instructionLabel);

      // Κουμπί για άνοιγμα αρχείων συνταγών
      JButton button = new JButton("Open files");
      button.setBounds(330, 50, 200, 35);
      button.setFont(new Font("Arial", Font.BOLD, 16));
      JFrame frame = new JFrame("File selector");

      // Λειτουργία κουμπιού επιλογής αρχείων
      button.addActionListener(new ActionListener() {
         @Override
         public void actionPerformed(ActionEvent e) {
            // Εκκαθάριση προηγούμενων επιλογών ώστε να μην υπάρχουν διπλότυπες
            selectedFiles = null;
            recipeName.clear();
            JFileChooser fileChooser = new JFileChooser();

            // Ενεργοποίηση πολλαπλής επιλογής αρχείων
            fileChooser.setMultiSelectionEnabled(true);

            // Φίλτρο αρχείων για να εμφανίζονται μόνο αρχεία τύπου .cook
            FileNameExtensionFilter filter = new FileNameExtensionFilter("Cook Files (*.cook)", "cook");
            fileChooser.setFileFilter(filter);

            // Εμφάνιση του παραθύρου διαλόγου επιλογής αρχείων
            int result = fileChooser.showOpenDialog(frame); // Show open file dialog
            if (result == JFileChooser.APPROVE_OPTION) {
               selectedFiles = fileChooser.getSelectedFiles();
               for (File file : selectedFiles) {
                  String str = file.toString();
                  str.substring(0, str.lastIndexOf(".cook"));
                  recipeName.add(str);
               }
               // Ανανέωση του γραφικού περιβάλλοντος
               removePanel("RecipeList");
               cardPanel.add(recipeList(), "RecipeList");
               cardLayout.show(cardPanel, "RecipeList");
            }
         }
      });

      panel.add(button);

      // Προσθήκη επιλογής για αριθμό ατόμων
      JLabel spinnerLabel = new JLabel("Set number of people:");
      spinnerLabel.setBounds(335, 140, 250, 30);
      spinnerLabel.setFont(new Font("Arial", Font.BOLD, 16));
      panel.add(spinnerLabel);

      JSpinner spinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
      spinner.setBounds(375, 170, 100, 30);
      spinner.addChangeListener(e -> {
         numberOfPeople = (Integer) spinner.getValue();
      });
      panel.add(spinner);

      return panel;
   }

   // Δήλωση του παραθύρου popup
   private JFrame popupFrame = null;

   // Μέθοδος για την εμφάνιση του popup
   public void showPopup(int[] selectedIndices) {
      // Αν υπάρχει ήδη ανοιχτό popup, το κλείνουμε
      if (popupFrame != null) {
         popupFrame.dispose(); // Κλείσιμο του παραθύρου
         popupFrame = null; // Διαγραφή αναφοράς
      }

      // Δημιουργία νέου παραθύρου popup
      popupFrame = new JFrame("Popup");
      popupFrame.setSize(450, 200);
      popupFrame.setLayout(new BorderLayout());
      popupFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
      popupFrame.setLocationRelativeTo(this); // Τοποθέτηση στο κέντρο

      // Προσθήκη ακροατή για το κλείσιμο του παραθύρου
      popupFrame.addWindowListener(new WindowAdapter() {
         @Override
         public void windowClosing(WindowEvent e) {
            popupFrame = null;
         }
      });

      // Προσθήκη ετικέτας με μήνυμα στο πάνω μέρος του παραθύρου
      JLabel label = new JLabel("Choose one of the following: ", JLabel.CENTER);
      popupFrame.add(label, BorderLayout.NORTH);

      // Δημιουργία panel με κουμπιά επιλογών
      JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 10, 10));
      buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

      // Κουμπί "Recipe"
      JButton recipeButton = new JButton("Recipe");
      recipeButton.addActionListener(e -> {
         if (selectedIndices.length > 1) { // Αν έχουν επιλεγεί πολλαπλά αρχεία
            popupFrame.dispose();
            popupFrame = null;
            onlyOneFile(); // Προειδοποίηση ότι επιτρέπεται μόνο ένα αρχείο
         } else {
            popupFrame.dispose();
            popupFrame = null;
            removePanel("Recipe"); // Αφαίρεση προηγούμενου panel "Recipe"
            int index = selectedIndices[0];
            cardPanel.add(recipe(index), "Recipe");
            cardLayout.show(cardPanel, "Recipe");
         }
      });

      // Κουμπί "Shopping List"
      JButton listButton = new JButton("Shopping List");
      listButton.addActionListener(e -> {
         popupFrame.dispose();
         popupFrame = null;
         removePanel("ShoppingList"); // Αφαίρεση προηγούμενου panel "ShoppingList"
         cardPanel.add(shoppingList(selectedIndices), "Shopping List");
         cardLayout.show(cardPanel, "Shopping List");
      });

      // Κουμπί "Execution"
      JButton executionButton = new JButton("Execution");
      executionButton.addActionListener(e -> {
         if (selectedIndices.length > 1) { // Έλεγχος για πολλαπλές επιλογές
            popupFrame.dispose();
            popupFrame = null;
            onlyOneFile(); // Μήνυμα ότι επιτρέπεται μόνο μία επιλογή
         } else {
            int index = selectedIndices[0];
            popupFrame.dispose();
            popupFrame = null;
            removePanel("Execution"); // Αφαίρεση προηγούμενου panel "Execution"
            cardPanel.add(execution(index), "Execution");
            cardLayout.show(cardPanel, "Execution");
         }
      });

      // Προσθήκη κουμπιών στο panel
      buttonPanel.add(recipeButton);
      buttonPanel.add(listButton);
      buttonPanel.add(executionButton);

      // Προσθήκη του panel στο popup
      popupFrame.add(buttonPanel, BorderLayout.CENTER);
      popupFrame.setVisible(true);
   }

   // Μέθοδος για εμφάνιση προειδοποίησης αν επιλεγούν πολλά αρχεία
   private void onlyOneFile() {
      JFrame popupFrame = new JFrame("Popup");
      popupFrame.setSize(400, 200);
      popupFrame.setLayout(new BorderLayout());
      popupFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
      popupFrame.setLocationRelativeTo(this);

      JLabel label = new JLabel("You can only add 1 file for this option", JLabel.CENTER);
      popupFrame.add(label);
      popupFrame.setVisible(true);
   }

   // Μέθοδος για αφαίρεση ενός panel από το cardPanel
   private void removePanel(String panelName) {
      for (Component comp : cardPanel.getComponents()) {
         if (comp.getName() != null && comp.getName().equals(panelName)) {
            cardPanel.remove(comp);
            break;
         }
      }
      cardPanel.revalidate(); // Αναδιάταξη των components
      cardPanel.repaint(); // Επανασχεδίαση του panel
   }

   private JPanel execution(int index) {
      // Δημιουργία πάνελ για την εκτέλεση της συνταγής
      JPanel executionPanel = new JPanel();
      executionPanel.setLayout(null);
      executionPanel.setBounds(0, 0, 850, 700);

      // Περιοχή κειμένου για την εμφάνιση των βημάτων εκτέλεσης
      JTextArea textArea = new JTextArea();
      textArea.setLineWrap(true);
      textArea.setWrapStyleWord(true);
      textArea.setEditable(false);
      textArea.setCaretPosition(0);
      textArea.setFocusable(false);

      // Προσθήκη scroll pane για το text area
      JScrollPane scrollPane = new JScrollPane(textArea);
      scrollPane.setBounds(150, 60, 550, 500);
      executionPanel.add(scrollPane);

      // Ετικέτα για τον χρονομετρητή
      JLabel timerLabel = new JLabel("Timer");
      timerLabel.setBounds(755, 55, 150, 30);
      timerLabel.setFont(new Font("Arial", Font.PLAIN, 16));
      executionPanel.add(timerLabel);

      // Εμφάνιση ενεργού χρονομέτρου
      JLabel activeTimer = new JLabel();
      activeTimer.setBounds(762, 75, 35, 30);
      activeTimer.setFont(new Font("Arial", Font.PLAIN, 16));
      executionPanel.add(activeTimer);

      // Κουμπί για παράκαμψη του χρονομέτρου
      JButton skipTimerButton = new JButton("Skip Timer");
      skipTimerButton.setBounds(710, 110, 130, 30);
      skipTimerButton.setFont(new Font("Arial", Font.PLAIN, 16));
      executionPanel.add(skipTimerButton);

      // Κουμπί για μετάβαση στο επόμενο βήμα
      JButton nextStepButton = new JButton("Next");
      nextStepButton.setBounds(669, 565, 80, 32);
      nextStepButton.setFont(new Font("Arial", Font.BOLD, 12));
      executionPanel.add(nextStepButton);

      // Προσθήκη τίτλου και κουμπιού επιστροφής
      executionPanel.add(header("Execution"));
      executionPanel.add(backButton("RecipeList"));

      // Ανάγνωση περιεχομένου αρχείου
      String fileContent = "";
      try {
         File selectedFile = selectedFiles[index];
         fileContent = Files.readString(selectedFile.toPath());
      } catch (IOException e) {
         System.err.println("Error reading the file: " + e.getMessage());
      } catch (ArrayIndexOutOfBoundsException e) {
         System.err.println("Invalid index");
      }

      // Διαχωρισμός γραμμών του αρχείου
      String[] lines = SplitLines.splitExcludingBraces(fileContent, numberOfPeople);

      // Εκκίνηση νέου thread για την εκτέλεση των βημάτων
      new Thread(() -> {
         int i = 0;
         for (String line : lines) {
            timerLabel.setVisible(false);
            skipTimerButton.setVisible(false);
            CountDownLatch latch = new CountDownLatch(1);

            SwingUtilities.invokeLater(() -> {
               textArea.setText(line);
               textArea.setCaretPosition(0);
            });

            for (ActionListener listener : nextStepButton.getActionListeners()) {
               nextStepButton.removeActionListener(listener);
            }

            // Έλεγχος αν υπάρχει χρόνος αναμονής
            String regex = "~\\{\\s*(\\d+)\\s*%\\s*(seconds|minutes|hours)\\s*\\}";
            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(line);
            if (matcher.find()) {
               timerLabel.setVisible(true);
               skipTimerButton.setVisible(true);

               int initialTimeValue = Integer.parseInt(matcher.group(1));
               String timeUnit = matcher.group(2);

               // Μετατροπή μονάδων χρόνου
               initialTimeValue = switch (timeUnit) {
                  case "minutes" -> (int) Math.ceil(initialTimeValue * 60.0);
                  case "hours" -> (int) Math.ceil(initialTimeValue * 3600.0);
                  default -> initialTimeValue;
               };

               Countdown countdown = CountdownFactory.countdown("Step Timer", initialTimeValue);

               int[] timeValue = { initialTimeValue };
               activeTimer.setText(String.valueOf(timeValue[0]));
               Timer timer = new Timer(1000, e -> {
                  if (timeValue[0] > 0) {
                     timeValue[0]--;
                     activeTimer.setText(String.valueOf(timeValue[0]));
                  } else {
                     ((Timer) e.getSource()).stop();
                  }
               });

               skipTimerButton.addActionListener(t -> {
                  timer.stop();
                  activeTimer.setText("");
                  nextStepButton.setVisible(true);
                  countdown.stop();
                  skipTimerButton.setVisible(false);
                  timerLabel.setVisible(false);
               });

               // Έναρξη του χρονομέτρου
               timer.start();

               // Απόκρυψη του κουμπιού "Next" μέχρι να τελειώσει ο χρόνος
               SwingUtilities.invokeLater(() -> nextStepButton.setVisible(false));

               countdown.addNotifier(new Notifier() {
                  @Override
                  public void finished(Countdown c) {
                     SwingUtilities.invokeLater(() -> nextStepButton.setVisible(true));
                  }
               });
               countdown.start();
            }

            if (i == lines.length - 1) {
               nextStepButton.setText("Finish");
               nextStepButton.addActionListener(e -> {
                  cardLayout.show(cardPanel, "RecipeList");
                  currentPanel = "RecipeList";
               });
            } else {
               nextStepButton.addActionListener(e -> latch.countDown());
            }

            try {
               latch.await(); // Αναμονή για το πάτημα του κουμπιού
            } catch (InterruptedException ex) {
               Thread.currentThread().interrupt();
               break;
            }
            i++;
         }
      }).start();

      return executionPanel;
   }

   // Μέθοδος για την εμφάνιση της λίστας αγορών
   private JPanel shoppingList(int[] selectedIndices) {
      // Δημιουργία του κειμένου για τη λίστα αγορών
      String text = GuiTextCreator.shoppingListCreator(selectedFiles, time, numberOfPeople, selectedIndices);

      // Δημιουργία του πάνελ για τη λίστα
      JPanel listPanel = new JPanel();
      listPanel.setLayout(null);
      listPanel.setBounds(0, 0, 850, 700); // Ορισμός του μεγέθους του πάνελ

      // Δημιουργία και ρύθμιση του JTextArea για την εμφάνιση του κειμένου
      JTextArea textArea = new JTextArea();
      textArea.setLineWrap(true); // Ενεργοποίηση της μεταφοράς γραμμής
      textArea.setWrapStyleWord(true); // Μεταφορά γραμμής κατά λέξη
      textArea.setEditable(false); // Μη επεξεργάσιμο
      textArea.setText(text); // Ορισμός του κειμένου
      textArea.setCaretPosition(0); // Θέση του κέρσορα στην αρχή
      textArea.setFocusable(false); // Μη εστίαση στο JTextArea

      // Δημιουργία του JScrollPane για κύλιση του κειμένου
      JScrollPane scrollPane = new JScrollPane(textArea);
      scrollPane.setBounds(55, 60, 750, 550); // Ορισμός του μεγέθους του JScrollPane

      // Προσθήκη του header, JScrollPane και κουμπιού επιστροφής στο πάνελ
      listPanel.add(header("Shopping List"));
      listPanel.add(scrollPane);
      listPanel.add(backButton("RecipeList"));
      return listPanel;
   }

   // Μέθοδος για την εμφάνιση της λίστας συνταγών
   private JPanel recipeList() {
      // Δημιουργία του πάνελ για τη λίστα συνταγών
      JPanel panel = new JPanel();
      panel.setLayout(null);
      panel.setBounds(0, 0, 850, 700);

      // Προσθήκη του header
      panel.add(header("Recipe List"));

      // Δημιουργία κουμπιού "Confirm"
      JButton confirmButton = new JButton("Confirm");
      confirmButton.setBounds(669, 45, 100, 32);
      confirmButton.setFont(new Font("Arial", Font.BOLD, 12));
      panel.add(confirmButton);

      // Δημιουργία πίνακα με τις συνταγές από τα ονόματα των αρχείων
      String[] recipes = new String[recipeName.size()];
      for (int i = 0; i < recipeName.size(); i++) {
         String fileName = Paths.get(recipeName.get(i)).getFileName().toString();
         recipes[i] = fileName.replace(".cook", ""); // Αφαίρεση της κατάληξης .cook
      }

      // Αν η λίστα έχει περισσότερες από μία συνταγές, προσθέτουμε οδηγίες για
      // πολλαπλή επιλογή
      if (recipes.length > 1) {
         JLabel instructionLabel = new JLabel("To add more than one recipe hold down the Ctrl key", JLabel.CENTER);
         instructionLabel.setFont(new Font("Arial", Font.PLAIN, 16));
         instructionLabel.setBounds(225, 550, 420, 20); // Θέση κάτω από τη λίστα
         panel.add(instructionLabel);

         JLabel noteLabel = new JLabel("Only works with Shopping List", JLabel.CENTER);
         noteLabel.setFont(new Font("Arial", Font.PLAIN, 12));
         noteLabel.setBounds(215, 570, 440, 20); // Θέση κάτω από την πρώτη ετικέτα
         panel.add(noteLabel);
      }

      // Δημιουργία JList για την εμφάνιση των συνταγών
      JList<String> recipeList = new JList<>(recipes);
      recipeList.setFont(new Font("Arial", Font.PLAIN, 14));
      recipeList.setBounds(235, 40, 400, 500);
      panel.add(recipeList);

      // Ανίχνευση διπλού κλικ για εμφάνιση αναδυόμενου παραθύρου για την επιλεγμένη
      // συνταγή
      recipeList.addMouseListener(new MouseAdapter() {
         @Override
         public void mouseClicked(MouseEvent e) {
            if (e.getClickCount() == 2) { // Ανίχνευση διπλού κλικ
               int index = recipeList.locationToIndex(e.getPoint());
               if (index >= 0) {
                  showPopup(new int[] { index }); // Εμφάνιση αναδυόμενου παραθύρου
               }
            }
         }
      });

      // Ανίχνευση του πλήκτρου Enter για την επιλογή συνταγής
      recipeList.addKeyListener(new KeyAdapter() {
         @Override
         public void keyPressed(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_ENTER) { // Πατώντας Enter
               int[] selectedIndices = recipeList.getSelectedIndices();
               if (selectedIndices.length > 0) {
                  showPopup(selectedIndices);
               }
            }
         }
      });

      // Αντίδραση στο κουμπί "Confirm"
      confirmButton.addActionListener(e -> {
         int[] selectedIndices = recipeList.getSelectedIndices();
         if (selectedIndices.length > 0) {
            showPopup(selectedIndices);
         }
      });

      // Προσθήκη κουμπιού επιστροφής στο κύριο μενού
      panel.add(backButton("MainMenu"));
      return panel;
   }

   // Μέθοδος για την εμφάνιση μιας συνταγής
   private JPanel recipe(int index) {
      // Δημιουργία του κειμένου της συνταγής
      String text = GuiTextCreator.recipeCreator(selectedFiles, time, numberOfPeople, index);

      // Δημιουργία του πάνελ για τη συνταγή
      JPanel recipePanel = new JPanel();
      recipePanel.setLayout(null);
      recipePanel.setBounds(0, 0, 850, 700);

      // Δημιουργία JTextArea για την εμφάνιση της συνταγής
      JTextArea textArea = new JTextArea();
      textArea.setLineWrap(true);
      textArea.setWrapStyleWord(true);
      textArea.setEditable(false);
      textArea.setText(text);
      textArea.setFocusable(false);
      textArea.setCaretPosition(0); // Θέση του κέρσορα στην αρχή

      // Δημιουργία του JScrollPane για κύλιση της συνταγής
      JScrollPane scrollPane = new JScrollPane(textArea);
      scrollPane.setBounds(60, 60, 750, 550);

      // Προσθήκη του header, JScrollPane και κουμπιού επιστροφής στο πάνελ
      recipePanel.add(header("Breakdown"));
      recipePanel.add(scrollPane);
      recipePanel.add(backButton("RecipeList"));
      return recipePanel;
   }

   // Μέθοδος για τη δημιουργία κουμπιού επιστροφής
   private JButton backButton(String previousPanel) {
      JButton backButton = new JButton("BACK");
      backButton.setBounds(10, 615, 100, 40);
      backButton.setFont(new Font("Arial", Font.BOLD, 16));
      backButton.addActionListener(e -> {
         cardLayout.show(cardPanel, previousPanel); // Εμφάνιση του προηγούμενου πάνελ
         currentPanel = previousPanel; // Ενημέρωση του τρέχοντος πάνελ
      });

      return backButton;
   }

   // Μέθοδος για τη δημιουργία του header
   private JLabel header(String content) {
      JLabel header = new JLabel(content, SwingConstants.CENTER);
      header.setFont(new Font("Arial", Font.BOLD, 24));

      // Εξασφάλιση ότι το header έχει αρκετό πλάτος για μικρές λέξεις
      int minWidth = 150; // Ρύθμιση βάσει των δοκιμών
      Dimension size = header.getPreferredSize();
      int width = Math.max(size.width, minWidth); // Αποφυγή συντομεύσεων

      header.setBounds((850 - width) / 2, 5, width, size.height);
      return header;
   }
}
package com.logicore.ui;

import java.io.PrintStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Είσοδος από το terminal, σε ένα σημείο για όλη την εφαρμογή.
 * Αντικαθιστά τα readInteger / readString / readBoolean της Receipt, τη selectPalletType
 * της Pallet και την ask του CustomerDemo. Ένας Scanner για όλη την εκτέλεση,
 * που δεν κλείνει το System.in.
 */
public class ConsoleInput {

    /** Μορφή ημερομηνίας στις οθόνες. */
    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Τέλος εισόδου (π.χ. Ctrl+D ή τέλος αρχείου στα tests): η εφαρμογή τερματίζει ομαλά. */
    public static class EndOfInputException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        public EndOfInputException() {
            super("Τέλος εισόδου");
        }
    }

    private final Scanner in;
    private final PrintStream out;

    public ConsoleInput(Scanner in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    /** Μία γραμμή, χωρίς κενά στα άκρα. Μπορεί να είναι κενή. */
    public String line(String prompt) {
        out.print(prompt);
        out.flush();
        try {
            return in.nextLine().trim();
        } catch (NoSuchElementException e) {
            throw new EndOfInputException();
        }
    }

    /** Υποχρεωτικό κείμενο: ξαναρωτά μέχρι να δοθεί κάτι. */
    public String text(String prompt) {
        while (true) {
            String s = line(prompt);
            if (!s.isEmpty()) {
                return s;
            }
            out.println("  Το πεδίο είναι υποχρεωτικό.");
        }
    }

    /** Ακέραιος από min έως max. */
    public int integer(String prompt, int min, int max) {
        while (true) {
            String s = line(prompt);
            try {
                int v = Integer.parseInt(s);
                if (v >= min && v <= max) {
                    return v;
                }
            } catch (NumberFormatException e) {
                // συνεχίζει στο μήνυμα παρακάτω
            }
            out.println("  Δώστε αριθμό από " + min + " έως " + max + ".");
        }
    }

    /** Δεκαδικός μεγαλύτερος από 0. Δέχεται και κόμμα. */
    public double positiveDecimal(String prompt) {
        while (true) {
            String s = line(prompt).replace(',', '.');
            try {
                double v = Double.parseDouble(s);
                if (v > 0) {
                    return v;
                }
            } catch (NumberFormatException e) {
                // συνεχίζει στο μήνυμα παρακάτω
            }
            out.println("  Δώστε αριθμό μεγαλύτερο από 0.");
        }
    }

    /** Ναι / Όχι. Δέχεται ν, ναι, y, yes και ο, οχι, όχι, n, no. */
    public boolean yesNo(String prompt) {
        while (true) {
            String s = line(prompt + " (ν/ο): ").toLowerCase();
            if (s.equals("ν") || s.equals("ναι") || s.equals("y") || s.equals("yes")) {
                return true;
            }
            if (s.equals("ο") || s.equals("οχι") || s.equals("όχι") || s.equals("n") || s.equals("no")) {
                return false;
            }
            out.println("  Απαντήστε ν ή ο.");
        }
    }

    /** Ημερομηνία dd/MM/yyyy. Κενό = σήμερα. */
    public LocalDate date(String prompt) {
        while (true) {
            String s = line(prompt + " (ηη/μμ/εεεε, Enter = σήμερα): ");
            if (s.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(s, DATE);
            } catch (DateTimeParseException e) {
                out.println("  Μη έγκυρη ημερομηνία.");
            }
        }
    }

    /** Επιλογή τιμής enum από αριθμημένη λίστα. Οι ετικέτες δίνονται με τη σειρά των τιμών. */
    public <E extends Enum<E>> E choose(String title, E[] values, String[] labels) {
        out.println(title);
        for (int i = 0; i < values.length; i++) {
            out.println("  " + (i + 1) + ". " + labels[i]);
        }
        return values[integer("Επιλογή: ", 1, values.length) - 1];
    }
}

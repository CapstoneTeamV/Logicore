package com.logicore;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.logicore.service.DemoData;
import com.logicore.ui.ConsoleApp;
import com.logicore.ui.ConsoleInput;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import org.junit.jupiter.api.Test;

/** Τρέχει την εφαρμογή του terminal με έτοιμη είσοδο, όπως θα την έγραφε ο χρήστης. */
class MainTest {

    private String run(String typed) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        ConsoleInput input = new ConsoleInput(new Scanner(typed), out);
        new ConsoleApp(DemoData.create(), input, out).run();
        return bytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    void wrongPasswordIsRejectedAndEmptyUsernameExits() {
        String output = run("clerk\nlathos\n\n");
        assertTrue(output.contains("Λάθος όνομα χρήστη ή κωδικός"));
        assertTrue(output.contains("Αντίο."));
    }

    @Test
    void clerkAnnouncesAndWarehouseReceives() {
        String typed = String.join("\n",
                "clerk", "1234",
                "2",                            // κύριο μενού: Παραλαβές
                "2", "1001", "2",               // Αναγγελία παραλαβής για τον πελάτη 1001: 2 παλέτες
                "0", "0",                       // πίσω, αποσύνδεση
                "warehouse", "1234",
                "2",                            // κύριο μενού: Παραλαβές
                "2", "RCT-0001", "2",           // Παραλαβή παλετών: 2 παλέτες
                "1", "ο", "ο",                  // Standard, όχι ADR, όχι εύθραυστο
                "2", "ν", "ο",                  // Half, ADR
                "0", "0", "");
        String output = run(typed);
        assertTrue(output.contains("Καταχωρίστηκε η αναγγελία RCT-0001"));
        assertTrue(output.contains("Παραλήφθηκαν 2 παλέτες"));
        assertTrue(output.contains("θέση ST-001"));
        assertTrue(output.contains("θέση AD-001"));
    }

    @Test
    void clerkSeesNoUsersMenuAndCustomerGetsNumericCode() {
        String typed = String.join("\n",
                "clerk", "1234",
                "1", "2",                       // Πελάτες → Νέος πελάτης
                "Νέος Πελάτης ΑΕ", "094000003", "", "",
                "0", "0", "");
        String output = run(typed);
        assertTrue(output.contains("Καταχωρίστηκε ο πελάτης με κωδικό 1003"));
        assertFalse(output.contains("Χρήστες"));
    }

    @Test
    void endOfInputEndsTheProgram() {
        assertTrue(run("clerk\n1234\n").contains("Αντίο."));
    }
}

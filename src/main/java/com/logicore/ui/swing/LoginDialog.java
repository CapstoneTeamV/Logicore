package com.logicore.ui.swing;

import com.logicore.model.User;
import com.logicore.service.AuthService;
import com.logicore.service.BusinessRuleException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/** Οθόνη σύνδεσης. Καμία άλλη οθόνη δεν ανοίγει χωρίς σύνδεση (Π1.2). */
public class LoginDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final transient AuthService auth;
    private final JTextField username = new JTextField(18);
    private final JPasswordField password = new JPasswordField(18);
    private final JLabel error = new JLabel(" ");
    private transient User user;

    public LoginDialog(AuthService auth) {
        super((java.awt.Frame) null, "LogiCore - Σύνδεση", true);
        this.auth = auth;
        JLabel logo = new JLabel("LogiCore 3PL", SwingConstants.CENTER);
        logo.setFont(logo.getFont().deriveFont(Font.BOLD, 22f));
        error.setForeground(new Color(0xB00020));

        JButton ok = new JButton("Σύνδεση");
        ok.addActionListener(e -> tryLogin());
        JButton exit = new JButton("Έξοδος");
        exit.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(ok);

        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(16, 20, 12, 20));
        content.add(logo, BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout());
        center.add(Gui.form("Όνομα χρήστη:", username, "Κωδικός:", password), BorderLayout.CENTER);
        center.add(error, BorderLayout.SOUTH);
        content.add(center, BorderLayout.CENTER);
        content.add(Gui.buttons(ok, exit), BorderLayout.SOUTH);
        setContentPane(content);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void tryLogin() {
        try {
            user = auth.login(username.getText(), new String(password.getPassword()));
            dispose();
        } catch (BusinessRuleException e) {
            error.setText(e.getMessage());
            password.setText("");
        }
    }

    /** Δείχνει την οθόνη και επιστρέφει τον χρήστη που συνδέθηκε, ή null αν πάτησε Έξοδος. */
    public User showDialog() {
        user = null;
        setVisible(true);
        return user;
    }

    /** Για τα screenshots: συμπληρώνει τα πεδία. */
    public void fill(String name, String pass, String message) {
        username.setText(name);
        password.setText(pass);
        error.setText(message);
    }
}

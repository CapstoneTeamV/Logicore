package com.logicore.ui.swing;

import com.logicore.model.User;
import com.logicore.service.AuthService;
import com.logicore.service.BusinessRuleException;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/** Οθόνη σύνδεσης: μπλε φόντο, logo στο κέντρο και πεδία σε σχήμα pill. Καμία οθόνη χωρίς σύνδεση (Π1.2). */
public class LoginDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final transient AuthService auth;
    private final JTextField username = PillField.text("Όνομα χρήστη");
    private final JPasswordField password = PillField.password("Κωδικός");
    private final JLabel error = new JLabel(" ", SwingConstants.CENTER);
    private transient User user;

    public LoginDialog(AuthService auth) {
        super((java.awt.Frame) null, "LogiCore - Σύνδεση", true);
        this.auth = auth;

        JLabel title = new JLabel("Σύνδεση χρήστη", SwingConstants.CENTER);
        title.setFont(Theme.font(Font.BOLD, 26));
        title.setForeground(Theme.WHITE);
        error.setFont(Theme.font(Font.BOLD, 14));
        error.setForeground(new Color(0xFFD7D7));

        JButton ok = Theme.accentButton("Σύνδεση");
        ok.setFont(Theme.font(Font.BOLD, 17));
        ok.addActionListener(e -> tryLogin());
        JButton exit = Theme.lightButton("Έξοδος");
        exit.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(ok);

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(Theme.PRIMARY);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 0, 6, 0);
        add(content, new JLabel(Theme.logo(340, true)), c, 0);
        c.insets = new Insets(28, 0, 14, 0);
        add(content, title, c, 1);
        c.insets = new Insets(8, 0, 8, 0);
        username.setPreferredSize(new Dimension(460, 54));
        password.setPreferredSize(new Dimension(460, 54));
        add(content, username, c, 2);
        add(content, password, c, 3);
        add(content, error, c, 4);
        JPanel buttons = Gui.buttons(ok, exit);
        ((java.awt.FlowLayout) buttons.getLayout()).setAlignment(java.awt.FlowLayout.CENTER);
        add(content, buttons, c, 5);
        setContentPane(content);
        setSize(900, 620);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private static void add(JPanel p, Component comp, GridBagConstraints c, int row) {
        c.gridy = row;
        p.add(comp, c);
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

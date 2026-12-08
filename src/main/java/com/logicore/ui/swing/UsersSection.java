package com.logicore.ui.swing;

import com.logicore.model.User;
import com.logicore.service.BusinessRuleException;
import com.logicore.service.Services;
import java.awt.BorderLayout;
import javax.swing.JComboBox;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;

/** Οθόνη Χρήστες (μόνο Admin, Π1.4): νέος χρήστης και ενεργοποίηση / απενεργοποίηση (Π1.5). */
public class UsersSection extends Section {

    private static final long serialVersionUID = 1L;

    private final ListTableModel<User> users = new ListTableModel<>(
            new String[] {"Όνομα χρήστη", "Ονοματεπώνυμο", "Ρόλος", "Ενεργός"},
            u -> new Object[] {u.getUsername(), u.getFullName(), u.getRole().getLabel(), Gui.yesNo(u.isActive())});
    private final JTable table = new JTable(users);

    public UsersSection(Services services, User user) {
        super(services, user, "Χρήστες");
        add(Gui.table(table), BorderLayout.CENTER);
        actions(
                button("Νέος χρήστης", this::newUser, User.Role.ADMIN),
                button("Ενεργοποίηση / απενεργοποίηση", this::toggle, User.Role.ADMIN));
    }

    @Override
    public void refresh() {
        users.setRows(services.store().getUsers());
    }

    private void newUser() {
        UserForm f = new UserForm();
        if (Gui.ask(this, "Νέος χρήστης", f)) {
            services.masterData().addUser(user, f.username.getText(), f.fullName.getText(),
                    new String(f.password.getPassword()), (User.Role) f.role.getSelectedItem());
        }
    }

    /** Φόρμα νέου χρήστη με ρόλο (Τ23). */
    public static class UserForm extends javax.swing.JPanel {
        private static final long serialVersionUID = 1L;
        final JTextField username = new JTextField(15);
        final JTextField fullName = new JTextField(25);
        final JPasswordField password = new JPasswordField(15);
        final JComboBox<User.Role> role = new JComboBox<>(User.Role.values());

        public UserForm() {
            super(new BorderLayout());
            setOpaque(false);
            add(Gui.form("Όνομα χρήστη:", username, "Ονοματεπώνυμο:", fullName, "Κωδικός:", password, "Ρόλος:", role));
        }

        /** Για τα mockups. */
        public void fill(String u, String name, String pass, int roleIndex) {
            username.setText(u);
            fullName.setText(name);
            password.setText(pass);
            role.setSelectedIndex(roleIndex);
        }
    }

    private void toggle() {
        User target = users.getRow(table.getSelectedRow());
        if (target == null) {
            throw new BusinessRuleException("Επιλέξτε χρήστη από τον πίνακα");
        }
        services.masterData().setUserActive(user, target, !target.isActive());
    }
}

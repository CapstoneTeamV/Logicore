package com.logicore.ui.swing;

import com.logicore.model.User;
import com.logicore.service.Services;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.ButtonGroup;
import javax.swing.WindowConstants;

/**
 * Κεντρικό παράθυρο: αριστερά το κύριο μενού (οι ίδιες ενότητες με την κονσόλα),
 * δεξιά η οθόνη της ενότητας. Κάθε ρόλος βλέπει μόνο τις ενότητες που τον αφορούν (Τ23).
 */
public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final List<Section> sections = new ArrayList<>();
    private final List<JToggleButton> navButtons = new ArrayList<>();

    public MainFrame(Services services, User user, Runnable onLogout) {
        super("LogiCore 3PL");
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        addSection(new CustomersSection(services, user), "Πελάτες");
        addSection(new ReceiptsSection(services, user), "Παραλαβές");
        addSection(new OrdersSection(services, user), "Παραγγελίες");
        addSection(new WarehouseSection(services, user), "Αποθήκη");
        addSection(new TrucksSection(services, user), "Φορτηγά");
        if (user.hasRole(User.Role.ADMIN)) {
            addSection(new UsersSection(services, user), "Χρήστες");
        }

        JPanel nav = new JPanel(new GridLayout(0, 1, 0, 6));
        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < sections.size(); i++) {
            JToggleButton b = navButtons.get(i);
            group.add(b);
            nav.add(b);
        }
        JButton logout = new JButton("Αποσύνδεση");
        logout.addActionListener(e -> {
            dispose();
            onLogout.run();
        });
        nav.add(logout);
        JPanel navWrap = new JPanel(new BorderLayout());
        navWrap.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 0));
        navWrap.add(nav, BorderLayout.NORTH);
        navWrap.setPreferredSize(new Dimension(190, 0));

        JLabel who = new JLabel("Χρήστης: " + user.getFullName() + " (" + user.getRole().getLabel() + ")");
        who.setBorder(BorderFactory.createEmptyBorder(8, 12, 0, 12));

        JPanel root = new JPanel(new BorderLayout());
        root.add(who, BorderLayout.NORTH);
        root.add(navWrap, BorderLayout.WEST);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);
        setSize(1180, 720);
        setLocationRelativeTo(null);
        show(0);
    }

    private void addSection(Section s, String title) {
        int index = sections.size();
        sections.add(s);
        content.add(s, title);
        JToggleButton b = new JToggleButton(title);
        b.addActionListener(e -> show(index));
        navButtons.add(b);
    }

    /** Ανοίγει την ενότητα με αυτή τη σειρά και ανανεώνει τα δεδομένα της. */
    public final void show(int index) {
        Section s = sections.get(index);
        s.refresh();
        navButtons.get(index).setSelected(true);
        cards.show(content, navButtons.get(index).getText());
    }

    /** Η οθόνη μιας ενότητας (για τα screenshots και τα tests). */
    public Section section(int index) {
        return sections.get(index);
    }
}

package com.logicore.ui.swing;

import com.logicore.model.User;
import com.logicore.service.Services;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

/**
 * Κεντρικό παράθυρο: μπλε μπάρα με το logo και «Καλώς ήρθες», λευκή ζώνη με τις ενότητες
 * του κύριου μενού (οι ίδιες με την κονσόλα) και από κάτω η οθόνη της ενότητας.
 * Κάθε ρόλος βλέπει μόνο τις ενότητες που τον αφορούν (Τ23).
 */
public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final List<Section> sections = new ArrayList<>();
    private final List<JButton> navButtons = new ArrayList<>();

    public MainFrame(Services services, User user, Runnable onLogout) {
        super(services.store().isPersistent() ? "LogiCore 3PL" : "LogiCore 3PL · δεδομένα στη μνήμη (χωρίς βάση)");
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        addSection(new CustomersSection(services, user), "Πελάτες");
        addSection(new ReceiptsSection(services, user), "Παραλαβές");
        addSection(new OrdersSection(services, user), "Παραγγελίες");
        addSection(new WarehouseSection(services, user), "Αποθήκη");
        addSection(new TrucksSection(services, user), "Φορτηγά");
        if (user.hasRole(User.Role.ADMIN)) {
            addSection(new UsersSection(services, user), "Χρήστες");
        }

        // μπλε μπάρα: logo αριστερά, χρήστης και έξοδος δεξιά
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Theme.PRIMARY);
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 22));
        topBar.add(new JLabel(Theme.logo(150, false)), BorderLayout.WEST);
        JLabel welcome = new JLabel("Καλώς ήρθες, " + user.getFullName() + "  ·  " + user.getRole().getLabel());
        welcome.setFont(Theme.font(Font.BOLD, 16));
        welcome.setForeground(Theme.WHITE);
        JButton exit = Theme.lightButton("Έξοδος");
        exit.addActionListener(e -> {
            dispose();
            onLogout.run();
        });
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 4));
        right.setOpaque(false);
        right.add(welcome);
        right.add(exit);
        topBar.add(right, BorderLayout.EAST);

        // λευκή ζώνη με τις ενότητες σε pills
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        nav.setBackground(Theme.WHITE);
        nav.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));
        for (JButton b : navButtons) {
            nav.add(b);
        }

        JPanel north = new JPanel(new BorderLayout());
        north.add(topBar, BorderLayout.NORTH);
        north.add(nav, BorderLayout.SOUTH);

        content.setBackground(Theme.PRIMARY);
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.PRIMARY);
        root.add(north, BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);
        setSize(1280, 800);
        setLocationRelativeTo(null);
        show(0);
    }

    private void addSection(Section s, String title) {
        int index = sections.size();
        sections.add(s);
        content.add(s, title);
        JButton b = new JButton(title);
        b.setFont(Theme.font(Font.BOLD, 16));
        b.addActionListener(e -> show(index));
        navButtons.add(b);
    }

    /** Ανοίγει την ενότητα με αυτή τη σειρά και ανανεώνει τα δεδομένα της. */
    public final void show(int index) {
        sections.get(index).refresh();
        for (int i = 0; i < navButtons.size(); i++) {
            JButton b = navButtons.get(i);
            boolean active = i == index;
            b.setBackground(active ? Theme.PRIMARY : Theme.WHITE);   // η ενεργή ενότητα γεμάτη μπλε
            b.setForeground(active ? Theme.WHITE : Theme.PRIMARY);
        }
        cards.show(content, navButtons.get(index).getText());
    }

    /** Η οθόνη μιας ενότητας (για τα screenshots και τα tests). */
    public Section section(int index) {
        return sections.get(index);
    }
}

package view;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatDarkLaf;
import dao.*;
import model.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.print.*;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public class MainFrame extends JFrame {
    private Utilisateur currentUser;
    private MedicamentDAO medDAO = new MedicamentDAO();
    private ClientDAO clientDAO = new ClientDAO();
    private FournisseurDAO fournDAO = new FournisseurDAO();
    private VenteApproDAO vaDAO = new VenteApproDAO();
    private UtilisateurDAO userDAO = new UtilisateurDAO();

    private static final Color ACCENT_EMERALD = new Color(16, 185, 129);
    private static final Color ACCENT_CYAN    = new Color(6, 182, 212);
    private static final Color ACCENT_VIOLET  = new Color(139, 92, 246);
    private static final Color ACCENT_ROSE    = new Color(244, 63, 94);
    private static final Color ACCENT_AMBER   = new Color(245, 158, 11);

    private static final Color BG_CANVAS    = new Color(9, 13, 22);
    private static final Color BG_SURFACE   = new Color(17, 24, 39);
    private static final Color BG_ELEVATED  = new Color(24, 33, 52);
    private static final Color BORDER_GLOW  = new Color(45, 62, 92);
    private static final Color TEXT_MAIN    = new Color(248, 250, 252);
    private static final Color TEXT_SUB     = new Color(148, 163, 184);

    private CardLayout cardLayout = new CardLayout();
    private JPanel mainContentPanel = new JPanel(cardLayout);
    private JPanel headerPanel = new JPanel(new BorderLayout());
    private JLabel lblHeaderDate = new JLabel();
    private JLabel lblAlertBanner = new JLabel("Système opérationnel — Aucun incident critique");

    private List<NavItemButton> navButtons = new ArrayList<>();
    private NavItemButton btnNavStock;

    private JLabel lblNbMeds = new JLabel("0"), lblNbClients = new JLabel("0"),
            lblRecetteJour = new JLabel("0.00 DH"), lblNbVentes = new JLabel("0"), lblCA = new JLabel("0.00 DH");
    private DefaultTableModel modelStockFaible = new NonEditableModel(new String[]{"ID", "Médicament", "Stock", "Seuil", "Statut"});
    private DefaultTableModel modelPeremption = new NonEditableModel(new String[]{"Médicament", "Expiration", "Reste", "État"});
    private AuroraStockChart stockChartPanel = new AuroraStockChart();
    private TopVentesChartPanel topVentesChartPanel = new TopVentesChartPanel();

    private DefaultTableModel modelMeds = new NonEditableModel(new String[]{"ID", "Code-Barres", "Nom", "Description", "Prix (DH)", "Stock", "Seuil", "Expiration"});
    private JTable tableMeds = createStyledTable(modelMeds);
    private JTextField txtMedCode = new JTextField(), txtMedNom = new JTextField(), txtMedDesc = new JTextField(),
            txtMedPrix = new JTextField(), txtMedStock = new JTextField(), txtMedSeuil = new JTextField("5"),
            txtMedExp = new JTextField("2027-12-31"), txtMedSearch = new JTextField(16);

    private DefaultTableModel modelClients = new NonEditableModel(new String[]{"ID", "Nom Complet", "Téléphone"});
    private JTable tableClients = createStyledTable(modelClients);
    private JTextField txtCliNom = new JTextField(), txtCliTel = new JTextField(), txtCliSearch = new JTextField(16);

    private DefaultTableModel modelFourn = new NonEditableModel(new String[]{"ID", "Fournisseur", "Téléphone", "Adresse"});
    private JTable tableFourn = createStyledTable(modelFourn);
    private JTextField txtFournNom = new JTextField(), txtFournTel = new JTextField(), txtFournAdr = new JTextField(), txtFournSearch = new JTextField(16);

    private DefaultTableModel modelUsers = new NonEditableModel(new String[]{"ID", "Identifiant", "Rôle"});
    private JTable tableUsers = createStyledTable(modelUsers);
    private JTextField txtUserLogin = new JTextField();
    private JPasswordField txtUserPass = new JPasswordField();
    private JComboBox<String> cbUserRole = new JComboBox<>(new String[]{"ADMIN", "VENDEUR"});
    private DefaultTableModel modelLogs = new NonEditableModel(new String[]{"ID", "Date & Heure", "Utilisateur", "Action", "Détails"});

    private List<Client> allClientsCache = new ArrayList<>();
    private List<Medicament> allMedsCache = new ArrayList<>();
    private JTextField txtScanBarcode = new JTextField();
    private JTextField txtSearchVenteClient = new JTextField(9);
    private JTextField txtSearchVenteMed = new JTextField(9);
    private JComboBox<Client> cbVenteClient = new JComboBox<>();
    private JComboBox<Medicament> cbVenteMed = new JComboBox<>();
    private JTextField txtVenteQte = new JTextField("1", 3);
    private JTextField txtRemisePct = new JTextField("0", 3);
    private JTextField txtMontantRecu = new JTextField(7);
    private JLabel lblMonnaieRendre = new JLabel("0.00 DH");
    private JLabel lblTvaInfo = new JLabel("HT: 0.00 DH  |  TVA (7%): 0.00 DH");
    private JPanel quickFavoritesPanel = new JPanel(new GridLayout(1, 4, 8, 0));
    private DefaultTableModel modelPanier = new NonEditableModel(new String[]{"ID", "Médicament", "Prix U.", "Qté", "Sous-total"});
    private JTable tablePanier = createStyledTable(modelPanier);
    private List<LigneVente> panier = new ArrayList<>();
    private JLabel lblTotalVente = new JLabel("0.00 DH");
    private DefaultTableModel modelHistVentes = new NonEditableModel(new String[]{"N° Vente", "Date & Heure", "Client", "Vendeur", "Total"});
    private JTable tableHistVentes = createStyledTable(modelHistVentes);

    private JComboBox<Fournisseur> cbApproFourn = new JComboBox<>();
    private JComboBox<Medicament> cbApproMed = new JComboBox<>();
    private JTextField txtApproQte = new JTextField("10", 8);

    public MainFrame(Utilisateur user) {
        this.currentUser = user;
        setupAuroraDark();
        setTitle("PharmaCore — Gestion de pharmacie");
        setIconImage(LoginFrame.createHexPulseIcon(32));
        setSize(1400, 860);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        vaDAO.logAction(user.getLogin(), "CONNEXION", "Ouverture de session (" + user.getRole() + ")");

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_CANVAS);

        GradientSidebar sidebar = new GradientSidebar();
        sidebar.setLayout(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(255, 0));

        JPanel logoBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 20));
        logoBox.setOpaque(false);
        logoBox.setBorder(new EmptyBorder(2, 6, 4, 6));
        logoBox.add(LoginFrame.createPharmaProLogo(38));

        JLabel lblLogo = new JLabel("PharmaCore");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblLogo.setForeground(Color.WHITE);
        logoBox.add(lblLogo);

        JPanel menuBox = new JPanel();
        menuBox.setLayout(new BoxLayout(menuBox, BoxLayout.Y_AXIS));
        menuBox.setOpaque(false);
        menuBox.setBorder(new EmptyBorder(6, 14, 10, 14));

        menuBox.add(createSidebarSectionLabel("Principal"));
        menuBox.add(Box.createVerticalStrut(6));
        addNavButton(menuBox, "Tableau de bord", "DASHBOARD", "GRID", true);
        addNavButton(menuBox, "Ventes", "VENTES", "POS", false);
        addNavButton(menuBox, "Médicaments", "MEDICAMENTS", "PILL", false);
        btnNavStock = addNavButton(menuBox, "Stock", "APPRO", "TRUCK", false);

        menuBox.add(Box.createVerticalStrut(16));
        menuBox.add(createSidebarSectionLabel("Annuaire"));
        menuBox.add(Box.createVerticalStrut(6));
        addNavButton(menuBox, "Clients", "CLIENTS", "USERS", false);
        addNavButton(menuBox, "Fournisseurs", "FOURNISSEURS", "BUILDING", false);

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            menuBox.add(Box.createVerticalStrut(16));
            menuBox.add(createSidebarSectionLabel("Administration"));
            menuBox.add(Box.createVerticalStrut(6));
            addNavButton(menuBox, "Équipe & Accès", "USERS", "SHIELD", false);
            addNavButton(menuBox, "Audit & Backup SQL", "LOGS", "DATABASE", false);
        }

        JPanel sidebarFooter = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 14));
        sidebarFooter.setOpaque(false);
        JLabel lblVer = new JLabel("Gestion de pharmacie · v1.0");
        lblVer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblVer.setForeground(TEXT_SUB);
        sidebarFooter.add(lblVer);

        sidebar.add(logoBox, BorderLayout.NORTH);
        sidebar.add(menuBox, BorderLayout.CENTER);
        sidebar.add(sidebarFooter, BorderLayout.SOUTH);

        JPanel rightArea = new JPanel(new BorderLayout());
        rightArea.setOpaque(false);

        headerPanel.setBackground(BG_SURFACE);
        headerPanel.setPreferredSize(new Dimension(0, 62));
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, BORDER_GLOW),
                new EmptyBorder(10, 24, 10, 24)
        ));

        JPanel dateLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        dateLeft.setOpaque(false);
        JComponent calMiniIcon = new JComponent() {
            { setPreferredSize(new Dimension(16, 16)); }
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(TEXT_SUB);
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawRoundRect(1, 2, 13, 12, 3, 3);
                g2.drawLine(1, 6, 14, 6);
                g2.drawLine(4, 0, 4, 3);
                g2.drawLine(11, 0, 11, 3);
            }
        };
        String formattedDate = capitalizeFirst(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH)));
        lblHeaderDate.setText(formattedDate);
        lblHeaderDate.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblHeaderDate.setForeground(TEXT_SUB);
        dateLeft.add(calMiniIcon);
        dateLeft.add(lblHeaderDate);

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 2));
        headerRight.setOpaque(false);

        JButton btnRefresh = new JButton("Actualiser") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(24, 33, 52));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(BORDER_GLOW);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

                g2.setColor(ACCENT_CYAN);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int ix = 10, iy = getHeight() / 2 - 5;
                g2.drawArc(ix, iy, 10, 10, 35, 290);
                g2.drawPolyline(new int[]{ix + 7, ix + 10, ix + 10}, new int[]{iy + 1, iy + 2, iy - 1}, 3);
                super.paintComponent(g);
            }
        };
        btnRefresh.setBorder(new EmptyBorder(6, 26, 6, 12));
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRefresh.setForeground(TEXT_MAIN);
        btnRefresh.setContentAreaFilled(false);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(e -> {
            refreshAll();
            showToast("Données actualisées", ACCENT_CYAN);
        });

        JSeparator vSep1 = new JSeparator(SwingConstants.VERTICAL);
        vSep1.setPreferredSize(new Dimension(1, 24));
        vSep1.setForeground(BORDER_GLOW);

        String cleanName = getCleanFirstName(user.getLogin());
        boolean isFemme = estFemme(cleanName);
        String prefix = isFemme ? "Dre. " : "Dr. ";
        String displayName = prefix + cleanName;
        String initials = getInitials(cleanName);

        String roleLabel;
        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            roleLabel = isFemme ? "Pharmacienne" : "Pharmacien";
        } else {
            roleLabel = isFemme ? "Vendeuse" : "Vendeur";
        }

        JLabel avatarCircle = new JLabel(initials, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(16, 185, 129, 38));
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.setColor(new Color(16, 185, 129, 140));
                g2.drawOval(0, 0, getWidth() - 1, getHeight() - 1);
                super.paintComponent(g);
            }
        };
        avatarCircle.setPreferredSize(new Dimension(36, 36));
        avatarCircle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        avatarCircle.setForeground(ACCENT_EMERALD);

        JPanel userInfoStack = new JPanel(new GridLayout(2, 1, 0, 1));
        userInfoStack.setOpaque(false);
        JLabel lblUName = new JLabel(displayName);
        lblUName.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblUName.setForeground(TEXT_MAIN);
        JLabel lblURole = new JLabel(roleLabel);
        lblURole.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblURole.setForeground(TEXT_SUB);
        userInfoStack.add(lblUName);
        userInfoStack.add(lblURole);

        JSeparator vSep2 = new JSeparator(SwingConstants.VERTICAL);
        vSep2.setPreferredSize(new Dimension(1, 24));
        vSep2.setForeground(BORDER_GLOW);

        JButton btnLogout = new JButton("Déconnexion") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getForeground());
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int ix = 4, iy = getHeight() / 2 - 6;
                g2.drawPolyline(new int[]{ix + 6, ix + 1, ix + 1, ix + 6}, new int[]{iy, iy, iy + 12, iy + 12}, 4);
                g2.drawLine(ix + 5, iy + 6, ix + 13, iy + 6);
                g2.drawPolyline(new int[]{ix + 10, ix + 13, ix + 10}, new int[]{iy + 3, iy + 6, iy + 9}, 3);
                super.paintComponent(g);
            }
        };
        btnLogout.setBorder(new EmptyBorder(4, 22, 4, 4));
        btnLogout.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnLogout.setForeground(TEXT_SUB);
        btnLogout.setContentAreaFilled(false);
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnLogout.setForeground(ACCENT_ROSE); }
            public void mouseExited(MouseEvent e) { btnLogout.setForeground(TEXT_SUB); }
        });
        btnLogout.addActionListener(e -> {
            vaDAO.logAction(user.getLogin(), "DECONNEXION", "Fermeture de session");
            new LoginFrame().setVisible(true);
            dispose();
        });

        headerRight.add(btnRefresh);
        headerRight.add(vSep1);
        headerRight.add(avatarCircle);
        headerRight.add(userInfoStack);
        headerRight.add(vSep2);
        headerRight.add(btnLogout);

        headerPanel.add(dateLeft, BorderLayout.WEST);
        headerPanel.add(headerRight, BorderLayout.EAST);

        mainContentPanel.setBackground(BG_CANVAS);
        mainContentPanel.setBorder(new EmptyBorder(16, 22, 18, 22));
        mainContentPanel.add(createDashboardPanel(), "DASHBOARD");
        mainContentPanel.add(createVentePanel(), "VENTES");
        mainContentPanel.add(createMedicamentPanel(), "MEDICAMENTS");
        mainContentPanel.add(createApproPanel(), "APPRO");
        mainContentPanel.add(createClientPanel(), "CLIENTS");
        mainContentPanel.add(createFournisseurPanel(), "FOURNISSEURS");
        mainContentPanel.add(createUsersPanel(), "USERS");
        mainContentPanel.add(createLogsPanel(), "LOGS");

        rightArea.add(headerPanel, BorderLayout.NORTH);
        rightArea.add(mainContentPanel, BorderLayout.CENTER);

        root.add(sidebar, BorderLayout.WEST);
        root.add(rightArea, BorderLayout.CENTER);
        add(root);

        refreshAll();
    }

    private JLabel createSidebarSectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lbl.setForeground(TEXT_SUB);
        lbl.setBorder(new EmptyBorder(0, 12, 0, 0));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private String getCleanFirstName(String login) {
        if (login == null || login.trim().isEmpty()) return "Abdelhamid";
        if (login.equalsIgnoreCase("admin")) return "Abdelhamid";
        String first = login.trim().split("[._\\s]+")[0];
        return Character.toUpperCase(first.charAt(0)) + first.substring(1).toLowerCase();
    }

    private boolean estFemme(String prenom) {
        if (prenom == null || prenom.isEmpty()) return false;
        String p = prenom.toLowerCase().trim();
        String[] prenomsFemmes = {
                "salma", "fatima", "khadija", "imane", "zineb", "meryem", "mariam",
                "sara", "sarah", "nadia", "amina", "houda", "samira", "latifa",
                "hanane", "noura", "amal", "ikram", "chaimae", "kawtar", "ghizlane",
                "soukaina", "hasnae", "safae", "ihssane", "yasmina", "yasmine",
                "asmae", "hajar", "malak", "rim", "aya", "inass", "douaa", "leila",
                "karima", "rachida", "najat", "siham", "fadwa", "bouchra", "ilham",
                "meriem", "hind", "sanaa", "hanae", "oumaima", "wiam"
        };
        for (String f : prenomsFemmes) {
            if (p.equals(f)) return true;
        }
        return p.endsWith("a") && !p.equals("hamza") && !p.equals("zakaria")
                && !p.equals("moustapha") && !p.equals("mustapha") && !p.equals("reda") && !p.equals("yahya");
    }

    private String capitalizeFirst(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private String getInitials(String name) {
        if (name == null || name.isEmpty()) return "AB";
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2) {
            return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
        }
        return name.substring(0, Math.min(2, name.length())).toUpperCase();
    }

    private void showToast(String message, Color accent) {
        JWindow toast = new JWindow(this);
        JPanel panel = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(17, 24, 39, 245));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.setColor(accent);
                g2.fillRoundRect(0, 6, 5, getHeight() - 12, 4, 4);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(12, 18, 12, 18));

        JLabel lbl = new JLabel(message);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(Color.WHITE);
        panel.add(lbl, BorderLayout.CENTER);

        toast.add(panel);
        toast.pack();
        int x = getX() + getWidth() - toast.getWidth() - 28;
        int y = getY() + getHeight() - toast.getHeight() - 28;
        toast.setLocation(x, y);
        toast.setVisible(true);

        Timer timer = new Timer(2600, e -> toast.dispose());
        timer.setRepeats(false);
        timer.start();
    }

    private void setupAuroraDark() {
        try {
            FlatDarkLaf.setup();
            UIManager.put("Button.arc", 12);
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("Component.focusWidth", 1);
        } catch (Exception ignored) {}
    }

    private NavItemButton addNavButton(JPanel container, String text, String cardName, String iconType, boolean active) {
        NavItemButton btn = new NavItemButton(text, iconType, active);
        btn.addActionListener(e -> {
            for (NavItemButton b : navButtons) b.setActive(false);
            btn.setActive(true);
            cardLayout.show(mainContentPanel, cardName);
            refreshAll();
            if ("VENTES".equals(cardName)) {
                SwingUtilities.invokeLater(() -> txtScanBarcode.requestFocusInWindow());
            }
        });
        navButtons.add(btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(4));
        return btn;
    }

    private static class GradientSidebar extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            GradientPaint gp = new GradientPaint(0, 0, new Color(9, 13, 24), 0, getHeight(), new Color(13, 33, 41));
            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(new Color(30, 41, 59));
            g2.drawLine(getWidth() - 1, 0, getWidth() - 1, getHeight());
        }
    }

    private static class NavItemButton extends JButton {
        private boolean active;
        private boolean hovered = false;
        private String iconType;
        private int badgeCount = 0;

        public NavItemButton(String text, String iconType, boolean active) {
            super(text);
            this.iconType = iconType;
            this.active = active;
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(new Font("Segoe UI", active ? Font.BOLD : Font.PLAIN, 13));
            setBorder(new EmptyBorder(8, 42, 8, 14));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setForeground(active ? Color.WHITE : new Color(148, 163, 184));

            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        public void setBadgeCount(int count) {
            this.badgeCount = count;
            repaint();
        }

        public void setActive(boolean active) {
            this.active = active;
            setFont(new Font("Segoe UI", active ? Font.BOLD : Font.PLAIN, 13));
            setForeground(active ? Color.WHITE : new Color(148, 163, 184));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (active) {
                g2.setPaint(new GradientPaint(0, 0, new Color(16, 185, 129, 210), getWidth(), 0, new Color(6, 182, 212, 170)));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            } else if (hovered) {
                g2.setColor(new Color(255, 255, 255, 16));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }

            g2.setColor(active ? Color.WHITE : ACCENT_EMERALD);
            g2.setStroke(new BasicStroke(1.7f));
            int ix = 14, iy = getHeight() / 2 - 7;
            switch (iconType) {
                case "GRID":
                    g2.drawRoundRect(ix, iy, 6, 6, 2, 2);
                    g2.drawRoundRect(ix + 8, iy, 6, 6, 2, 2);
                    g2.drawRoundRect(ix, iy + 8, 6, 6, 2, 2);
                    g2.drawRoundRect(ix + 8, iy + 8, 6, 6, 2, 2);
                    break;
                case "POS":
                    g2.drawPolyline(new int[]{ix, ix + 3, ix + 5, ix + 13, ix + 14}, new int[]{iy + 2, iy + 2, iy + 10, iy + 10, iy + 4}, 5);
                    g2.fillOval(ix + 5, iy + 12, 3, 3);
                    g2.fillOval(ix + 11, iy + 12, 3, 3);
                    break;
                case "PILL":
                    g2.drawRoundRect(ix, iy + 3, 14, 8, 8, 8);
                    g2.drawLine(ix + 7, iy + 3, ix + 7, iy + 11);
                    break;
                case "TRUCK":
                    g2.drawPolygon(new int[]{ix + 7, ix + 14, ix + 14, ix + 7, ix, ix}, new int[]{iy, iy + 4, iy + 11, iy + 15, iy + 11, iy + 4}, 6);
                    g2.drawLine(ix, iy + 4, ix + 7, iy + 8);
                    g2.drawLine(ix + 14, iy + 4, ix + 7, iy + 8);
                    g2.drawLine(ix + 7, iy + 8, ix + 7, iy + 15);
                    break;
                case "USERS":
                    g2.drawOval(ix + 4, iy, 6, 6);
                    g2.drawArc(ix + 1, iy + 7, 12, 8, 0, 180);
                    break;
                case "BUILDING":
                    g2.drawRect(ix, iy + 2, 9, 9);
                    g2.drawRect(ix + 9, iy + 5, 5, 6);
                    g2.fillOval(ix + 1, iy + 10, 4, 4);
                    g2.fillOval(ix + 10, iy + 10, 4, 4);
                    break;
                case "SHIELD":
                    g2.drawPolygon(new int[]{ix + 7, ix + 13, ix + 13, ix + 7, ix + 1, ix + 1},
                            new int[]{iy, iy + 3, iy + 8, iy + 14, iy + 8, iy + 3}, 6);
                    break;
                default:
                    g2.drawOval(ix + 1, iy, 12, 5);
                    g2.drawArc(ix + 1, iy + 5, 12, 5, 180, 180);
                    g2.drawArc(ix + 1, iy + 9, 12, 5, 180, 180);
            }
            super.paintComponent(g);

            if (badgeCount > 0) {
                String bTxt = String.valueOf(badgeCount);
                int bw = 20, bh = 20;
                int bx = getWidth() - bw - 10;
                int by = (getHeight() - bh) / 2;
                g2.setColor(ACCENT_ROSE);
                g2.fillOval(bx, by, bw, bh);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(bTxt, bx + (bw - fm.stringWidth(bTxt)) / 2, by + ((bh - fm.getHeight()) / 2) + fm.getAscent());
            }
        }
    }

    private JPanel createDashboardPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setOpaque(false);

        JPanel topStack = new JPanel(new BorderLayout(0, 12));
        topStack.setOpaque(false);

        JPanel banner = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(244, 63, 94, 42), getWidth(), 0, new Color(245, 158, 11, 35)));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.setColor(new Color(244, 63, 94, 120));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                super.paintComponent(g);
            }
        };
        banner.setOpaque(false);
        banner.setBorder(new EmptyBorder(9, 16, 9, 16));
        lblAlertBanner.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblAlertBanner.setForeground(new Color(251, 113, 133));

        JButton btnQuickRestock = createNeonButton("Réapprovisionner  →", ACCENT_ROSE);
        btnQuickRestock.setPreferredSize(new Dimension(165, 28));
        btnQuickRestock.addActionListener(e -> btnNavStock.doClick());

        banner.add(lblAlertBanner, BorderLayout.CENTER);
        banner.add(btnQuickRestock, BorderLayout.EAST);

        JPanel cards = new JPanel(new GridLayout(1, 5, 14, 0));
        cards.setOpaque(false);
        cards.add(new KpiGlassCard("RECETTE DU JOUR", lblRecetteJour, "+14.2%", ACCENT_EMERALD, new int[]{12, 19, 15, 25, 22, 34}));
        cards.add(new KpiGlassCard("CHIFFRE D'AFFAIRES", lblCA, "+28.5%", ACCENT_CYAN, new int[]{18, 22, 29, 27, 35, 42}));
        cards.add(new KpiGlassCard("VENTES TOTALES", lblNbVentes, "+9.1%", ACCENT_AMBER, new int[]{10, 14, 12, 18, 21, 24}));
        cards.add(new KpiGlassCard("MÉDICAMENTS", lblNbMeds, "ACTIF", ACCENT_VIOLET, new int[]{30, 32, 31, 35, 34, 38}));
        cards.add(new KpiGlassCard("PATIENTS / CLIENTS", lblNbClients, "+6.4%", ACCENT_ROSE, new int[]{8, 11, 14, 13, 17, 20}));

        topStack.add(banner, BorderLayout.NORTH);
        topStack.add(cards, BorderLayout.CENTER);

        JPanel grid2x2 = new JPanel(new GridLayout(2, 2, 16, 16));
        grid2x2.setOpaque(false);

        GlassCard chartCard1 = new GlassCard("Courbe Analytique des Stocks (Niveau & Seuil Critique)");
        chartCard1.add(stockChartPanel, BorderLayout.CENTER);

        GlassCard chartCard2 = new GlassCard("Top 5 Médicaments les Plus Vendus");
        chartCard2.add(topVentesChartPanel, BorderLayout.CENTER);

        GlassCard alertStockCard = new GlassCard("Alertes Réapprovisionnement (Stock <= Seuil Min)");
        JTable tStock = createStyledTable(modelStockFaible);
        tStock.getColumnModel().getColumn(4).setCellRenderer(new PillBadgeRenderer());
        alertStockCard.add(new JScrollPane(tStock), BorderLayout.CENTER);

        GlassCard alertExpCard = new GlassCard("Alertes Péremption (< 30 Jours ou Expirés)");
        JTable tExp = createStyledTable(modelPeremption);
        tExp.getColumnModel().getColumn(3).setCellRenderer(new PillBadgeRenderer());
        alertExpCard.add(new JScrollPane(tExp), BorderLayout.CENTER);

        grid2x2.add(chartCard1);
        grid2x2.add(chartCard2);
        grid2x2.add(alertStockCard);
        grid2x2.add(alertExpCard);

        p.add(topStack, BorderLayout.NORTH);
        p.add(grid2x2, BorderLayout.CENTER);
        return p;
    }

    private static class KpiGlassCard extends JPanel {
        private Color accent;
        private String trend;
        private int[] sparkPoints;
        private boolean hovered = false;

        public KpiGlassCard(String title, JLabel valLabel, String trend, Color accent, int[] sparkPoints) {
            this.accent = accent;
            this.trend = trend;
            this.sparkPoints = sparkPoints;
            setLayout(new BorderLayout(0, 6));
            setOpaque(false);
            setBorder(new EmptyBorder(14, 16, 14, 16));

            JPanel topRow = new JPanel(new BorderLayout());
            topRow.setOpaque(false);
            JLabel lblTitle = new JLabel(title);
            lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
            lblTitle.setForeground(TEXT_SUB);

            JLabel lblBadge = new JLabel(trend);
            lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 10));
            lblBadge.setForeground(accent);

            topRow.add(lblTitle, BorderLayout.WEST);
            topRow.add(lblBadge, BorderLayout.EAST);

            valLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
            valLabel.setForeground(TEXT_MAIN);

            add(topRow, BorderLayout.NORTH);
            add(valLabel, BorderLayout.CENTER);

            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color c2 = new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), hovered ? 65 : 35);
            g2.setPaint(new GradientPaint(0, 0, BG_ELEVATED, getWidth(), getHeight(), c2));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);

            g2.setStroke(new BasicStroke(hovered ? 1.8f : 1.0f));
            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), hovered ? 210 : 110));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);

            if (sparkPoints != null && sparkPoints.length > 1) {
                int sw = 68, sh = 24;
                int sx = getWidth() - sw - 14;
                int sy = getHeight() - sh - 10;
                int max = 1;
                for (int v : sparkPoints) max = Math.max(max, v);

                Path2D.Double path = new Path2D.Double();
                for (int i = 0; i < sparkPoints.length; i++) {
                    double px = sx + (double) i / (sparkPoints.length - 1) * sw;
                    double py = sy + sh - ((double) sparkPoints[i] / max * sh);
                    if (i == 0) path.moveTo(px, py);
                    else path.lineTo(px, py);
                }
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(accent);
                g2.draw(path);
            }
            super.paintComponent(g);
        }
    }

    private JPanel createVentePanel() {
        JPanel p = new JPanel(new GridLayout(1, 2, 18, 0));
        p.setOpaque(false);

        GlassCard left = new GlassCard("Terminal Point de Vente Tactile (Caisse POS)");
        JPanel topControls = new JPanel(new BorderLayout(0, 8));
        topControls.setOpaque(false);

        quickFavoritesPanel.setOpaque(false);
        quickFavoritesPanel.setPreferredSize(new Dimension(0, 34));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        JLabel lblScan = new JLabel("Scanner EAN :");
        lblScan.setForeground(ACCENT_EMERALD);
        lblScan.setFont(new Font("Segoe UI", Font.BOLD, 12));
        form.add(lblScan, gbc);

        JPanel scanRow = new JPanel(new BorderLayout(6, 0));
        scanRow.setOpaque(false);
        txtScanBarcode.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Bipez avec la douchette ou tapez le code + Entrée...");
        JButton btnScanAdd = createNeonButton("Scanner", ACCENT_EMERALD);
        scanRow.add(txtScanBarcode, BorderLayout.CENTER);
        scanRow.add(btnScanAdd, BorderLayout.EAST);

        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        form.add(scanRow, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        form.add(new JLabel("Patient / Client :"), gbc);

        JPanel clientRow = new JPanel(new BorderLayout(5, 0));
        clientRow.setOpaque(false);
        txtSearchVenteClient.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Filtrer...");
        JButton btnQuickClient = createNeonButton("+ Nouveau", ACCENT_CYAN);

        clientRow.add(txtSearchVenteClient, BorderLayout.WEST);
        clientRow.add(cbVenteClient, BorderLayout.CENTER);
        clientRow.add(btnQuickClient, BorderLayout.EAST);

        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1.0;
        form.add(clientRow, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        form.add(new JLabel("Médicament :"), gbc);

        JPanel medRow = new JPanel(new BorderLayout(5, 0));
        medRow.setOpaque(false);
        txtSearchVenteMed.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Filtrer...");
        medRow.add(txtSearchVenteMed, BorderLayout.WEST);
        medRow.add(cbVenteMed, BorderLayout.CENTER);

        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 1.0;
        form.add(medRow, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0;
        form.add(new JLabel("Qté & Remise % :"), gbc);

        JPanel qteRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        qteRow.setOpaque(false);
        JButton btnAddPanier = createNeonButton("+ Ajouter au Panier", ACCENT_EMERALD);
        qteRow.add(new JLabel("Qté:"));
        qteRow.add(txtVenteQte);
        qteRow.add(new JLabel("Remise (%):"));
        qteRow.add(txtRemisePct);
        qteRow.add(btnAddPanier);

        gbc.gridx = 1; gbc.gridy = 3; gbc.weightx = 1.0;
        form.add(qteRow, gbc);

        topControls.add(quickFavoritesPanel, BorderLayout.NORTH);
        topControls.add(form, BorderLayout.CENTER);

        txtRemisePct.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updatePanierTable(); }
            public void removeUpdate(DocumentEvent e) { updatePanierTable(); }
            public void changedUpdate(DocumentEvent e) { updatePanierTable(); }
        });

        Runnable actionScan = () -> {
            String code = txtScanBarcode.getText().trim();
            if (code.isEmpty()) return;
            try {
                Medicament m = medDAO.trouverParCodeBarre(code);
                if (m == null) {
                    Toolkit.getDefaultToolkit().beep();
                    showToast("Code-barres inconnu : " + code, ACCENT_ROSE);
                } else {
                    ajouterMedicamentAuPanier(m, 1);
                    showToast("Scanné : " + m.getNomMed(), ACCENT_EMERALD);
                }
            } catch (Exception ex) {
                showError(ex);
            } finally {
                txtScanBarcode.setText("");
                txtScanBarcode.requestFocusInWindow();
            }
        };
        txtScanBarcode.addActionListener(e -> actionScan.run());
        btnScanAdd.addActionListener(e -> actionScan.run());

        btnQuickClient.addActionListener(e -> {
            JTextField fNom = new JTextField();
            JTextField fTel = new JTextField();
            Object[] msg = {"Nom complet du client :", fNom, "Téléphone :", fTel};
            int ok = JOptionPane.showConfirmDialog(this, msg, "Nouveau Client Rapide", JOptionPane.OK_CANCEL_OPTION);
            if (ok == JOptionPane.OK_OPTION && !fNom.getText().trim().isEmpty()) {
                try {
                    clientDAO.ajouter(new Client(0, fNom.getText().trim(), fTel.getText().trim()));
                    vaDAO.logAction(currentUser.getLogin(), "AJOUT_CLIENT", "Client rapide : " + fNom.getText().trim());
                    refreshAll();
                    if (cbVenteClient.getItemCount() > 0) {
                        cbVenteClient.setSelectedIndex(cbVenteClient.getItemCount() - 1);
                    }
                    showToast("Client ajouté : " + fNom.getText().trim(), ACCENT_CYAN);
                } catch (Exception ex) { showError(ex); }
            }
            txtScanBarcode.requestFocusInWindow();
        });

        txtSearchVenteClient.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filtrerComboClients(); }
            public void removeUpdate(DocumentEvent e) { filtrerComboClients(); }
            public void changedUpdate(DocumentEvent e) { filtrerComboClients(); }
        });
        txtSearchVenteMed.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filtrerComboMeds(); }
            public void removeUpdate(DocumentEvent e) { filtrerComboMeds(); }
            public void changedUpdate(DocumentEvent e) { filtrerComboMeds(); }
        });

        JPanel bottomPOS = new JPanel(new BorderLayout(8, 8));
        bottomPOS.setOpaque(false);
        bottomPOS.setBorder(new EmptyBorder(8, 0, 0, 0));

        JPanel cashPanel = new JPanel(new GridLayout(2, 2, 8, 6));
        cashPanel.setOpaque(false);
        cashPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_GLOW, 1, true),
                new EmptyBorder(8, 10, 8, 10)
        ));

        JPanel recuRow = new JPanel(new BorderLayout(4, 0));
        recuRow.setOpaque(false);
        txtMontantRecu.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ex: 100");
        JPanel quickCash = new JPanel(new GridLayout(1, 3, 3, 0));
        quickCash.setOpaque(false);
        for (int billet : new int[]{50, 100, 200}) {
            JButton bCash = createNeonButton(billet + "", new Color(51, 65, 85));
            bCash.setMargin(new Insets(2, 4, 2, 4));
            bCash.addActionListener(e -> {
                txtMontantRecu.setText(String.valueOf(billet));
                calculerMonnaie();
            });
            quickCash.add(bCash);
        }
        recuRow.add(txtMontantRecu, BorderLayout.CENTER);
        recuRow.add(quickCash, BorderLayout.EAST);

        lblMonnaieRendre.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblMonnaieRendre.setForeground(ACCENT_CYAN);

        cashPanel.add(new JLabel("Montant Reçu (DH) :"));
        cashPanel.add(recuRow);
        cashPanel.add(new JLabel("Monnaie à rendre :"));
        cashPanel.add(lblMonnaieRendre);

        txtMontantRecu.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { calculerMonnaie(); }
            public void removeUpdate(DocumentEvent e) { calculerMonnaie(); }
            public void changedUpdate(DocumentEvent e) { calculerMonnaie(); }
        });

        JPanel totalAndBtns = new JPanel(new BorderLayout());
        totalAndBtns.setOpaque(false);

        JPanel totalStack = new JPanel(new GridLayout(2, 1));
        totalStack.setOpaque(false);
        lblTotalVente.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTotalVente.setForeground(ACCENT_EMERALD);
        lblTvaInfo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblTvaInfo.setForeground(TEXT_SUB);
        totalStack.add(lblTotalVente);
        totalStack.add(lblTvaInfo);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 4));
        btns.setOpaque(false);
        JButton btnPlusQte = createNeonButton("+1", ACCENT_CYAN);
        JButton btnMinusQte = createNeonButton("-1", new Color(71, 85, 105));
        JButton btnRetirerLigne = createNeonButton("Retirer", ACCENT_AMBER);
        JButton btnValider = createNeonButton("Valider & Ticket", ACCENT_EMERALD);
        btns.add(btnPlusQte); btns.add(btnMinusQte); btns.add(btnRetirerLigne); btns.add(btnValider);
        totalAndBtns.add(totalStack, BorderLayout.WEST);
        totalAndBtns.add(btns, BorderLayout.EAST);

        bottomPOS.add(cashPanel, BorderLayout.NORTH);
        bottomPOS.add(totalAndBtns, BorderLayout.SOUTH);

        btnPlusQte.addActionListener(e -> {
            int row = tablePanier.getSelectedRow();
            if (row >= 0 && row < panier.size()) {
                LigneVente lv = panier.get(row);
                panier.set(row, new LigneVente(lv.getIdMed(), lv.getNomMed(), lv.getQteVendue() + 1, lv.getPrixUnitaire()));
                updatePanierTable();
                tablePanier.setRowSelectionInterval(row, row);
            }
        });

        btnMinusQte.addActionListener(e -> {
            int row = tablePanier.getSelectedRow();
            if (row >= 0 && row < panier.size()) {
                LigneVente lv = panier.get(row);
                if (lv.getQteVendue() > 1) {
                    panier.set(row, new LigneVente(lv.getIdMed(), lv.getNomMed(), lv.getQteVendue() - 1, lv.getPrixUnitaire()));
                    updatePanierTable();
                    tablePanier.setRowSelectionInterval(row, row);
                } else {
                    panier.remove(row);
                    updatePanierTable();
                }
            }
        });

        btnAddPanier.addActionListener(e -> {
            Medicament m = (Medicament) cbVenteMed.getSelectedItem();
            if (m == null) return;
            try {
                int qte = Integer.parseInt(txtVenteQte.getText().trim());
                ajouterMedicamentAuPanier(m, qte);
                txtScanBarcode.requestFocusInWindow();
            } catch (Exception ex) { showError(ex); }
        });

        btnRetirerLigne.addActionListener(e -> {
            int row = tablePanier.getSelectedRow();
            if (row >= 0 && row < panier.size()) {
                panier.remove(row);
                updatePanierTable();
            }
            txtScanBarcode.requestFocusInWindow();
        });

        btnValider.addActionListener(e -> {
            Client c = (Client) cbVenteClient.getSelectedItem();
            if (c == null || panier.isEmpty()) {
                showToast("Ajoutez au moins un médicament au panier", ACCENT_AMBER);
                txtScanBarcode.requestFocusInWindow();
                return;
            }
            double total = calculerTotalAvecRemise();
            double recu = total;
            try {
                if (!txtMontantRecu.getText().trim().isEmpty()) {
                    recu = Double.parseDouble(txtMontantRecu.getText().trim().replace(",", "."));
                    if (recu < total) {
                        showToast("Montant reçu insuffisant !", ACCENT_ROSE);
                        return;
                    }
                }
            } catch (NumberFormatException ignored) {}

            double monnaie = Math.max(0, recu - total);
            List<LigneVente> copiePanier = new ArrayList<>(panier);
            try {
                vaDAO.enregistrerVente(c.getIdClient(), currentUser.getIdUser(), total, panier);
                vaDAO.logAction(currentUser.getLogin(), "NOUVELLE_VENTE", "Client: " + c.getNomClient() + " | Total: " + String.format("%.2f DH", total));
                panier.clear();
                txtMontantRecu.setText("");
                txtRemisePct.setText("0");
                updatePanierTable();
                refreshAll();
                showToast("Vente validée (" + String.format("%.2f DH", total) + ")", ACCENT_EMERALD);
                int numTicket = modelHistVentes.getRowCount() > 0 ? (int) modelHistVentes.getValueAt(0, 0) : 1;
                String dateNow = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                afficherTicketVisuel(numTicket, dateNow, c.getNomClient(), currentUser.getLogin(), copiePanier, total, recu, monnaie);
                txtScanBarcode.requestFocusInWindow();
            } catch (Exception ex) { showError(ex); }
        });

        left.add(topControls, BorderLayout.NORTH);
        left.add(new JScrollPane(tablePanier), BorderLayout.CENTER);
        left.add(bottomPOS, BorderLayout.SOUTH);

        GlassCard right = new GlassCard("Historique des Transactions");
        JPanel histBtns = new JPanel(new GridLayout(1, 2, 10, 0));
        histBtns.setOpaque(false);
        JButton btnVoirTicket = createNeonButton("Afficher le Ticket", ACCENT_CYAN);
        JButton btnAnnulerVente = createNeonButton("Annuler la vente", ACCENT_ROSE);

        btnVoirTicket.addActionListener(e -> {
            int row = tableHistVentes.getSelectedRow();
            if (row < 0) {
                showToast("Sélectionnez une vente dans l'historique", ACCENT_AMBER);
                return;
            }
            int idVente = (int) modelHistVentes.getValueAt(row, 0);
            String dateV = String.valueOf(modelHistVentes.getValueAt(row, 1));
            String clientV = String.valueOf(modelHistVentes.getValueAt(row, 2));
            String vendeurV = String.valueOf(modelHistVentes.getValueAt(row, 3));
            String totalStr = String.valueOf(modelHistVentes.getValueAt(row, 4)).replace(" DH", "").replace(",", ".").trim();
            double totalV = Double.parseDouble(totalStr);
            try {
                List<LigneVente> lignes = vaDAO.getLignesVenteObjet(idVente);
                afficherTicketVisuel(idVente, dateV, clientV, vendeurV, lignes, totalV, totalV, 0.0);
            } catch (Exception ex) { showError(ex); }
        });

        btnAnnulerVente.addActionListener(e -> {
            int row = tableHistVentes.getSelectedRow();
            if (row < 0) {
                showToast("Sélectionnez une vente à annuler", ACCENT_AMBER);
                return;
            }
            int idVente = (int) modelHistVentes.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Annuler la vente N°" + idVente + " ?\nLe stock des médicaments sera automatiquement restauré.",
                    "Confirmation d'annulation", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    vaDAO.annulerVente(idVente);
                    vaDAO.logAction(currentUser.getLogin(), "ANNULATION_VENTE", "Vente #" + idVente + " annulée et stock restauré");
                    refreshAll();
                    showToast("Vente #" + idVente + " annulée et stock restauré", ACCENT_CYAN);
                } catch (Exception ex) { showError(ex); }
            }
        });

        histBtns.add(btnVoirTicket);
        histBtns.add(btnAnnulerVente);

        right.add(new JScrollPane(tableHistVentes), BorderLayout.CENTER);
        right.add(histBtns, BorderLayout.SOUTH);

        p.add(left);
        p.add(right);
        return p;
    }

    private double calculerTotalAvecRemise() {
        double brut = panier.stream().mapToDouble(LigneVente::getSousTotal).sum();
        double remise = 0;
        try {
            remise = Double.parseDouble(txtRemisePct.getText().trim().replace(",", "."));
            remise = Math.max(0, Math.min(100, remise));
        } catch (Exception ignored) {}
        return brut * (1.0 - remise / 100.0);
    }

    private void ajouterMedicamentAuPanier(Medicament m, int qte) {
        if (m.getDateExpiration() != null && !m.getDateExpiration().isEmpty()) {
            try {
                LocalDate exp = LocalDate.parse(m.getDateExpiration());
                if (!exp.isAfter(LocalDate.now())) {
                    Toolkit.getDefaultToolkit().beep();
                    JOptionPane.showMessageDialog(this,
                            "BLOCAGE SÉCURITÉ : Le médicament '" + m.getNomMed() + "' est PÉRIMÉ (Exp: " + exp + ") !\nVente impossible.",
                            "Médicament Périmé", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (Exception ignored) {}
        }

        if (qte <= 0 || qte > m.getQteStock()) {
            Toolkit.getDefaultToolkit().beep();
            showToast("Stock insuffisant pour " + m.getNomMed() + " (Dispo: " + m.getQteStock() + ")", ACCENT_ROSE);
            return;
        }
        panier.add(new LigneVente(m.getIdMed(), m.getNomMed(), qte, m.getPrixUnitaire()));
        updatePanierTable();
    }

    private void calculerMonnaie() {
        double total = calculerTotalAvecRemise();
        try {
            String txt = txtMontantRecu.getText().trim().replace(",", ".");
            if (txt.isEmpty()) {
                lblMonnaieRendre.setText("0.00 DH");
                return;
            }
            double recu = Double.parseDouble(txt);
            double rendre = recu - total;
            if (rendre < 0) {
                lblMonnaieRendre.setForeground(ACCENT_ROSE);
                lblMonnaieRendre.setText(String.format("Manque %.2f DH", Math.abs(rendre)));
            } else {
                lblMonnaieRendre.setForeground(ACCENT_EMERALD);
                lblMonnaieRendre.setText(String.format("%.2f DH", rendre));
            }
        } catch (Exception e) {
            lblMonnaieRendre.setText("0.00 DH");
        }
    }

    private void filtrerComboClients() {
        String q = txtSearchVenteClient.getText().trim().toLowerCase();
        cbVenteClient.removeAllItems();
        for (Client c : allClientsCache) {
            String nom = c.getNomClient() != null ? c.getNomClient().toLowerCase() : "";
            String tel = c.getTelClient() != null ? c.getTelClient().toLowerCase() : "";
            if (q.isEmpty() || nom.contains(q) || tel.contains(q)) {
                cbVenteClient.addItem(c);
            }
        }
    }

    private void filtrerComboMeds() {
        String q = txtSearchVenteMed.getText().trim().toLowerCase();
        cbVenteMed.removeAllItems();
        for (Medicament m : allMedsCache) {
            String nom = m.getNomMed() != null ? m.getNomMed().toLowerCase() : "";
            String code = m.getCodeBarre() != null ? m.getCodeBarre().toLowerCase() : "";
            if (q.isEmpty() || nom.contains(q) || code.contains(q)) {
                cbVenteMed.addItem(m);
            }
        }
    }

    private void afficherTicketVisuel(int numVente, String dateStr, String nomClient, String caissier,
                                      List<LigneVente> lignes, double total, double recu, double monnaie) {
        JDialog dialog = new JDialog(this, "Ticket de Caisse N° " + String.format("%05d", numVente), true);
        dialog.setSize(410, 650);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(new Color(15, 23, 42));

        TicketPaperPanel ticketPanel = new TicketPaperPanel(numVente, dateStr, nomClient, caissier, lignes, total, recu, monnaie);
        JScrollPane scroll = new JScrollPane(ticketPanel);
        scroll.setBorder(new EmptyBorder(15, 25, 15, 25));
        scroll.getViewport().setBackground(new Color(15, 23, 42));

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        footer.setBackground(new Color(17, 24, 39));
        footer.setBorder(new MatteBorder(1, 0, 0, 0, new Color(45, 62, 92)));

        JButton btnPrint = createNeonButton("Imprimer / PDF", ACCENT_CYAN);
        JButton btnClose = createNeonButton("Fermer", ACCENT_EMERALD);

        btnPrint.addActionListener(ev -> {
            PrinterJob job = PrinterJob.getPrinterJob();
            job.setJobName("Ticket_Pharmacie_" + numVente);
            job.setPrintable((graphics, pageFormat, pageIndex) -> {
                if (pageIndex > 0) return Printable.NO_SUCH_PAGE;
                Graphics2D g2 = (Graphics2D) graphics;
                g2.translate(pageFormat.getImageableX() + 40, pageFormat.getImageableY() + 20);
                ticketPanel.printAll(g2);
                return Printable.PAGE_EXISTS;
            });
            if (job.printDialog()) {
                try { job.print(); } catch (Exception ex) { showError(ex); }
            }
        });

        btnClose.addActionListener(ev -> dialog.dispose());
        footer.add(btnPrint);
        footer.add(btnClose);

        dialog.add(scroll, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private static class TicketPaperPanel extends JPanel {
        private int numVente;
        private String dateStr, nomClient, caissier;
        private List<LigneVente> lignes;
        private double total, recu, monnaie;

        public TicketPaperPanel(int numVente, String dateStr, String nomClient, String caissier,
                                List<LigneVente> lignes, double total, double recu, double monnaie) {
            this.numVente = numVente;
            this.dateStr = dateStr;
            this.nomClient = nomClient;
            this.caissier = caissier;
            this.lignes = lignes;
            this.total = total;
            this.recu = recu;
            this.monnaie = monnaie;
            int height = 430 + (lignes.size() * 24);
            setPreferredSize(new Dimension(330, height));
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int y = 24;

            g2.setColor(new Color(203, 213, 225));
            g2.drawRect(0, 0, w - 1, getHeight() - 1);

            g2.setColor(new Color(13, 148, 136));
            g2.fillRoundRect(w / 2 - 14, y, 28, 28, 6, 6);
            g2.setColor(Color.WHITE);
            g2.fillRect(w / 2 - 3, y + 6, 6, 16);
            g2.fillRect(w / 2 - 8, y + 11, 16, 6);
            y += 46;

            g2.setColor(new Color(15, 23, 42));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 17));
            drawCentered(g2, "PHARMACIE CENTRALE", w, y);
            y += 18;

            g2.setColor(new Color(100, 116, 139));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            drawCentered(g2, "MARRAKECH — Maroc", w, y);
            y += 15;
            drawCentered(g2, "Tél : +212 7 06 71 10 76", w, y);
            y += 18;

            drawDashedLine(g2, 16, w - 16, y);
            y += 20;

            g2.setColor(new Color(30, 41, 59));
            g2.setFont(new Font("Monospaced", Font.BOLD, 12));
            g2.drawString("TICKET N° : #" + String.format("%05d", numVente), 18, y);
            y += 17;
            g2.setFont(new Font("Monospaced", Font.PLAIN, 11));
            g2.drawString("Date      : " + dateStr, 18, y);
            y += 16;
            g2.drawString("Client    : " + nomClient, 18, y);
            y += 16;
            g2.drawString("Caissier  : " + caissier.toUpperCase(), 18, y);
            y += 16;

            drawDashedLine(g2, 16, w - 16, y);
            y += 18;

            g2.setFont(new Font("Monospaced", Font.BOLD, 11));
            g2.drawString("ARTICLE", 18, y);
            g2.drawString("QTE", 175, y);
            g2.drawString("TOTAL", 245, y);
            y += 10;
            g2.setColor(new Color(203, 213, 225));
            g2.drawLine(18, y, w - 18, y);
            y += 18;

            g2.setColor(new Color(15, 23, 42));
            g2.setFont(new Font("Monospaced", Font.PLAIN, 11));
            for (LigneVente lv : lignes) {
                String nom = lv.getNomMed().length() > 19 ? lv.getNomMed().substring(0, 19) + "." : lv.getNomMed();
                g2.drawString(nom, 18, y);
                g2.drawString("x" + lv.getQteVendue(), 178, y);
                String st = String.format("%.2f DH", lv.getSousTotal());
                int stW = g2.getFontMetrics().stringWidth(st);
                g2.drawString(st, w - 18 - stW, y);
                y += 22;
            }

            drawDashedLine(g2, 16, w - 16, y);
            y += 24;

            g2.setColor(new Color(240, 253, 250));
            g2.fillRoundRect(16, y - 16, w - 32, 34, 8, 8);
            g2.setColor(new Color(13, 148, 136));
            g2.drawRoundRect(16, y - 16, w - 32, 34, 8, 8);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2.drawString("TOTAL PAYÉ :", 26, y + 6);
            String totStr = String.format("%.2f DH", total);
            int totW = g2.getFontMetrics().stringWidth(totStr);
            g2.drawString(totStr, w - 26 - totW, y + 6);
            y += 30;

            g2.setColor(new Color(71, 85, 105));
            g2.setFont(new Font("Monospaced", Font.PLAIN, 11));
            g2.drawString("Espèces reçues :", 24, y);
            String recuStr = String.format("%.2f DH", recu);
            g2.drawString(recuStr, w - 24 - g2.getFontMetrics().stringWidth(recuStr), y);
            y += 16;
            g2.drawString("Monnaie rendue :", 24, y);
            String monStr = String.format("%.2f DH", monnaie);
            g2.drawString(monStr, w - 24 - g2.getFontMetrics().stringWidth(monStr), y);
            y += 24;

            g2.setColor(new Color(30, 41, 59));
            int[] bars = {2, 1, 3, 1, 2, 4, 1, 2, 1, 3, 2, 1, 4, 1, 2, 2, 1, 3, 1, 2, 3, 1, 2, 1, 2, 3, 1, 2};
            int totalBarcodeW = 0;
            for (int b : bars) totalBarcodeW += b * 2 + 2;
            totalBarcodeW -= 2;

            int bx = (w - totalBarcodeW) / 2;
            for (int i = 0; i < bars.length; i++) {
                if (i % 2 == 0) g2.fillRect(bx, y, bars[i] * 2, 28);
                bx += bars[i] * 2 + 2;
            }
            y += 42;

            g2.setFont(new Font("Monospaced", Font.PLAIN, 10));
            g2.setColor(new Color(100, 116, 139));
            drawCentered(g2, "*000" + numVente + "PHARMACIE*", w, y);
            y += 18;
            g2.setFont(new Font("Segoe UI", Font.ITALIC, 11));
            drawCentered(g2, "Prompt rétablissement — Merci !", w, y);
        }

        private void drawCentered(Graphics2D g2, String text, int width, int y) {
            int tw = g2.getFontMetrics().stringWidth(text);
            g2.drawString(text, (width - tw) / 2, y);
        }

        private void drawDashedLine(Graphics2D g2, int x1, int x2, int y) {
            Stroke old = g2.getStroke();
            g2.setColor(new Color(148, 163, 184));
            g2.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{4}, 0));
            g2.drawLine(x1, y, x2, y);
            g2.setStroke(old);
        }
    }

    private JPanel createMedicamentPanel() {
        JPanel p = new JPanel(new BorderLayout(18, 0));
        p.setOpaque(false);

        GlassCard left = new GlassCard("Fiche Médicament & Étiquette");
        left.setPreferredSize(new Dimension(345, 0));

        JPanel form = new JPanel(new GridLayout(14, 1, 0, 3));
        form.setOpaque(false);

        JPanel eanRow = new JPanel(new BorderLayout(5, 0));
        eanRow.setOpaque(false);
        JButton btnGenEan = createNeonButton("EAN-13", ACCENT_CYAN);
        btnGenEan.addActionListener(e -> {
            Random r = new Random();
            String ean = "611" + String.format("%010d", Math.abs(r.nextLong() % 10000000000L));
            txtMedCode.setText(ean);
            showToast("Code EAN-13 généré : " + ean, ACCENT_CYAN);
        });
        eanRow.add(txtMedCode, BorderLayout.CENTER);
        eanRow.add(btnGenEan, BorderLayout.EAST);

        form.add(new JLabel("Code-Barres (EAN-13) :")); form.add(eanRow);
        form.add(new JLabel("Nom du médicament :")); form.add(txtMedNom);
        form.add(new JLabel("Description / Dosage :")); form.add(txtMedDesc);
        form.add(new JLabel("Prix Unitaire (DH) :")); form.add(txtMedPrix);
        form.add(new JLabel("Quantité en Stock :")); form.add(txtMedStock);
        form.add(new JLabel("Seuil Minimal d'alerte :")); form.add(txtMedSeuil);
        form.add(new JLabel("Date d'expiration (AAAA-MM-JJ) :")); form.add(txtMedExp);

        JPanel btns = new JPanel(new GridLayout(2, 2, 6, 6));
        btns.setOpaque(false);
        btns.setBorder(new EmptyBorder(10, 0, 0, 0));
        JButton btnAdd = createNeonButton("Ajouter", ACCENT_EMERALD);
        JButton btnEdit = createNeonButton("Modifier", ACCENT_AMBER);
        JButton btnDel = createNeonButton("Supprimer", ACCENT_ROSE);
        JButton btnLabel = createNeonButton("Étiquette Code-Barres", ACCENT_VIOLET);
        btns.add(btnAdd); btns.add(btnEdit); btns.add(btnDel); btns.add(btnLabel);

        btnLabel.addActionListener(e -> {
            String nom = txtMedNom.getText().trim();
            String code = txtMedCode.getText().trim();
            String prix = txtMedPrix.getText().trim();
            if (nom.isEmpty() || code.isEmpty()) {
                showToast("Sélectionnez un médicament avec un code-barres", ACCENT_AMBER);
                return;
            }
            afficherEtiquetteCodeBarre(nom, code, prix);
        });

        left.add(form, BorderLayout.NORTH);
        left.add(btns, BorderLayout.SOUTH);

        GlassCard right = new GlassCard("Catalogue des Médicaments");
        JPanel topTools = new JPanel(new BorderLayout());
        topTools.setOpaque(false);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBar.setOpaque(false);
        JButton btnSearch = createNeonButton("Rechercher", ACCENT_CYAN);
        searchBar.add(new JLabel("Filtre :")); searchBar.add(txtMedSearch); searchBar.add(btnSearch);

        JButton btnExport = createNeonButton("Exporter CSV", new Color(22, 163, 74));
        btnExport.addActionListener(e -> exporterTableCSV(modelMeds, "catalogue_medicaments.csv"));

        topTools.add(searchBar, BorderLayout.WEST);
        topTools.add(btnExport, BorderLayout.EAST);

        tableMeds.getSelectionModel().addListSelectionListener(e -> {
            int row = tableMeds.getSelectedRow();
            if (row >= 0) {
                txtMedCode.setText(String.valueOf(modelMeds.getValueAt(row, 1)));
                txtMedNom.setText(modelMeds.getValueAt(row, 2).toString());
                txtMedDesc.setText(String.valueOf(modelMeds.getValueAt(row, 3)));
                txtMedPrix.setText(modelMeds.getValueAt(row, 4).toString());
                txtMedStock.setText(modelMeds.getValueAt(row, 5).toString());
                txtMedSeuil.setText(modelMeds.getValueAt(row, 6).toString());
                txtMedExp.setText(String.valueOf(modelMeds.getValueAt(row, 7)));
            }
        });

        btnAdd.addActionListener(e -> {
            try {
                medDAO.ajouter(new Medicament(0, txtMedCode.getText().trim(), txtMedNom.getText(), txtMedDesc.getText(),
                        Double.parseDouble(txtMedPrix.getText()), Integer.parseInt(txtMedStock.getText()),
                        Integer.parseInt(txtMedSeuil.getText()), txtMedExp.getText().trim()));
                vaDAO.logAction(currentUser.getLogin(), "AJOUT_MED", "Médicament ajouté : " + txtMedNom.getText());
                refreshAll();
                showToast("Médicament ajouté au catalogue", ACCENT_EMERALD);
            } catch (Exception ex) { showError(ex); }
        });
        btnEdit.addActionListener(e -> {
            int row = tableMeds.getSelectedRow();
            if (row < 0) return;
            try {
                medDAO.modifier(new Medicament((int) modelMeds.getValueAt(row, 0), txtMedCode.getText().trim(), txtMedNom.getText(), txtMedDesc.getText(),
                        Double.parseDouble(txtMedPrix.getText()), Integer.parseInt(txtMedStock.getText()),
                        Integer.parseInt(txtMedSeuil.getText()), txtMedExp.getText().trim()));
                vaDAO.logAction(currentUser.getLogin(), "MODIF_MED", "Médicament modifié : " + txtMedNom.getText());
                refreshAll();
                showToast("Médicament mis à jour", ACCENT_AMBER);
            } catch (Exception ex) { showError(ex); }
        });
        btnDel.addActionListener(e -> {
            int row = tableMeds.getSelectedRow();
            if (row < 0) return;
            try {
                String nom = modelMeds.getValueAt(row, 2).toString();
                medDAO.supprimer((int) modelMeds.getValueAt(row, 0));
                vaDAO.logAction(currentUser.getLogin(), "SUPPR_MED", "Médicament supprimé : " + nom);
                refreshAll();
                showToast("Médicament supprimé", ACCENT_ROSE);
            } catch (Exception ex) { showError(ex); }
        });
        btnSearch.addActionListener(e -> {
            try { fillMedsTable(medDAO.rechercher(txtMedSearch.getText().trim())); } catch (Exception ex) { showError(ex); }
        });

        right.add(topTools, BorderLayout.NORTH);
        right.add(new JScrollPane(tableMeds), BorderLayout.CENTER);

        p.add(left, BorderLayout.WEST);
        p.add(right, BorderLayout.CENTER);
        return p;
    }

    private void afficherEtiquetteCodeBarre(String nom, String code, String prix) {
        JDialog d = new JDialog(this, "Étiquette Produit — " + nom, true);
        d.setSize(340, 240);
        d.setLocationRelativeTo(this);
        JPanel sticker = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                g2.setColor(Color.WHITE);
                g2.fillRect(0, 0, w, getHeight());
                g2.setColor(new Color(15, 23, 42));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                g2.drawString(nom.toUpperCase(), 24, 34);
                g2.setColor(new Color(13, 148, 136));
                g2.drawString(prix + " DH", w - 95, 34);

                g2.setColor(Color.BLACK);
                int bx = 35;
                for (int i = 0; i < code.length(); i++) {
                    int digit = Character.getNumericValue(code.charAt(i));
                    int barW = (digit % 3) + 1;
                    g2.fillRect(bx, 52, barW * 2, 55);
                    bx += barW * 2 + 4;
                }
                g2.setFont(new Font("Monospaced", Font.BOLD, 13));
                g2.drawString(code, 75, 128);
            }
        };
        d.add(sticker);
        d.setVisible(true);
    }

    private JPanel createApproPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);

        GlassCard card = new GlassCard("Réception de Commande Fournisseur (Entrée de Stock)");
        JPanel form = new JPanel(new GridLayout(4, 2, 14, 14));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(10, 10, 10, 10));
        form.add(new JLabel("Fournisseur :")); form.add(cbApproFourn);
        form.add(new JLabel("Médicament reçu :")); form.add(cbApproMed);
        form.add(new JLabel("Quantité reçue :")); form.add(txtApproQte);
        JButton btnSave = createNeonButton("Valider la réception & Augmenter le stock", ACCENT_EMERALD);
        form.add(new JLabel("")); form.add(btnSave);

        btnSave.addActionListener(e -> {
            Fournisseur f = (Fournisseur) cbApproFourn.getSelectedItem();
            Medicament m = (Medicament) cbApproMed.getSelectedItem();
            if (f == null || m == null) return;
            try {
                int qte = Integer.parseInt(txtApproQte.getText().trim());
                if (qte <= 0) throw new IllegalArgumentException("La quantité doit être supérieure à 0");
                vaDAO.enregistrerAppro(f.getIdFournisseur(), m.getIdMed(), qte);
                vaDAO.logAction(currentUser.getLogin(), "APPROVISIONNEMENT", "+" + qte + " " + m.getNomMed() + " (Fourn: " + f.getNomFournisseur() + ")");
                refreshAll();
                showToast("Stock mis à jour (+" + qte + " unités)", ACCENT_EMERALD);
            } catch (Exception ex) { showError(ex); }
        });

        card.add(form, BorderLayout.NORTH);
        p.add(card, BorderLayout.NORTH);
        return p;
    }

    private JPanel createClientPanel() {
        JPanel p = new JPanel(new BorderLayout(18, 0));
        p.setOpaque(false);

        GlassCard left = new GlassCard("Fiche Patient / Client");
        left.setPreferredSize(new Dimension(310, 0));
        JPanel form = new JPanel(new GridLayout(4, 1, 0, 6));
        form.setOpaque(false);
        form.add(new JLabel("Nom du client :")); form.add(txtCliNom);
        form.add(new JLabel("Téléphone :")); form.add(txtCliTel);

        JPanel btns = new JPanel(new GridLayout(1, 3, 6, 0));
        btns.setOpaque(false);
        btns.setBorder(new EmptyBorder(12, 0, 0, 0));
        JButton btnAdd = createNeonButton("Ajouter", ACCENT_EMERALD), btnEdit = createNeonButton("Modifier", ACCENT_AMBER), btnDel = createNeonButton("Supprimer", ACCENT_ROSE);
        btns.add(btnAdd); btns.add(btnEdit); btns.add(btnDel);

        left.add(form, BorderLayout.NORTH);
        left.add(btns, BorderLayout.SOUTH);

        GlassCard right = new GlassCard("Base de Données Patients");
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBar.setOpaque(false);
        JButton btnSearch = createNeonButton("Rechercher", ACCENT_CYAN);
        searchBar.add(new JLabel("Nom/Tél :")); searchBar.add(txtCliSearch); searchBar.add(btnSearch);

        tableClients.getSelectionModel().addListSelectionListener(e -> {
            int row = tableClients.getSelectedRow();
            if (row >= 0) {
                txtCliNom.setText(modelClients.getValueAt(row, 1).toString());
                txtCliTel.setText(String.valueOf(modelClients.getValueAt(row, 2)));
            }
        });

        btnAdd.addActionListener(e -> { try { clientDAO.ajouter(new Client(0, txtCliNom.getText(), txtCliTel.getText())); refreshAll(); showToast("Client ajouté", ACCENT_EMERALD); } catch (Exception ex) { showError(ex); } });
        btnEdit.addActionListener(e -> { int r = tableClients.getSelectedRow(); if (r >= 0) try { clientDAO.modifier(new Client((int) modelClients.getValueAt(r, 0), txtCliNom.getText(), txtCliTel.getText())); refreshAll(); showToast("Client modifié", ACCENT_AMBER); } catch (Exception ex) { showError(ex); } });
        btnDel.addActionListener(e -> { int r = tableClients.getSelectedRow(); if (r >= 0) try { clientDAO.supprimer((int) modelClients.getValueAt(r, 0)); refreshAll(); showToast("Client supprimé", ACCENT_ROSE); } catch (Exception ex) { showError(ex); } });
        btnSearch.addActionListener(e -> { try { fillClientsTable(clientDAO.rechercher(txtCliSearch.getText().trim())); } catch (Exception ex) { showError(ex); } });

        right.add(searchBar, BorderLayout.NORTH);
        right.add(new JScrollPane(tableClients), BorderLayout.CENTER);

        p.add(left, BorderLayout.WEST);
        p.add(right, BorderLayout.CENTER);
        return p;
    }

    private JPanel createFournisseurPanel() {
        JPanel p = new JPanel(new BorderLayout(18, 0));
        p.setOpaque(false);

        GlassCard left = new GlassCard("Fiche Fournisseur");
        left.setPreferredSize(new Dimension(310, 0));
        JPanel form = new JPanel(new GridLayout(6, 1, 0, 6));
        form.setOpaque(false);
        form.add(new JLabel("Nom du laboratoire / fournisseur :")); form.add(txtFournNom);
        form.add(new JLabel("Téléphone :")); form.add(txtFournTel);
        form.add(new JLabel("Adresse / Ville :")); form.add(txtFournAdr);

        JPanel btns = new JPanel(new GridLayout(1, 3, 6, 0));
        btns.setOpaque(false);
        btns.setBorder(new EmptyBorder(12, 0, 0, 0));
        JButton btnAdd = createNeonButton("Ajouter", ACCENT_EMERALD), btnEdit = createNeonButton("Modifier", ACCENT_AMBER), btnDel = createNeonButton("Supprimer", ACCENT_ROSE);
        btns.add(btnAdd); btns.add(btnEdit); btns.add(btnDel);

        left.add(form, BorderLayout.NORTH);
        left.add(btns, BorderLayout.SOUTH);

        GlassCard right = new GlassCard("Laboratoires & Grossistes");
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBar.setOpaque(false);
        JButton btnSearch = createNeonButton("Rechercher", ACCENT_CYAN);
        searchBar.add(new JLabel("Recherche :")); searchBar.add(txtFournSearch); searchBar.add(btnSearch);

        tableFourn.getSelectionModel().addListSelectionListener(e -> {
            int row = tableFourn.getSelectedRow();
            if (row >= 0) {
                txtFournNom.setText(modelFourn.getValueAt(row, 1).toString());
                txtFournTel.setText(modelFourn.getValueAt(row, 2).toString());
                txtFournAdr.setText(String.valueOf(modelFourn.getValueAt(row, 3)));
            }
        });

        btnAdd.addActionListener(e -> { try { fournDAO.ajouter(new Fournisseur(0, txtFournNom.getText(), txtFournTel.getText(), txtFournAdr.getText())); refreshAll(); showToast("Fournisseur ajouté", ACCENT_EMERALD); } catch (Exception ex) { showError(ex); } });
        btnEdit.addActionListener(e -> { int r = tableFourn.getSelectedRow(); if (r >= 0) try { fournDAO.modifier(new Fournisseur((int) modelFourn.getValueAt(r, 0), txtFournNom.getText(), txtFournTel.getText(), txtFournAdr.getText())); refreshAll(); showToast("Fournisseur modifié", ACCENT_AMBER); } catch (Exception ex) { showError(ex); } });
        btnDel.addActionListener(e -> { int r = tableFourn.getSelectedRow(); if (r >= 0) try { fournDAO.supprimer((int) modelFourn.getValueAt(r, 0)); refreshAll(); showToast("Fournisseur supprimé", ACCENT_ROSE); } catch (Exception ex) { showError(ex); } });
        btnSearch.addActionListener(e -> { try { fillFournTable(fournDAO.rechercher(txtFournSearch.getText().trim())); } catch (Exception ex) { showError(ex); } });

        right.add(searchBar, BorderLayout.NORTH);
        right.add(new JScrollPane(tableFourn), BorderLayout.CENTER);

        p.add(left, BorderLayout.WEST);
        p.add(right, BorderLayout.CENTER);
        return p;
    }

    private JPanel createUsersPanel() {
        JPanel p = new JPanel(new BorderLayout(18, 0));
        p.setOpaque(false);

        GlassCard left = new GlassCard("Gestion des Accès");
        left.setPreferredSize(new Dimension(330, 0));
        JPanel form = new JPanel(new GridLayout(6, 1, 0, 6));
        form.setOpaque(false);
        form.add(new JLabel("Identifiant de connexion :")); form.add(txtUserLogin);
        form.add(new JLabel("Mot de passe (vide = inchangé) :")); form.add(txtUserPass);
        txtUserPass.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true; showCapsLock: false");
        form.add(new JLabel("Rôle système :")); form.add(cbUserRole);

        JPanel btns = new JPanel(new GridLayout(1, 3, 6, 0));
        btns.setOpaque(false);
        btns.setBorder(new EmptyBorder(12, 0, 0, 0));
        JButton btnAdd = createNeonButton("Créer", ACCENT_EMERALD);
        JButton btnEdit = createNeonButton("Modifier", ACCENT_AMBER);
        JButton btnDel = createNeonButton("Supprimer", ACCENT_ROSE);
        btns.add(btnAdd); btns.add(btnEdit); btns.add(btnDel);

        tableUsers.getSelectionModel().addListSelectionListener(e -> {
            int row = tableUsers.getSelectedRow();
            if (row >= 0) {
                txtUserLogin.setText(modelUsers.getValueAt(row, 1).toString());
                txtUserPass.setText("");
                cbUserRole.setSelectedItem(modelUsers.getValueAt(row, 2).toString().toUpperCase());
            }
        });

        btnAdd.addActionListener(e -> {
            String login = txtUserLogin.getText().trim();
            String pass = new String(txtUserPass.getPassword()).trim();
            String role = (String) cbUserRole.getSelectedItem();
            if (login.isEmpty() || pass.isEmpty()) {
                showToast("Remplissez l'identifiant et le mot de passe", ACCENT_AMBER);
                return;
            }
            try {
                userDAO.ajouter(login, pass, role);
                vaDAO.logAction(currentUser.getLogin(), "CREATION_COMPTE", "Nouveau compte : " + login + " (" + role + ")");
                txtUserLogin.setText("");
                txtUserPass.setText("");
                refreshAll();
                showToast("Compte créé : " + login, ACCENT_EMERALD);
            } catch (Exception ex) { showError(ex); }
        });

        btnEdit.addActionListener(e -> {
            int row = tableUsers.getSelectedRow();
            if (row < 0) return;
            int idU = (int) modelUsers.getValueAt(row, 0);
            String login = txtUserLogin.getText().trim();
            String pass = new String(txtUserPass.getPassword()).trim();
            String role = (String) cbUserRole.getSelectedItem();
            try {
                userDAO.modifier(idU, login, pass, role);
                vaDAO.logAction(currentUser.getLogin(), "MODIF_COMPTE", "Compte modifié : " + login + " (" + role + ")");
                txtUserPass.setText("");
                refreshAll();
                showToast("Utilisateur modifié", ACCENT_AMBER);
            } catch (Exception ex) { showError(ex); }
        });

        btnDel.addActionListener(e -> {
            int row = tableUsers.getSelectedRow();
            if (row < 0) return;
            int idU = (int) modelUsers.getValueAt(row, 0);
            if (idU == currentUser.getIdUser()) {
                showToast("Impossible de supprimer votre compte actif", ACCENT_ROSE);
                return;
            }
            try {
                userDAO.supprimer(idU);
                refreshAll();
                showToast("Utilisateur supprimé", ACCENT_ROSE);
            } catch (Exception ex) { showError(ex); }
        });

        left.add(form, BorderLayout.NORTH);
        left.add(btns, BorderLayout.SOUTH);

        GlassCard right = new GlassCard("Équipe & Comptes Autorisés");
        tableUsers.getColumnModel().getColumn(2).setCellRenderer(new PillBadgeRenderer());
        right.add(new JScrollPane(tableUsers), BorderLayout.CENTER);

        p.add(left, BorderLayout.WEST);
        p.add(right, BorderLayout.CENTER);
        return p;
    }

    private JPanel createLogsPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setOpaque(false);

        GlassCard card = new GlassCard("Journal d'Audit & Sauvegarde Base de Données");
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        topBar.setOpaque(false);

        JButton btnBackup = createNeonButton("Exporter Sauvegarde Complète (.SQL)", ACCENT_VIOLET);
        btnBackup.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new File("backup_pharmacie_" + LocalDate.now() + ".sql"));
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    vaDAO.exporterBackupSQL(fc.getSelectedFile());
                    vaDAO.logAction(currentUser.getLogin(), "BACKUP_SQL", "Export sauvegarde : " + fc.getSelectedFile().getName());
                    refreshAll();
                    showToast("Sauvegarde SQL exportée avec succès", ACCENT_VIOLET);
                } catch (Exception ex) { showError(ex); }
            }
        });
        topBar.add(btnBackup);

        card.add(topBar, BorderLayout.NORTH);
        card.add(new JScrollPane(createStyledTable(modelLogs)), BorderLayout.CENTER);
        p.add(card, BorderLayout.CENTER);
        return p;
    }

    private static class AuroraStockChart extends JPanel {
        private List<Medicament> meds = new ArrayList<>();

        public AuroraStockChart() { setOpaque(false); }

        public void setData(List<Medicament> meds) {
            this.meds = meds;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (meds == null || meds.isEmpty()) return;

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();
            int padLeft = 38, padBottom = 36, padTop = 24, padRight = 22;
            int chartW = w - padLeft - padRight;
            int chartH = h - padTop - padBottom;

            int count = Math.min(meds.size(), 8);
            int maxStock = 10;
            for (int i = 0; i < count; i++) maxStock = Math.max(maxStock, meds.get(i).getQteStock());

            g2.setColor(new Color(148, 163, 184, 35));
            for (int step = 0; step <= 4; step++) {
                int gy = padTop + (chartH * step / 4);
                g2.drawLine(padLeft, gy, padLeft + chartW, gy);
            }

            if (count < 2) return;

            double[] px = new double[count];
            double[] py = new double[count];
            for (int i = 0; i < count; i++) {
                px[i] = padLeft + (double) i / (count - 1) * chartW;
                py[i] = padTop + chartH - ((double) meds.get(i).getQteStock() / maxStock * (chartH - 12));
            }

            Path2D.Double curve = new Path2D.Double();
            curve.moveTo(px[0], py[0]);
            for (int i = 0; i < count - 1; i++) {
                double midX = (px[i] + px[i + 1]) / 2.0;
                curve.curveTo(midX, py[i], midX, py[i + 1], px[i + 1], py[i + 1]);
            }

            Path2D.Double area = (Path2D.Double) curve.clone();
            area.lineTo(px[count - 1], padTop + chartH);
            area.lineTo(px[0], padTop + chartH);
            area.closePath();

            g2.setPaint(new GradientPaint(0, padTop, new Color(16, 185, 129, 95), 0, padTop + chartH, new Color(6, 182, 212, 5)));
            g2.fill(area);

            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setPaint(new GradientPaint(padLeft, 0, ACCENT_EMERALD, padLeft + chartW, 0, ACCENT_CYAN));
            g2.draw(curve);

            for (int i = 0; i < count; i++) {
                Medicament m = meds.get(i);
                boolean critical = m.getQteStock() <= m.getSeuilMin();
                Color dotCol = critical ? ACCENT_ROSE : ACCENT_EMERALD;

                g2.setColor(new Color(dotCol.getRed(), dotCol.getGreen(), dotCol.getBlue(), 70));
                g2.fillOval((int) px[i] - 8, (int) py[i] - 8, 16, 16);
                g2.setColor(dotCol);
                g2.fillOval((int) px[i] - 4, (int) py[i] - 4, 8, 8);

                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                String val = String.valueOf(m.getQteStock());
                g2.drawString(val, (int) px[i] - g2.getFontMetrics().stringWidth(val) / 2, (int) py[i] - 11);

                g2.setColor(TEXT_SUB);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                String label = m.getNomMed().length() > 8 ? m.getNomMed().substring(0, 8) + "." : m.getNomMed();
                g2.drawString(label, (int) px[i] - g2.getFontMetrics().stringWidth(label) / 2, padTop + chartH + 18);
            }
        }
    }

    private static class TopVentesChartPanel extends JPanel {
        private Map<String, Integer> topData = new LinkedHashMap<>();

        public TopVentesChartPanel() { setOpaque(false); }

        public void setData(Map<String, Integer> data) {
            this.topData = data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (topData == null || topData.isEmpty()) {
                g2.setColor(TEXT_SUB);
                g2.setFont(new Font("Segoe UI", Font.ITALIC, 13));
                g2.drawString("Aucune vente enregistrée pour le moment.", 30, getHeight() / 2);
                return;
            }

            int w = getWidth(), h = getHeight();
            int padLeft = 135, padRight = 70, padTop = 18, padBottom = 18;
            int chartW = w - padLeft - padRight;
            int chartH = h - padTop - padBottom;

            int maxVal = 1;
            for (int v : topData.values()) maxVal = Math.max(maxVal, v);

            int rowH = chartH / Math.max(topData.size(), 5);
            int barH = Math.min(22, rowH - 8);
            int idx = 0;

            Color[] palette = {ACCENT_CYAN, ACCENT_VIOLET, ACCENT_EMERALD, ACCENT_AMBER, ACCENT_ROSE};

            for (Map.Entry<String, Integer> entry : topData.entrySet()) {
                int y = padTop + idx * rowH + (rowH - barH) / 2;
                int bw = (int) ((double) entry.getValue() / maxVal * chartW);

                g2.setColor(TEXT_MAIN);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                String name = entry.getKey().length() > 16 ? entry.getKey().substring(0, 16) + "." : entry.getKey();
                g2.drawString(name, 10, y + barH - 5);

                g2.setColor(new Color(148, 163, 184, 30));
                g2.fillRoundRect(padLeft, y, chartW, barH, 12, 12);

                Color c = palette[idx % palette.length];
                g2.setColor(c);
                g2.fillRoundRect(padLeft, y, Math.max(10, bw), barH, 12, 12);

                g2.drawString(entry.getValue() + " vendus", padLeft + bw + 8, y + barH - 5);
                idx++;
            }
        }
    }

    private static class PillBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            String text = value == null ? "" : value.toString();
            JLabel lbl = new JLabel(text, SwingConstants.CENTER) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    Color badgeCol = ACCENT_EMERALD;
                    if (text.contains("CRITIQUE") || text.contains("EXPIRÉ")) badgeCol = ACCENT_ROSE;
                    else if (text.contains("Expire")) badgeCol = ACCENT_AMBER;
                    else if (text.equalsIgnoreCase("ADMIN")) badgeCol = ACCENT_VIOLET;
                    else if (text.equalsIgnoreCase("VENDEUR")) badgeCol = ACCENT_CYAN;

                    g2.setColor(new Color(badgeCol.getRed(), badgeCol.getGreen(), badgeCol.getBlue(), 45));
                    g2.fillRoundRect(6, 4, getWidth() - 12, getHeight() - 8, 14, 14);
                    setForeground(badgeCol);
                    super.paintComponent(g);
                }
            };
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
            lbl.setOpaque(true);
            lbl.setBackground(isSelected ? table.getSelectionBackground() : (row % 2 == 0 ? BG_SURFACE : BG_ELEVATED));
            return lbl;
        }
    }

    private static class GlassCard extends JPanel {
        public GlassCard(String title) {
            setLayout(new BorderLayout(0, 12));
            setOpaque(false);
            setBorder(new EmptyBorder(14, 16, 14, 16));
            JLabel titleLbl = new JLabel(title);
            titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
            titleLbl.setForeground(TEXT_MAIN);
            add(titleLbl, BorderLayout.NORTH);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(BG_SURFACE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.setColor(BORDER_GLOW);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            super.paintComponent(g);
        }
    }

    private JButton createNeonButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderWidth: 0");
        return b;
    }

    private static JTable createStyledTable(DefaultTableModel model) {
        JTable t = new JTable(model) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row) && !(renderer instanceof PillBadgeRenderer)) {
                    c.setBackground(row % 2 == 0 ? BG_SURFACE : BG_ELEVATED);
                    c.setForeground(TEXT_MAIN);
                }
                return c;
            }
        };
        t.setRowHeight(30);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        t.setSelectionBackground(new Color(16, 185, 129, 70));
        t.setSelectionForeground(TEXT_MAIN);
        return t;
    }

    private static class NonEditableModel extends DefaultTableModel {
        public NonEditableModel(String[] cols) { super(cols, 0); }
        @Override public boolean isCellEditable(int row, int col) { return false; }
    }

    private void exporterTableCSV(DefaultTableModel model, String defaultName) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(defaultName));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (PrintWriter pw = new PrintWriter(new FileWriter(fc.getSelectedFile()))) {
                for (int c = 0; c < model.getColumnCount(); c++) {
                    pw.print(model.getColumnName(c) + (c < model.getColumnCount() - 1 ? ";" : ""));
                }
                pw.println();
                for (int r = 0; r < model.getRowCount(); r++) {
                    for (int c = 0; c < model.getColumnCount(); c++) {
                        pw.print(model.getValueAt(r, c) + (c < model.getColumnCount() - 1 ? ";" : ""));
                    }
                    pw.println();
                }
                showToast("Export CSV réussi : " + fc.getSelectedFile().getName(), ACCENT_EMERALD);
            } catch (Exception ex) { showError(ex); }
        }
    }

    private void updatePanierTable() {
        modelPanier.setRowCount(0);
        for (LigneVente lv : panier) {
            modelPanier.addRow(new Object[]{lv.getIdMed(), lv.getNomMed(), lv.getPrixUnitaire() + " DH", lv.getQteVendue(), String.format("%.2f DH", lv.getSousTotal())});
        }
        double net = calculerTotalAvecRemise();
        double ht = net / 1.07;
        double tva = net - ht;
        lblTotalVente.setText(String.format("%.2f DH", net));
        lblTvaInfo.setText(String.format("HT: %.2f DH  |  TVA (7%%): %.2f DH", ht, tva));
        calculerMonnaie();
    }

    private void refreshQuickFavorites() {
        quickFavoritesPanel.removeAll();
        int count = Math.min(4, allMedsCache.size());
        for (int i = 0; i < count; i++) {
            Medicament m = allMedsCache.get(i);
            JButton favBtn = createNeonButton("+ " + m.getNomMed(), new Color(30, 41, 59));
            favBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
            favBtn.setForeground(ACCENT_CYAN);
            favBtn.addActionListener(e -> {
                ajouterMedicamentAuPanier(m, 1);
                showToast("Ajout rapide : " + m.getNomMed(), ACCENT_CYAN);
            });
            quickFavoritesPanel.add(favBtn);
        }
        quickFavoritesPanel.revalidate();
        quickFavoritesPanel.repaint();
    }

    private void refreshAll() {
        try {
            double[] st = vaDAO.getStatsDashboard();
            lblNbMeds.setText(String.valueOf((int) st[0]));
            lblNbClients.setText(String.valueOf((int) st[1]));
            lblNbVentes.setText(String.valueOf((int) st[3]));
            lblCA.setText(String.format("%.2f DH", st[4]));
            lblRecetteJour.setText(String.format("%.2f DH", st[5]));

            List<Medicament> faibles = medDAO.getStockFaible();
            if (btnNavStock != null) btnNavStock.setBadgeCount(faibles.size());
            modelStockFaible.setRowCount(0);
            for (Medicament m : faibles) {
                modelStockFaible.addRow(new Object[]{m.getIdMed(), m.getNomMed(), m.getQteStock(), m.getSeuilMin(), "STOCK CRITIQUE"});
            }

            List<Medicament> perimes = medDAO.getProchesPeremption();
            modelPeremption.setRowCount(0);
            for (Medicament m : perimes) {
                long jours = ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(m.getDateExpiration()));
                String etat = jours <= 0 ? "EXPIRÉ (BLOQUÉ)" : "Expire dans " + jours + " j";
                modelPeremption.addRow(new Object[]{m.getNomMed(), m.getDateExpiration(), jours + " j", etat});
            }

            int totalAlertes = faibles.size() + perimes.size();
            if (totalAlertes > 0) {
                lblAlertBanner.setText("ALERTE OFFICINE :  " + faibles.size() + " médicament(s) en stock critique  •  " + perimes.size() + " médicament(s) proche(s) de péremption !");
            } else {
                lblAlertBanner.setText("STATUT OPTIMAL : Tous les stocks et dates d'expiration sont conformes.");
            }

            allMedsCache = medDAO.listerTout();
            stockChartPanel.setData(allMedsCache);
            topVentesChartPanel.setData(vaDAO.getTop5Vendus());
            fillMedsTable(allMedsCache);
            filtrerComboMeds();
            refreshQuickFavorites();
            cbApproMed.removeAllItems();
            for (Medicament m : allMedsCache) cbApproMed.addItem(m);

            allClientsCache = clientDAO.listerTout();
            fillClientsTable(allClientsCache);
            filtrerComboClients();

            List<Fournisseur> fourns = fournDAO.listerTout();
            fillFournTable(fourns);
            cbApproFourn.removeAllItems();
            for (Fournisseur f : fourns) cbApproFourn.addItem(f);

            modelHistVentes.setRowCount(0);
            for (Object[] r : vaDAO.listerVentes()) modelHistVentes.addRow(r);

            modelUsers.setRowCount(0);
            for (Utilisateur u : userDAO.listerTout()) {
                modelUsers.addRow(new Object[]{u.getIdUser(), u.getLogin(), u.getRole()});
            }

            modelLogs.setRowCount(0);
            for (Object[] l : vaDAO.listerLogs()) modelLogs.addRow(l);
        } catch (Exception ex) { showError(ex); }
    }

    private void fillMedsTable(List<Medicament> list) {
        modelMeds.setRowCount(0);
        for (Medicament m : list) {
            modelMeds.addRow(new Object[]{
                    m.getIdMed(), m.getCodeBarre(), m.getNomMed(), m.getDescription(),
                    m.getPrixUnitaire(), m.getQteStock(), m.getSeuilMin(), m.getDateExpiration()
            });
        }
    }

    private void fillClientsTable(List<Client> list) {
        modelClients.setRowCount(0);
        for (Client c : list) modelClients.addRow(new Object[]{c.getIdClient(), c.getNomClient(), c.getTelClient()});
    }

    private void fillFournTable(List<Fournisseur> list) {
        modelFourn.setRowCount(0);
        for (Fournisseur f : list) modelFourn.addRow(new Object[]{f.getIdFournisseur(), f.getNomFournisseur(), f.getTelFournisseur(), f.getAdresseFourn()});
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
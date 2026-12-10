package view;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatDarkLaf;
import dao.UtilisateurDAO;
import model.Utilisateur;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

public class LoginFrame extends JFrame {
    private JTextField txtLogin = new JTextField();
    private JPasswordField txtPass = new JPasswordField();
    private UtilisateurDAO userDAO = new UtilisateurDAO();

    public LoginFrame() {
        try {
            FlatDarkLaf.setup();
            UIManager.put("Component.arc", 12);
            UIManager.put("TextComponent.arc", 12);
            UIManager.put("Button.arc", 12);
        } catch (Exception ignored) {}

        setTitle("PharmaCore — Gestion de pharmacie");
        setIconImage(createHexPulseIcon(32));
        setSize(450, 560);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(9, 13, 22), getWidth(), getHeight(), new Color(15, 32, 42)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setPaint(new RadialGradientPaint(new Point2D.Float(getWidth() * 0.8f, getHeight() * 0.2f), 220f,
                        new float[]{0f, 1f}, new Color[]{new Color(16, 185, 129, 35), new Color(16, 185, 129, 0)}));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(17, 24, 39, 235));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
                g2.setColor(new Color(45, 62, 92));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(370, 460));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(32, 34, 32, 34));

        JPanel logoContainer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        logoContainer.setOpaque(false);
        logoContainer.add(createPharmaProLogo(64));

        JLabel title = new JLabel("PharmaCore", SwingConstants.CENTER);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Gestion de pharmacie", SwingConstants.CENTER);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(148, 163, 184));

        JLabel lblUser = new JLabel("Identifiant");
        lblUser.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUser.setForeground(new Color(203, 213, 225));
        lblUser.setMaximumSize(new Dimension(300, 20));

        txtLogin.setMaximumSize(new Dimension(300, 42));
        txtLogin.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtLogin.setText("Abdelhamid");
        txtLogin.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Entrez votre identifiant...");
        txtLogin.putClientProperty(FlatClientProperties.STYLE, ""
                + "focusWidth: 0;"
                + "innerFocusWidth: 0;"
                + "focusedBorderColor: #334155;"
                + "hoverBorderColor: #475569;");

        txtLogin.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                SwingUtilities.invokeLater(() -> {
                    int len = txtLogin.getText().length();
                    txtLogin.select(len, len);
                });
            }
        });

        JLabel lblPass = new JLabel("Mot de passe");
        lblPass.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPass.setForeground(new Color(203, 213, 225));
        lblPass.setMaximumSize(new Dimension(300, 20));

        txtPass.setMaximumSize(new Dimension(300, 42));
        txtPass.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPass.setText("admin123");
        txtPass.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "••••••••");
        txtPass.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true; showCapsLock: false");

        JButton btnLogin = new JButton("Se connecter") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(16, 185, 129), getWidth(), 0, new Color(6, 182, 212)));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                super.paintComponent(g);
            }
        };
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogin.setMaximumSize(new Dimension(300, 44));
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setContentAreaFilled(false);
        btnLogin.setFocusPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel hint = new JLabel("Accès sécurisé · Officine", SwingConstants.CENTER);
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hint.setForeground(new Color(100, 116, 139));

        card.add(logoContainer);
        card.add(Box.createVerticalStrut(12));
        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(sub);
        card.add(Box.createVerticalStrut(26));
        card.add(lblUser);
        card.add(Box.createVerticalStrut(6));
        card.add(txtLogin);
        card.add(Box.createVerticalStrut(16));
        card.add(lblPass);
        card.add(Box.createVerticalStrut(6));
        card.add(txtPass);
        card.add(Box.createVerticalStrut(26));
        card.add(btnLogin);
        card.add(Box.createVerticalStrut(18));
        card.add(hint);

        root.add(card);
        add(root);

        ActionListener loginAction = e -> seConnecter();
        btnLogin.addActionListener(loginAction);
        txtPass.addActionListener(loginAction);
        txtLogin.addActionListener(loginAction);

        SwingUtilities.invokeLater(() -> {
            int len = txtLogin.getText().length();
            txtLogin.select(len, len);
        });
    }

    public static void drawHexPulseLogo(Graphics2D g2, int size) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double cx = size / 2.0;
        double cy = size / 2.0;
        double r = size * 0.45;

        Polygon hex = new Polygon();
        for (int i = 0; i < 6; i++) {
            double angle = Math.toRadians(60 * i - 90);
            hex.addPoint((int) Math.round(cx + r * Math.cos(angle)),
                    (int) Math.round(cy + r * Math.sin(angle)));
        }

        g2.setPaint(new GradientPaint(0, 0, new Color(13, 38, 44), size, size, new Color(16, 74, 72)));
        g2.fillPolygon(hex);

        g2.setStroke(new BasicStroke(Math.max(1.6f, size * 0.055f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setPaint(new GradientPaint(0, 0, new Color(52, 211, 153), size, size, new Color(6, 182, 212)));
        g2.drawPolygon(hex);

        int arm = Math.max(2, (int) (size * 0.14));
        int len = (int) (size * 0.46);
        g2.setColor(new Color(255, 255, 255, 45));
        g2.fillRoundRect((int) cx - arm / 2, (int) cy - len / 2, arm, len, 3, 3);
        g2.fillRoundRect((int) cx - len / 2, (int) cy - arm / 2, len, arm, 3, 3);

        Path2D.Double pulse = new Path2D.Double();
        pulse.moveTo(cx - r * 0.62, cy);
        pulse.lineTo(cx - r * 0.28, cy);
        pulse.lineTo(cx - r * 0.14, cy - r * 0.34);
        pulse.lineTo(cx + r * 0.04, cy + r * 0.36);
        pulse.lineTo(cx + r * 0.20, cy - r * 0.18);
        pulse.lineTo(cx + r * 0.32, cy);
        pulse.lineTo(cx + r * 0.62, cy);

        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(Math.max(1.5f, size * 0.052f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(pulse);
    }

    public static Image createHexPulseIcon(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        drawHexPulseLogo(g2, size);
        g2.dispose();
        return img;
    }

    public static JComponent createPharmaProLogo(int size) {
        JComponent comp = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                drawHexPulseLogo((Graphics2D) g, Math.min(getWidth(), getHeight()));
            }
        };
        comp.setPreferredSize(new Dimension(size, size));
        return comp;
    }

    private void seConnecter() {
        String login = txtLogin.getText().trim();
        String pass = new String(txtPass.getPassword()).trim();
        if (login.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir l'identifiant et le mot de passe.", "Champs requis", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Utilisateur u = userDAO.authentifier(login, pass);
            if (u != null) {
                new MainFrame(u).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Identifiant ou mot de passe incorrect !", "Accès refusé", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur de connexion Base de Données :\n" + ex.getMessage(), "Erreur SQL", JOptionPane.ERROR_MESSAGE);
        }
    }
}
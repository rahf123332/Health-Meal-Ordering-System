import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.util.*;
import java.util.List;
public class HealthyMealMobile extends JFrame {
    static final Color PRIMARY = new Color(46, 160, 90), DARK = new Color(24, 98, 58), BG = new Color(248, 252, 249),
            DANGER = new Color(214, 69, 65), MUTED = new Color(110, 118, 128), CHIP = new Color(214, 232, 219),
            LINE = new Color(205, 225, 210), GREY = new Color(130, 150, 135);
    record Meal(String name, String cat, int kcal, double price, String tag, int protein, int carbs, int fat) {}
    private final List<Meal> meals = List.of(
            new Meal("Grilled Chicken Bowl", "Main", 450, 8.50, "High Protein", 40, 40, 14), new Meal("Salmon & Quinoa Plate", "Main", 520, 11.00, "Omega-3", 35, 40, 24),
            new Meal("Turkey Whole-Grain Wrap", "Main", 390, 6.50, "Whole Grain", 28, 42, 12), new Meal("Lentil Veggie Stew", "Main", 340, 5.50, "Vegan", 18, 50, 8),
            new Meal("Greek Avocado Salad", "Salads", 280, 5.00, "Healthy Fats", 7, 14, 22), new Meal("Kale & Citrus Salad", "Salads", 210, 4.50, "Low Cal", 5, 22, 12),
            new Meal("Tuna Garden Salad", "Salads", 300, 5.50, "High Protein", 28, 12, 16), new Meal("Fresh Orange Juice", "Drinks", 110, 2.50, "Vitamin C", 2, 25, 0),
            new Meal("Iced Matcha Tea", "Drinks", 80, 3.00, "Antioxidants", 2, 16, 1), new Meal("Green Detox Smoothie", "Drinks", 150, 3.50, "Vegan", 4, 30, 2),
            new Meal("Greek Yogurt & Berries", "Snacks", 160, 3.00, "Probiotic", 10, 22, 4), new Meal("Roasted Almonds", "Snacks", 190, 2.50, "Fiber", 7, 7, 15));
    private final Map<Meal, Integer> cart = new LinkedHashMap<>();
    private final CardLayout cards = new CardLayout();
    private final JPanel screens = new JPanel(cards), menuList = column(BG, 10), cartList = column(BG, 10);
    private final JLabel title = label("", 18, Font.BOLD, Color.WHITE), greet = label("", 16, Font.BOLD, DARK),
            progress = label("", 12, Font.PLAIN, MUTED), calInfo = label("", 13, Font.PLAIN, DARK),
            total = label("", 22, Font.BOLD, DARK), calHint = label("", 11, Font.PLAIN, MUTED);
    private final JButton back = button("Back", GREY), start = button("Start Ordering", PRIMARY),
            viewCart = button("View Cart", new Color(104, 159, 56)), place = button("Place Order", PRIMARY),
            clear = button("Clear Cart", DANGER);
    private final JTextField name = field("e.g. Rania"), calories = field("e.g. 1800"), phone = field("e.g. 0770 123 4567");
    private final JLabel phoneHint = label("", 11, Font.PLAIN, MUTED);
    private final JProgressBar menuBar = bar(), cartBar = bar();
    private final JEditorPane receipt = new JEditorPane("text/html", "");
    private int goal;
    private Point drag;
    public HealthyMealMobile() {
        setUndecorated(true);
        Rectangle area = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(390, Math.min(750, area.height)); setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocation(area.x + (area.width - 390) / 2, area.y + (area.height - getHeight()) / 2);
        add(header(), BorderLayout.NORTH); screens.add(welcome(), "welcome"); screens.add(menu(), "menu");
        screens.add(cartScreen(), "cart"); screens.add(done(), "done"); add(screens); show("welcome", "Healthy Meals");
    }
    static JLabel label(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text); l.setFont(new Font("SansSerif", style, size)); l.setForeground(color);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }
    static JButton button(String text, Color color) {
        JButton b = new JButton(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g); g2.setColor(!isEnabled() ? new Color(185, 190, 196) : getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22); super.paintComponent(g);
            }
        };
        b.setBackground(color); b.setForeground(Color.WHITE); b.setFont(new Font("SansSerif", Font.BOLD, 14));
        b.setContentAreaFilled(false); b.setBorder(new EmptyBorder(10, 12, 10, 12)); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); b.setAlignmentX(LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        return b;
    }
    static JTextField field(String hint) {
        JTextField f = new JTextField() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (!getText().isEmpty()) return;
                g.setColor(new Color(160, 172, 165)); g.setFont(getFont().deriveFont(Font.ITALIC));
                g.drawString(hint, getInsets().left, getHeight() / 2 + 5);
            }
        };
        f.setFont(new Font("SansSerif", Font.PLAIN, 15));
        f.setBorder(new CompoundBorder(new LineBorder(LINE), new EmptyBorder(8, 12, 8, 12)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42)); f.setAlignmentX(LEFT_ALIGNMENT);
        return f;
    }
    static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return g2;
    }
    static JPanel panel(LayoutManager layout, Color bg) {
        JPanel p = new JPanel(layout); p.setBackground(bg);
        return p;
    }
    static JPanel column(Color bg, int pad) {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); p.setBackground(bg);
        p.setBorder(new EmptyBorder(pad, pad, pad, pad));
        return p;
    }
    static JScrollPane scroll(JComponent c) {
        JScrollPane s = new JScrollPane(c); s.setBorder(null);
        s.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        s.getVerticalScrollBar().setUnitIncrement(16); s.getVerticalScrollBar().setPreferredSize(new Dimension(7, 0));
        s.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            protected JButton createDecreaseButton(int o) { JButton b = new JButton(); b.setPreferredSize(new Dimension()); return b; }
            protected JButton createIncreaseButton(int o) { return createDecreaseButton(o); }
            protected void paintTrack(Graphics g, JComponent c, Rectangle r) { g.setColor(BG); g.fillRect(r.x, r.y, r.width, r.height); }
            protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                Graphics2D g2 = smooth(g); g2.setColor(new Color(150, 200, 170)); g2.fillRoundRect(r.x + 1, r.y, 5, r.height, 5, 5);
            }
        });
        return s;
    }
    static JProgressBar bar() {
        JProgressBar b = new JProgressBar() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g); g2.setColor(CHIP); g2.fillRoundRect(0, 0, getWidth(), 10, 10, 10);
                if (getValue() == 0) return;
                g2.setColor(getForeground()); g2.fillRoundRect(0, 0, Math.max(10, (int) (getWidth() * getPercentComplete())), 10, 10, 10);
            }
        };
        b.setPreferredSize(new Dimension(100, 10)); b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));
        b.setAlignmentX(LEFT_ALIGNMENT); b.setBorder(null);
        return b;
    }
    static final int[][] FOOD = {{0xD98E4A, 0x5BAA4F, 0xE5533D}, {0xFA8C72, 0x6DB65B, 0xF4D58D}, {0xE8B86D, 0x7CC15E, 0xE5533D},
            {0xC9783D, 0x5BAA4F, 0xF29F38}, {0x8BC34A, 0x2E7D4F, 0x7B3F8C}, {0x3F8F4A, 0x8BC34A, 0xF59E2C},
            {0xD9A48F, 0x5BAA4F, 0xE5533D}, {0xFFA726, 0x66BB6A, 0xFFCC80}, {0x9CCC65, 0x558B2F, 0xDCEDC8},
            {0x66BB6A, 0x2E7D32, 0xC5E1A5}, {0x6A4C9C, 0x5BAA4F, 0xD81B60}, {0xB5773F, 0x8D5A2B, 0xE0B080}};
    private JComponent picture(Meal m, int size) {
        int[] f = FOOD[meals.indexOf(m)]; Color a = new Color(f[0]), b = new Color(f[1]), d = new Color(f[2]);
        JComponent c = new JComponent() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g.create()); g2.scale(size / 60.0, size / 60.0);
                g2.setPaint(new GradientPaint(0, 0, Color.WHITE, 60, 60, new Color(a.getRed(), a.getGreen(), a.getBlue(), 110)));
                g2.fillRoundRect(0, 0, 60, 60, 20, 20);
                if (m.cat().equals("Drinks")) {
                    g2.setStroke(new BasicStroke(3)); g2.setColor(d.darker()); g2.drawLine(32, 26, 40, 5);
                    g2.setColor(Color.WHITE); g2.fillPolygon(new int[]{17, 43, 39, 21}, new int[]{14, 14, 54, 54}, 4);
                    g2.setColor(a); g2.fillPolygon(new int[]{19, 41, 39, 21}, new int[]{24, 24, 52, 52}, 4);
                    g2.setColor(d); g2.fillOval(24, 30, 7, 7); g2.fillOval(31, 41, 5, 5);
                    g2.setColor(b); g2.fillOval(11, 9, 17, 17); g2.setColor(d); g2.fillOval(14, 12, 11, 11);
                    return;
                }
                g2.setColor(new Color(0, 0, 0, 30)); g2.fillOval(7, 10, 48, 48);
                g2.setColor(Color.WHITE); g2.fillOval(6, 6, 48, 48);
                g2.setColor(new Color(245, 240, 228)); g2.fillOval(11, 11, 38, 38);
                g2.setColor(b); g2.fillOval(13, 17, 17, 11); g2.fillOval(17, 32, 11, 15); g2.fillOval(31, 36, 15, 10);
                g2.setColor(a); g2.fillOval(24, 13, 18, 15); g2.fillOval(30, 24, 17, 14); g2.fillOval(17, 24, 17, 15);
                g2.setColor(new Color(255, 255, 255, 90)); g2.fillOval(28, 16, 7, 4); g2.fillOval(21, 27, 7, 4);
                g2.setColor(d); g2.fillOval(34, 20, 7, 7); g2.fillOval(27, 36, 8, 8); g2.fillOval(16, 20, 5, 5); g2.fillOval(41, 32, 5, 5);
            }
        };
        c.setPreferredSize(new Dimension(size, size));
        return c;
    }
    private JPanel header() {
        JPanel h = panel(new BorderLayout(8, 0), DARK); h.setBorder(new EmptyBorder(5, 16, 12, 5));
        JButton close = new JButton("X"); close.setPreferredSize(new Dimension(28, 28)); close.setForeground(Color.WHITE);
        close.setBackground(DARK); close.setOpaque(true); close.setContentAreaFilled(false); close.setFocusPainted(false);
        close.setBorder(new LineBorder(Color.WHITE)); back.addActionListener(e -> show("welcome", "Healthy Meals"));
        JPanel corner = panel(new BorderLayout(), DARK); corner.add(close, BorderLayout.NORTH);
        close.addActionListener(e -> System.exit(0)); h.add(title); h.add(corner, BorderLayout.EAST);
        h.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { drag = e.getPoint(); }
        });
        h.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) { setLocation(e.getXOnScreen() - drag.x, e.getYOnScreen() - drag.y); }
        });
        return h;
    }
    private void show(String card, String text) {
        title.setText(text); cards.show(screens, card);
    }
    private JPanel welcome() {
        JPanel hero = column(DARK, 24); JComponent logo = picture(meals.get(4), 92);
        logo.setMaximumSize(logo.getPreferredSize());
        JLabel big = label("Eat Healthy. Order Easily.", 24, Font.BOLD, Color.WHITE);
        JLabel sub = label("Healthy meals with calories you can see", 13, Font.PLAIN, CHIP);
        big.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40)); big.setHorizontalAlignment(SwingConstants.CENTER);
        for (JComponent c : new JComponent[]{logo, big, sub}) {
            c.setAlignmentX(CENTER_ALIGNMENT); hero.add(c); hero.add(Box.createVerticalStrut(8));
        }
        DocumentListener check = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { checkInputs(); }
            public void removeUpdate(DocumentEvent e) { checkInputs(); }
            public void changedUpdate(DocumentEvent e) { checkInputs(); }
        };
        name.getDocument().addDocumentListener(check); calories.getDocument().addDocumentListener(check); phone.getDocument().addDocumentListener(check);
        start.addActionListener(e -> startOrdering()); checkInputs();
        phone.addFocusListener(new FocusAdapter() {
            public void focusLost(FocusEvent e) { if (digits().matches("07\\d{9}")) phone.setText(formattedPhone()); }
        }); JPanel form = column(BG, 26);
        for (JComponent c : new JComponent[]{label("Your name", 13, Font.BOLD, DARK), name,
                label("Phone number", 13, Font.BOLD, DARK), phone, phoneHint,
                label("Daily calorie goal", 13, Font.BOLD, DARK), calories, calHint, start}) {
            form.add(c);
            form.add(Box.createVerticalStrut(10));
        }
        JPanel p = panel(new BorderLayout(), BG); p.add(hero, BorderLayout.NORTH); p.add(form);
        return p;
    }
    private int readCalories() {
        try {
            int v = Integer.parseInt(calories.getText().trim());
            return v >= 1000 && v <= 6000 ? v : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
    private void checkInputs() {
        boolean bad = !calories.getText().isEmpty() && readCalories() == -1;
        calHint.setText(bad ? "Please enter a number between 1000 and 6000" : "kcal per day, between 1000 and 6000");
        calHint.setForeground(bad ? DANGER : MUTED);
        boolean phoneOk = digits().matches("07\\d{9}"), phoneBad = !phone.getText().isEmpty() && !phoneOk;
        phoneHint.setText(phoneBad ? "Enter 11 digits starting with 07 (now " + digits().length() + ")" : "11 digits, spaces are optional");
        phoneHint.setForeground(phoneBad ? DANGER : MUTED);
        start.setEnabled(!name.getText().isBlank() && phoneOk && readCalories() != -1);
    }
    private String digits() { return phone.getText().replace(" ", ""); }
    private String formattedPhone() { return digits().replaceFirst("(\\d{4})(\\d{3})(\\d{4})", "$1 $2 $3"); }
    private void startOrdering() {
        goal = readCalories(); greet.setText("Hi, " + name.getText().trim() + "!   Goal " + goal + " kcal");
        render("All"); updateCart(); show("menu", "Choose Meals");
    }
    private JPanel menu() {
        JPanel chips = panel(new GridLayout(1, 5, 4, 0), BG);
        for (String cat : new String[]{"All", "Main", "Salads", "Drinks", "Snacks"}) {
            JButton chip = button(cat, PRIMARY); chip.setFont(new Font("SansSerif", Font.BOLD, 11));
            chip.setBorder(new EmptyBorder(8, 0, 8, 0));
            if (!cat.equals("All")) { chip.setBackground(CHIP); chip.setForeground(DARK); }
            chip.addActionListener(e -> {
                for (Component c : chips.getComponents()) { c.setBackground(CHIP); c.setForeground(DARK); }
                chip.setBackground(PRIMARY); chip.setForeground(Color.WHITE); render(cat);
            });
            chips.add(chip);
        }
        JPanel top = column(BG, 10);
        for (JComponent c : new JComponent[]{greet, menuBar, progress, chips}) {
            c.setAlignmentX(LEFT_ALIGNMENT); top.add(c); top.add(Box.createVerticalStrut(6));
        }
        viewCart.addActionListener(e -> {
            updateCart(); show("cart", "Your Cart");
        });
        JPanel p = panel(new BorderLayout(), BG); p.add(top, BorderLayout.NORTH); p.add(scroll(menuList));
        JPanel bottom = panel(new BorderLayout(8, 0), Color.WHITE); bottom.setBorder(new EmptyBorder(8, 12, 12, 12));
        bottom.add(back, BorderLayout.WEST); bottom.add(viewCart); p.add(bottom, BorderLayout.SOUTH);
        return p;
    }
    private void render(String cat) {
        menuList.removeAll();
        for (Meal m : meals) {
            if (!cat.equals("All") && !m.cat().equals(cat)) continue;
            JButton add = button("+ Add", PRIMARY); add.addActionListener(e -> change(m, 1));
            addRow(menuList, m, m.tag() + " | " + energy(m, 1), add);
        }
        menuList.revalidate(); menuList.repaint();
    }
    private void addRow(JPanel list, Meal m, String details, JComponent action) {
        JPanel info = panel(new GridLayout(3, 1), Color.WHITE); info.add(label(m.name(), 13, Font.BOLD, Color.BLACK));
        info.add(label("<html><nobr>" + details + "</nobr></html>", 11, Font.PLAIN, MUTED));
        info.add(label("<html><nobr>" + macros(m, list == cartList ? cart.get(m) : 1) + "</nobr></html>", 11, Font.PLAIN, DARK)); JPanel side = panel(new GridBagLayout(), Color.WHITE);
        side.add(action); JPanel row = panel(new BorderLayout(8, 0), Color.WHITE);
        row.setBorder(new CompoundBorder(new LineBorder(LINE), new EmptyBorder(8, 8, 8, 8)));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 88)); row.add(picture(m, 52), BorderLayout.WEST);
        row.add(info); row.add(side, BorderLayout.EAST); list.add(row); list.add(Box.createVerticalStrut(8));
    }
    static String color(String hex, Object text) { return "<font color='" + hex + "'>" + text + "</font>"; }
    static String energy(Meal m, int n) {
        return color("#2E7D32", m.kcal() * n + " kcal") + " | " + color("#C62828", money(m.price() * n));
    }
    static String macros(Meal m, int n) {
        return color("#7B1FA2", "Protein " + m.protein() * n + "g") + "  " + color("#E65100", "Carbs " + m.carbs() * n + "g")
                + "  " + color("#00838F", "Fat " + m.fat() * n + "g");
    }
    static String money(double v) { return String.format(Locale.US, "$%.2f", v); }
    private int totalKcal() { return cart.entrySet().stream().mapToInt(e -> e.getKey().kcal() * e.getValue()).sum(); }
    private double totalPrice() { return cart.entrySet().stream().mapToDouble(e -> e.getKey().price() * e.getValue()).sum(); }
    private void change(Meal m, int delta) {
        cart.merge(m, delta, Integer::sum);
        if (cart.get(m) <= 0) cart.remove(m);
        updateCart();
    }
    private void updateCart() {
        int kcal = totalKcal(), count = cart.values().stream().mapToInt(Integer::intValue).sum();
        viewCart.setText(count == 0 ? "View Cart" : "View Cart  •  " + count + " items  •  " + money(totalPrice()));
        viewCart.setEnabled(count > 0);
        for (JProgressBar b : new JProgressBar[]{menuBar, cartBar}) {
            b.setMaximum(goal); b.setValue(kcal); b.setForeground(kcal > goal ? DANGER : PRIMARY);
        }
        progress.setText(count == 0 ? "Nothing in your cart yet" : kcal + " kcal in your cart");
        calInfo.setText("Calories: " + kcal + " of " + goal + " kcal" + (kcal > goal ? "  (over your goal)" : ""));
        calInfo.setForeground(kcal > goal ? DANGER : DARK); total.setText("Total: " + money(totalPrice()));
        place.setEnabled(count > 0); clear.setEnabled(count > 0); cartList.removeAll();
        cart.forEach((m, q) -> {
            JButton minus = button("-", GREY), plus = button("+", PRIMARY);
            minus.addActionListener(e -> change(m, -1)); plus.addActionListener(e -> change(m, 1));
            JPanel stepper = panel(new FlowLayout(), Color.WHITE); stepper.add(minus);
            stepper.add(label(String.valueOf(q), 15, Font.BOLD, Color.BLACK)); stepper.add(plus);
            addRow(cartList, m, energy(m, q), stepper);
        });
        cartList.revalidate(); cartList.repaint();
    }
    private JPanel cartScreen() {
        JButton goBack = button("Back", GREY); goBack.addActionListener(e -> show("menu", "Choose Meals"));
        clear.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Remove all meals from your cart?", "Clear Cart",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                cart.clear(); updateCart();
            }
        });
        place.addActionListener(e -> placeOrder());
        JPanel pair = panel(new GridLayout(1, 2, 8, 0), Color.WHITE);
        pair.add(goBack); pair.add(clear); pair.setAlignmentX(LEFT_ALIGNMENT); JPanel bottom = column(Color.WHITE, 12);
        for (JComponent c : new JComponent[]{cartBar, calInfo, total, place, pair}) {
            bottom.add(c); bottom.add(Box.createVerticalStrut(6));
        }
        JPanel p = panel(new BorderLayout(), BG); p.add(scroll(cartList)); p.add(bottom, BorderLayout.SOUTH);
        return p;
    }
    private JPanel done() {
        receipt.setEditable(false); JButton again = button("Start a New Order", DARK);
        again.addActionListener(e -> {
            name.setText(""); phone.setText(""); calories.setText(""); show("welcome", "Healthy Meals");
        });
        JPanel p = panel(new BorderLayout(0, 10), BG); p.setBorder(new EmptyBorder(16, 20, 16, 20));
        JLabel ok = label("Order Confirmed!", 24, Font.BOLD, PRIMARY);
        ok.setHorizontalAlignment(SwingConstants.CENTER); JPanel top = panel(new BorderLayout(0, 12), BG);
        top.add(ok, BorderLayout.NORTH); top.add(timeline()); p.add(top, BorderLayout.NORTH); p.add(scroll(receipt));
        p.add(again, BorderLayout.SOUTH);
        return p;
    }
    static JComponent timeline() {
        JComponent t = new JComponent() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g); String[] steps = {"Received", "Preparing", "Ready"}; int w = getWidth() / 3;
                g2.setStroke(new BasicStroke(3)); g2.setColor(LINE); g2.drawLine(w / 2, 14, w * 5 / 2, 14);
                g2.setColor(PRIMARY); g2.drawLine(w / 2, 14, w * 3 / 2, 14);
                for (int i = 0; i < 3; i++) {
                    int x = w * i + w / 2; g2.setColor(i == 0 ? PRIMARY : Color.WHITE); g2.fillOval(x - 11, 3, 22, 22);
                    g2.setColor(i == 0 ? PRIMARY : LINE); g2.drawOval(x - 11, 3, 22, 22); g2.setColor(Color.WHITE);
                    if (i == 0) g2.drawPolyline(new int[]{x - 5, x - 1, x + 5}, new int[]{14, 18, 10}, 3);
                    g2.setColor(i < 2 ? DARK : MUTED);
                    g2.drawString(steps[i], x - g2.getFontMetrics().stringWidth(steps[i]) / 2, 44);
                }
            }
        };
        t.setPreferredSize(new Dimension(300, 50));
        return t;
    }
    private void placeOrder() {
        String line = "<font color='#AAAAAA'>───────────────</font><br>";
        String customer = name.getText().trim().replace("&", "&amp;").replace("<", "&lt;");
        StringBuilder s = new StringBuilder("<html><body style='font-family:SansSerif;font-size:12px;margin:10px'>");
        s.append("<b>Order #").append(1000 + new Random().nextInt(9000)).append("</b><br>Customer: ")
                .append(customer).append("<br>Phone: ").append(formattedPhone()).append("<br>").append(line);
        cart.forEach((m, q) -> s.append("<b><font color='#1565C0'>").append(q).append("x ")
                .append(m.name().replace("&", "&amp;")).append("</font></b><br>")
                .append(energy(m, q)).append("<br>").append(macros(m, q)).append("<br>").append(line));
        s.append("<b>Calories: <font color='#2E7D32'>").append(totalKcal()).append(" kcal</font><br>")
                .append("Total: <font color='#C62828'>").append(money(totalPrice())).append("</font></b>")
                .append("<br><br>Ready in 15-20 minutes.<br>Enjoy your healthy meal!</body></html>");
        receipt.setText(s.toString()); receipt.setCaretPosition(0); cart.clear(); updateCart();
        show("done", "Order Placed");
    }
    public static void main(String[] args) {
        UIManager.put("Button.disabledText", Color.WHITE);
        SwingUtilities.invokeLater(() -> new HealthyMealMobile().setVisible(true));
    }
}

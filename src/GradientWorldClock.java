import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;

@SuppressWarnings("ALL")
public class GradientWorldClock extends JFrame {
    private final JPanel clocksPanel;
    private final JComboBox<String> comboBox = new JComboBox<>((String[])(new TreeSet(ZoneId.getAvailableZoneIds())).toArray(new String[0]));
    private final List<ClockWidget> clocks = new ArrayList<>();

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> (new GradientWorldClock()).setVisible(true));
    }

    public GradientWorldClock() {
        this.setTitle("Gradient World Clock");
        this.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        this.setSize(1100, 650);
        this.setLocationRelativeTo(null);
        JPanel contentPane = new JPanel(new BorderLayout(20, 20)) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D)g;
                GradientPaint gp = new GradientPaint(0.0F, 0.0F, new Color(58, 123, 213), (float)this.getWidth(), (float)this.getHeight(), new Color(255, 175, 189));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, this.getWidth(), this.getHeight());
                BufferedImage noise = GradientWorldClock.this.createNoiseTexture(this.getWidth(), this.getHeight());
                g2d.setComposite(AlphaComposite.getInstance(3, 0.08F));
                g2d.drawImage(noise, 0, 0, null);
                g2d.setComposite(AlphaComposite.SrcOver);
            }
        };
        contentPane.setBorder(new EmptyBorder(20, 20, 20, 20));
        this.setContentPane(contentPane);
        JPanel topPanel = new GlassPanel();
        topPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 10));
        topPanel.setOpaque(false);
        this.comboBox.setPreferredSize(new Dimension(320, 32));
        this.comboBox.setFont(new Font("Segue UI", 0, 16));
        JButton btnAddClock = this.createGradientButton("Add Clock");
        btnAddClock.addActionListener((var1) -> this.addClock((String)this.comboBox.getSelectedItem()));
        JButton btnLocal = this.createGradientButton("Add Local");
        btnLocal.addActionListener((var1) -> this.addClock(ZoneId.systemDefault().getId()));
        JButton btnAbout = this.createGradientButton("About");
        btnAbout.addActionListener((var1) -> this.showAboutDialog());
        topPanel.add(this.comboBox);
        topPanel.add(btnAddClock);
        topPanel.add(btnLocal);
        topPanel.add(btnAbout);
        this.clocksPanel = new JPanel(new FlowLayout(0, 25, 25));
        this.clocksPanel.setOpaque(false);
        JScrollPane scrollPane = new JScrollPane(this.clocksPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder((Border)null);
        contentPane.add(topPanel, "North");
        contentPane.add(scrollPane, "Center");
        this.addClock("Europe/London");
        (new Timer(1000, (var1) -> this.clocks.forEach(ClockWidget::updateTime))).start();
    }

    private JButton createGradientButton(String text) {
        JButton btn = new JButton(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                GradientPaint gp = new GradientPaint(0.0F, 0.0F, new Color(255, 175, 189), (float)this.getWidth(), (float)this.getHeight(), new Color(100, 216, 255));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, this.getWidth(), this.getHeight(), 18, 18);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segue UI", 1, 15));
        btn.setForeground(Color.DARK_GRAY);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 18, 8, 18));
        btn.setOpaque(false);
        return btn;
    }

    private void addClock(String zoneId) {
        ClockWidget clock = new ClockWidget(zoneId);
        this.clocks.add(clock);
        this.clocksPanel.add(clock);
        this.clocksPanel.revalidate();
        this.clocksPanel.repaint();
    }

    private void showAboutDialog() {
        JOptionPane.showMessageDialog(this, "Gradient World Clock\n\n- Modern gradients and textures\n- Add multiple clocks for any time zone\n- Glass-morphism panels and accent buttons\n- Digital/Analog toggle for each clock\n- By Mannat Singh\n- 12312113\n", "About", 1);
    }

    private BufferedImage createNoiseTexture(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, 2);
        Random rand = new Random();

        for(int i = 0; i < w * h / 12; ++i) {
            int x = rand.nextInt(w);
            int y = rand.nextInt(h);
            int alpha = 30 + rand.nextInt(40);
            int gray = 200 + rand.nextInt(55);
            img.setRGB(x, y, alpha << 24 | gray << 16 | gray << 8 | gray);
        }

        return img;
    }

    static class GlassPanel extends JPanel {
        public GlassPanel() {
            this.setOpaque(false);
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D)g.create();
            g2.setComposite(AlphaComposite.getInstance(3, 0.55F));
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, this.getWidth(), this.getHeight(), 24, 24);
            g2.setComposite(AlphaComposite.SrcOver);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    class ClockWidget extends JPanel {
        private final String zoneId;
        private final JLabel lblDate;
        private final JButton btnToggle;
        private boolean analog = false;
        private ZonedDateTime zdt;

        ClockWidget(String zoneId) {
            this.zoneId = zoneId;
            this.setLayout(new BorderLayout(5, 5));
            this.setPreferredSize(new Dimension(270, 200));
            this.setOpaque(false);
            JLabel lblZone = new JLabel(zoneId, 0);
            lblZone.setFont(new Font("Segue UI", 1, 17));
            lblZone.setForeground(new Color(58, 123, 213));
            this.lblDate = new JLabel("", 0);
            this.lblDate.setFont(new Font("Segue UI", 0, 15));
            this.lblDate.setForeground(new Color(80, 80, 80));
            JButton btnRemove = GradientWorldClock.this.createGradientButton("Remove");
            btnRemove.setFont(new Font("Segue UI", 0, 13));
            btnRemove.addActionListener((var2) -> {
                GradientWorldClock.this.clocks.remove(this);
                GradientWorldClock.this.clocksPanel.remove(this);
                GradientWorldClock.this.clocksPanel.revalidate();
                GradientWorldClock.this.clocksPanel.repaint();
            });
            this.btnToggle = GradientWorldClock.this.createGradientButton("Analog");
            this.btnToggle.setFont(new Font("Segue UI", 0, 13));
            this.btnToggle.addActionListener((var1) -> {
                this.analog = !this.analog;
                this.btnToggle.setText(this.analog ? "Digital" : "Analog");
                this.repaint();
            });
            JPanel top = new GlassPanel();
            top.setLayout(new BorderLayout());
            top.add(lblZone, "Center");
            JPanel btnPanel = new JPanel(new FlowLayout(2, 5, 0));
            btnPanel.setOpaque(false);
            btnPanel.add(this.btnToggle);
            btnPanel.add(btnRemove);
            top.add(btnPanel, "East");
            this.add(top, "North");
            this.add(this.lblDate, "Center");
            this.updateTime();
        }

        void updateTime() {
            this.zdt = ZonedDateTime.now(ZoneId.of(this.zoneId));
            this.lblDate.setText(this.zdt.toLocalDate().toString());
            this.repaint();
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D)g.create();
            GradientPaint gp = new GradientPaint(0.0F, 0.0F, new Color(255, 255, 255, 180), (float)this.getWidth(), (float)this.getHeight(), new Color(200, 230, 255, 180));
            g2.setPaint(gp);
            g2.fillRoundRect(0, 0, this.getWidth(), this.getHeight(), 24, 24);
            g2.setColor(new Color(58, 123, 213, 60));
            g2.setStroke(new BasicStroke(3.0F));
            g2.drawRoundRect(2, 2, this.getWidth() - 4, this.getHeight() - 4, 24, 24);
            if (this.analog && this.zdt != null) {
                this.drawAnalogClock(g2, this.getWidth() / 2, this.getHeight() / 2 + 20, this.zdt);
            } else if (this.zdt != null) {
                g2.setFont(new Font("Segue UI", 1, 38));
                g2.setColor(new Color(255, 175, 189));
                String time = this.zdt.toLocalTime().withNano(0).toString();
                FontMetrics fm = g2.getFontMetrics();
                int x = (this.getWidth() - fm.stringWidth(time)) / 2;
                int y = this.getHeight() - 40;
                g2.drawString(time, x, y);
            }

            g2.dispose();
            super.paintComponent(g);
        }

        private void drawAnalogClock(Graphics2D g2, int cx, int cy, ZonedDateTime zdt) {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(255, 255, 255, 200));
            g2.fillOval(cx - 60, cy - 60, 120, 120);
            g2.setColor(new Color(58, 123, 213, 180));
            g2.setStroke(new BasicStroke(4.0F));
            g2.drawOval(cx - 60, cy - 60, 120, 120);

            for(int i = 0; i < 12; ++i) {
                double angle = Math.toRadians((double)(i * 30 - 90));
                int x1 = (int)((double)cx + Math.cos(angle) * (double)52.0F);
                int y1 = (int)((double)cy + Math.sin(angle) * (double)52.0F);
                int x2 = (int)((double)cx + Math.cos(angle) * (double)40.0F);
                int y2 = (int)((double)cy + Math.sin(angle) * (double)40.0F);
                g2.setStroke(new BasicStroke(2.0F));
                g2.drawLine(x1, y1, x2, y2);
            }

            int hour = zdt.getHour() % 12;
            int min = zdt.getMinute();
            int sec = zdt.getSecond();
            double hourAngle = Math.toRadians(((double)hour + (double)min / (double)60.0F) * (double)30.0F - (double)90.0F);
            this.drawHand(g2, cx, cy, hourAngle, 30, 6.0F, new Color(58, 123, 213));
            double minAngle = Math.toRadians(((double)min + (double)sec / (double)60.0F) * (double)6.0F - (double)90.0F);
            this.drawHand(g2, cx, cy, minAngle, 42, 4.0F, new Color(100, 216, 255));
            double secAngle = Math.toRadians((double)(sec * 6 - 90));
            this.drawHand(g2, cx, cy, secAngle, 48, 2.0F, new Color(255, 175, 189));
        }

        private void drawHand(Graphics2D g2, int cx, int cy, double angle, int length, float width, Color color) {
            int x = (int)((double)cx + Math.cos(angle) * (double)length);
            int y = (int)((double)cy + Math.sin(angle) * (double)length);
            g2.setStroke(new BasicStroke(width, 1, 1));
            g2.setColor(color);
            g2.drawLine(cx, cy, x, y);
        }
    }
}
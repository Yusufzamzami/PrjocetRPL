package libraryapp.ui;

import javax.swing.*;
import java.awt.*;

/**
 * Simple rounded button with neon-like glow effect (painted).
 */
public class RoundedButton extends JButton {
    private Color glow = new Color(0,186,255,160);

    public RoundedButton(String text) {
        super(text);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setForeground(Color.WHITE);
        setFont(new Font("Segoe UI", Font.PLAIN, 13));
        setBorder(BorderFactory.createEmptyBorder(8,16,8,16));
    }

    public void setGlow(Color c) {
        this.glow = new Color(c.getRed(), c.getGreen(), c.getBlue(), 160);
    }

    @Override
    protected void paintComponent(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // glow
        g2.setColor(glow);
        g2.fillRoundRect(2,2,w-4,h-4,18,18);

        // inner gradient
        GradientPaint gp = new GradientPaint(0,0, new Color(20,30,50,220), 0,h, new Color(10,16,30,200));
        g2.setPaint(gp);
        g2.fillRoundRect(4,4,w-8,h-8,16,16);

        // text
        g2.setColor(getForeground());
        FontMetrics fm = g2.getFontMetrics();
        String t = getText();
        int sw = fm.stringWidth(t);
        int sh = fm.getAscent();
        g2.drawString(t, (w-sw)/2, (h+sh)/2 - 2);

        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        d.height = Math.max(d.height, 36);
        return d;
    }
}

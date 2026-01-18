import javax.swing.*;
import java.awt.*;

public class RoundPanel extends JPanel {
    private int cornerRadius = 15; // Sudut lebih tajam (Formal)
    private Color backgroundColor = Color.WHITE;
    private boolean useShadow = true;

    public RoundPanel() {
        setOpaque(false);
    }

    public void setBackgroundColor(Color c) {
        this.backgroundColor = c;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int shadowSize = useShadow ? 4 : 0;

        if (useShadow) {
            g2.setColor(new Color(180, 180, 180, 80)); // Bayangan lebih tipis
            g2.fillRoundRect(shadowSize, shadowSize, width - shadowSize, height - shadowSize, cornerRadius, cornerRadius);
        }

        g2.setColor(backgroundColor);
        g2.fillRoundRect(0, 0, width - shadowSize, height - shadowSize, cornerRadius, cornerRadius);

        g2.dispose();
        super.paintComponent(g);
    }
}
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class RoundButton extends JButton {
    private Color normalColor;
    private Color hoverColor;
    private boolean isHovering = false;

    public RoundButton(String text, Color bg, Color fg) {
        super(text);
        this.normalColor = bg;
        this.hoverColor = bg.brighter();

        setForeground(fg);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setFont(new Font("Segoe UI", Font.BOLD, 12));
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { isHovering = true; repaint(); }
            public void mouseExited(MouseEvent e) { isHovering = false; repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(isHovering ? hoverColor : normalColor);
        // Radius 8 = Kotak dengan sudut sedikit tumpul (Modern Corporate)
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

        FontMetrics fm = g2.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(getText())) / 2;
        int y = (getHeight() + fm.getAscent()) / 2 - 4;

        g2.setColor(getForeground());
        g2.drawString(getText(), x, y);
        g2.dispose();
    }
}
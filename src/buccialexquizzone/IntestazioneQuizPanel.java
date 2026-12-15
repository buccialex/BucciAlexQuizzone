package buccialexquizzone;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/**
 * Intestazione trasparente con titolo a gradiente dorato, sottotitolo e
 * una sottile linea decorativa. Il titolo si rimpicciolisce da solo se non
 * entra nella larghezza disponibile.
 *
 * @author bucci.alex
 */
public class IntestazioneQuizPanel extends JPanel {

    private static final String FONT = "Segoe UI";

    private String titolo = "Seleziona un QUIZZONE!";
    private String sottotitolo = "Scegli la sfida e metti alla prova la tua cultura";

    public IntestazioneQuizPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(960, 128));
    }

    public String getTitolo() {
        return titolo;
    }

    public void setTitolo(String titolo) {
        this.titolo = titolo == null ? "" : titolo;
        repaint();
    }

    public String getSottotitolo() {
        return sottotitolo;
    }

    public void setSottotitolo(String sottotitolo) {
        this.sottotitolo = sottotitolo == null ? "" : sottotitolo;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        int size = 46;
        FontMetrics fm;
        do {
            g.setFont(new Font(FONT, Font.BOLD, size));
            fm = g.getFontMetrics();
            size--;
        } while (fm.stringWidth(titolo) > w - 40 && size > 14);

        int ty = h / 2 + fm.getAscent() / 2 - 14;
        int tx = (w - fm.stringWidth(titolo)) / 2;
        g.setColor(new Color(0, 0, 0, 120));
        g.drawString(titolo, tx + 1, ty + 4);
        g.setPaint(new GradientPaint(0, ty - fm.getAscent(), new Color(255, 240, 170),
                0, ty + 6, new Color(255, 174, 30)));
        g.drawString(titolo, tx, ty);

        g.setFont(new Font(FONT, Font.PLAIN, 15));
        fm = g.getFontMetrics();
        g.setColor(new Color(255, 255, 255, 175));
        g.drawString(sottotitolo, (w - fm.stringWidth(sottotitolo)) / 2, ty + 28);

        int lw = 240;
        int lx = (w - lw) / 2;
        g.setPaint(new GradientPaint(lx, 0, new Color(255, 200, 60, 0),
                lx + lw / 2f, 0, new Color(255, 200, 60, 220), true));
        g.fillRoundRect(lx, ty + 42, lw, 3, 3, 3);

        g.dispose();
    }
}

package buccialexquizzone;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.MultipleGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import javax.swing.JPanel;

/**
 * Pannello di sfondo: gradiente diagonale con aloni di colore semitrasparenti.
 * Va usato come pannello principale della form; i componenti messi sopra
 * (intestazione, card) devono avere lo sfondo trasparente (opaque = false).
 *
 * @author bucci.alex
 */
public class SfondoQuizPanel extends JPanel {

    private Color coloreIniziale = new Color(12, 14, 34);
    private Color coloreFinale = new Color(40, 16, 66);

    public SfondoQuizPanel() {
        setPreferredSize(new Dimension(960, 720));
    }

    public Color getColoreIniziale() {
        return coloreIniziale;
    }

    public void setColoreIniziale(Color coloreIniziale) {
        this.coloreIniziale = coloreIniziale == null ? new Color(12, 14, 34) : coloreIniziale;
        repaint();
    }

    public Color getColoreFinale() {
        return coloreFinale;
    }

    public void setColoreFinale(Color coloreFinale) {
        this.coloreFinale = coloreFinale == null ? new Color(40, 16, 66) : coloreFinale;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        int w = getWidth();
        int h = getHeight();

        g.setPaint(new GradientPaint(0, 0, coloreIniziale, w, h, coloreFinale));
        g.fillRect(0, 0, w, h);

        float r = Math.max(w, h) * 0.48f;
        orb(g, w * 0.12f, h * 0.05f, r, new Color(255, 190, 40), 95);
        orb(g, w * 0.92f, h * 0.18f, r * 0.8f, new Color(70, 120, 255), 85);
        orb(g, w * 0.80f, h * 0.98f, r, new Color(190, 60, 200), 80);
        orb(g, w * 0.05f, h * 0.90f, r * 0.7f, new Color(40, 200, 150), 60);

        g.dispose();
    }

    private static void orb(Graphics2D g, float cx, float cy, float r, Color c, int a) {
        g.setPaint(new RadialGradientPaint(
                new Point2D.Float(cx, cy), r,
                new float[]{0f, 1f},
                new Color[]{new Color(c.getRed(), c.getGreen(), c.getBlue(), a),
                    new Color(c.getRed(), c.getGreen(), c.getBlue(), 0)},
                MultipleGradientPaint.CycleMethod.NO_CYCLE));
        g.fill(new Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2));
    }
}

package buccialexquizzone;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.font.TextAttribute;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.Icon;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Card per la selezione di un quiz: immagine dello studio, titolo,
 * nome del conduttore con ritratto circolare e tasto di avvio.
 *
 * Tutte le impostazioni sono proprietà JavaBean, modificabili dalla finestra
 * "Properties" del designer di NetBeans. Il click sulla card (o sul tasto)
 * genera un ActionEvent: nel designer usa Events > action > actionPerformed.
 *
 * Animazioni: ingresso con dissolvenza e scorrimento, sollevamento e zoom
 * dell'immagine al passaggio del mouse, bordo luminoso, tasto evidenziato.
 *
 * @author bucci.alex
 */
public class QuizCard extends JPanel implements MouseListener, MouseMotionListener {

    private static final String FONT = "Segoe UI";
    private static final int ARC = 30;

    // ---- proprietà ----------------------------------------------------------
    private String titolo = "Titolo quiz";
    private String nomeConduttore = "Nome conduttore";
    private String etichetta = "TV SHOW";
    private String testoPulsante = "GIOCA";
    private Color coloreAccento = new Color(255, 196, 46);
    private Icon immagineStudio;
    private Icon immagineConduttore;
    private boolean animazioneIngresso = true;
    private int ritardoIngresso = 0;

    // ---- cache immagini -----------------------------------------------------
    private transient BufferedImage studio;
    private transient BufferedImage studioBlur;
    private transient BufferedImage conduttore;
    private transient BufferedImage conduttoreCerchio;
    private int conduttoreCerchioD = -1;

    // ---- stato animazioni ---------------------------------------------------
    private float hover = 0f;
    private float hoverTarget = 0f;
    private float btnHover = 0f;
    private float btnTarget = 0f;
    private float intro = 1f;
    private float introTarget = 1f;
    private final transient Timer anim;
    private transient Timer introTimer;
    private final Rectangle buttonRect = new Rectangle();

    public QuizCard() {
        setOpaque(false);
        setPreferredSize(new Dimension(440, 260));
        setMinimumSize(new Dimension(280, 180));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        anim = new Timer(15, e -> step());
        addMouseListener(this);
        addMouseMotionListener(this);
    }

    // =====================================================================
    //  Proprietà (getter / setter)
    // =====================================================================

    public String getTitolo() {
        return titolo;
    }

    public void setTitolo(String titolo) {
        this.titolo = titolo == null ? "" : titolo;
        repaint();
    }

    public String getNomeConduttore() {
        return nomeConduttore;
    }

    public void setNomeConduttore(String nomeConduttore) {
        this.nomeConduttore = nomeConduttore == null ? "" : nomeConduttore;
        repaint();
    }

    public String getEtichetta() {
        return etichetta;
    }

    public void setEtichetta(String etichetta) {
        this.etichetta = etichetta == null ? "" : etichetta;
        repaint();
    }

    public String getTestoPulsante() {
        return testoPulsante;
    }

    public void setTestoPulsante(String testoPulsante) {
        this.testoPulsante = testoPulsante == null ? "" : testoPulsante;
        repaint();
    }

    public Color getColoreAccento() {
        return coloreAccento;
    }

    public void setColoreAccento(Color coloreAccento) {
        this.coloreAccento = coloreAccento == null ? new Color(255, 196, 46) : coloreAccento;
        repaint();
    }

    public Icon getImmagineStudio() {
        return immagineStudio;
    }

    public void setImmagineStudio(Icon immagineStudio) {
        this.immagineStudio = immagineStudio;
        this.studio = toImage(immagineStudio);
        this.studioBlur = blur(studio);
        repaint();
    }

    public Icon getImmagineConduttore() {
        return immagineConduttore;
    }

    public void setImmagineConduttore(Icon immagineConduttore) {
        this.immagineConduttore = immagineConduttore;
        this.conduttore = toImage(immagineConduttore);
        this.conduttoreCerchioD = -1;
        repaint();
    }

    public boolean isAnimazioneIngresso() {
        return animazioneIngresso;
    }

    public void setAnimazioneIngresso(boolean animazioneIngresso) {
        this.animazioneIngresso = animazioneIngresso;
    }

    /** Ritardo (in millisecondi) prima dell'animazione di ingresso: utile per farle comparire a cascata. */
    public int getRitardoIngresso() {
        return ritardoIngresso;
    }

    public void setRitardoIngresso(int ritardoIngresso) {
        this.ritardoIngresso = Math.max(0, ritardoIngresso);
    }

    // =====================================================================
    //  Evento "action"
    // =====================================================================

    public void addActionListener(ActionListener l) {
        listenerList.add(ActionListener.class, l);
    }

    public void removeActionListener(ActionListener l) {
        listenerList.remove(ActionListener.class, l);
    }

    protected void fireActionPerformed() {
        ActionEvent ev = new ActionEvent(this, ActionEvent.ACTION_PERFORMED, titolo);
        for (ActionListener l : listenerList.getListeners(ActionListener.class)) {
            l.actionPerformed(ev);
        }
    }

    // =====================================================================
    //  Animazioni
    // =====================================================================

    @Override
    @SuppressWarnings("deprecation")
    public void addNotify() {
        super.addNotify();
        if (animazioneIngresso && !java.beans.Beans.isDesignTime()) {
            intro = 0f;
            introTarget = 0f;
            if (introTimer != null) {
                introTimer.stop();
            }
            introTimer = new Timer(ritardoIngresso, e -> {
                introTarget = 1f;
                anim.start();
            });
            introTimer.setRepeats(false);
            introTimer.start();
        }
    }

    @Override
    public void removeNotify() {
        if (introTimer != null) {
            introTimer.stop();
        }
        anim.stop();
        intro = 1f;
        introTarget = 1f;
        super.removeNotify();
    }

    private void step() {
        hover = approach(hover, hoverTarget);
        btnHover = approach(btnHover, btnTarget);
        intro = approach(intro, introTarget);
        repaint();
        if (hover == hoverTarget && btnHover == btnTarget && intro == introTarget) {
            anim.stop();
        }
    }

    private static float approach(float v, float t) {
        float d = t - v;
        if (Math.abs(d) < 0.015f) {
            return t;
        }
        return v + d * 0.22f;
    }

    // =====================================================================
    //  Mouse
    // =====================================================================

    @Override
    public void mouseEntered(MouseEvent e) {
        hoverTarget = 1f;
        anim.start();
    }

    @Override
    public void mouseExited(MouseEvent e) {
        hoverTarget = 0f;
        btnTarget = 0f;
        anim.start();
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        float t = buttonRect.contains(e.getPoint()) ? 1f : 0f;
        if (t != btnTarget) {
            btnTarget = t;
            anim.start();
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (contains(e.getPoint())) {
            fireActionPerformed();
        }
    }

    @Override
    public void mouseDragged(MouseEvent e) {
    }

    @Override
    public void mouseClicked(MouseEvent e) {
    }

    @Override
    public void mousePressed(MouseEvent e) {
    }

    // =====================================================================
    //  Disegno
    // =====================================================================

    @Override
    protected void paintComponent(Graphics g0) {
        int cw = getWidth();
        int ch = getHeight();
        if (cw < 40 || ch < 40) {
            return;
        }

        Graphics2D g = (Graphics2D) g0.create();
        applyHints(g);

        Color accent = coloreAccento;
        Color accentLight = mix(accent, Color.WHITE, 0.35f);

        int inset = Math.round(7 * (1 - hover));
        int x = inset;
        int y = inset;
        int w = cw - 2 * inset;
        int h = ch - 2 * inset;

        // ingresso: dissolvenza + scorrimento dal basso
        g.translate(0, Math.round((1 - intro) * 24));
        if (intro < 1f) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, intro))));
        }

        BufferedImage buf = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D b = buf.createGraphics();
        applyHints(b);

        double zoom = 1.0 + 0.07 * hover;

        // 1) sfondo
        if (studio != null) {
            drawCover(b, studio, 0, 0, w, h, 0.5f, zoom);
        } else {
            b.setPaint(new GradientPaint(0, 0, mix(accent, Color.BLACK, 0.55f), w, h, new Color(12, 14, 34)));
            b.fillRect(0, 0, w, h);
        }

        // 2) velature
        b.setColor(new Color(0, 0, 0, (int) (125 - 50 * hover)));
        b.fillRect(0, 0, w, h);
        b.setPaint(new GradientPaint(0, h * 0.25f, new Color(0, 0, 0, 0), 0, h, new Color(0, 0, 0, 170)));
        b.fillRect(0, 0, w, h);
        b.setPaint(new GradientPaint(0, 0, alpha(accent, (int) (80 + 50 * hover)), w, h, alpha(accent, 0)));
        b.fillRect(0, 0, w, h);

        // 3) misure del pannello di vetro (proporzionali alla card)
        int margin = Math.max(10, Math.round(w * 0.032f));
        int glassH = clamp(Math.round(h * 0.54f), 104, 190);
        int gx = margin;
        int gw = w - 2 * margin;
        int gy = h - glassH - margin;
        paintGlass(b, gx, gy, gw, glassH, w, h, zoom, accent);

        // 4) ritratto del conduttore
        int d = Math.min(Math.round(glassH * 0.64f), Math.round(gw * 0.24f));
        int pad = Math.round(glassH * 0.15f);
        int px = gx + pad + 4;
        int py = gy + (glassH - d) / 2;
        if (conduttoreCerchio == null || conduttoreCerchioD != d) {
            conduttoreCerchio = circle(conduttore, d);
            conduttoreCerchioD = d;
        }
        b.setColor(new Color(255, 255, 255, 45));
        b.fill(new Ellipse2D.Float(px - 5, py - 5, d + 10, d + 10));
        b.drawImage(conduttoreCerchio, px, py, null);
        b.setStroke(new BasicStroke(3f));
        b.setPaint(new GradientPaint(px, py, accentLight, px + d, py + d, accent));
        b.draw(new Ellipse2D.Float(px - 3.5f, py - 3.5f, d + 7, d + 7));

        // 5) testi e tasto
        int tx = px + d + Math.round(pad * 1.2f);
        int availW = gx + gw - pad - tx;

        int bh = clamp(Math.round(glassH * 0.23f), 24, 36);
        int gap = Math.round(glassH * 0.06f);

        int size = clamp(Math.round(glassH * 0.15f), 14, 28);
        Font titleFont;
        FontMetrics titleFm;
        Font hostFont;
        FontMetrics hostFm;
        List<String> lines;
        int blockH;
        while (true) {
            titleFont = new Font(FONT, Font.BOLD, size);
            titleFm = b.getFontMetrics(titleFont);
            hostFont = new Font(FONT, Font.PLAIN, Math.max(11, Math.round(size * 0.6f)));
            hostFm = b.getFontMetrics(hostFont);
            lines = wrap(titolo, titleFm, availW);
            blockH = lines.size() * titleFm.getHeight() + 3 + hostFm.getHeight() + gap + bh;
            boolean fits = lines.size() <= 2 && blockH <= glassH - 16;
            for (String l : lines) {
                if (titleFm.stringWidth(l) > availW) {
                    fits = false;
                }
            }
            if (fits || size <= 12) {
                break;
            }
            size--;
        }

        int ty = gy + (glassH - blockH) / 2;

        b.setFont(titleFont);
        for (String line : lines) {
            b.setColor(new Color(0, 0, 0, 90));
            b.drawString(line, tx + 1, ty + titleFm.getAscent() + 1);
            b.setColor(Color.WHITE);
            b.drawString(line, tx, ty + titleFm.getAscent());
            ty += titleFm.getHeight();
        }
        ty += 3;

        b.setFont(hostFont);
        b.setColor(accentLight);
        b.drawString(clip(nomeConduttore, hostFm, availW), tx, ty + hostFm.getAscent());
        ty += hostFm.getHeight() + gap;

        paintButton(b, tx, ty, bh, accent);
        buttonRect.setBounds(x + tx, y + ty, buttonRect.width, bh);

        // 6) etichetta in alto a sinistra
        if (etichetta != null && !etichetta.isEmpty()) {
            Font ef = new Font(FONT, Font.BOLD, 11).deriveFont(Map.of(TextAttribute.TRACKING, 0.15f));
            FontMetrics efm = b.getFontMetrics(ef);
            int ph = 26;
            int pw = efm.stringWidth(etichetta.toUpperCase()) + 40;
            RoundRectangle2D pill = new RoundRectangle2D.Float(16, 16, pw, ph, ph, ph);
            b.setColor(new Color(0, 0, 0, 100));
            b.fill(pill);
            b.setColor(new Color(255, 255, 255, 90));
            b.setStroke(new BasicStroke(1f));
            b.draw(pill);
            b.setColor(accent);
            b.fill(new Ellipse2D.Float(16 + 12, 16 + ph / 2f - 3.5f, 7, 7));
            b.setFont(ef);
            b.setColor(Color.WHITE);
            b.drawString(etichetta.toUpperCase(), 16 + 26, 16 + (ph - efm.getHeight()) / 2 + efm.getAscent());
        }

        // 7) maschera arrotondata
        b.dispose();
        mask(buf, new RoundRectangle2D.Float(0, 0, w, h, ARC, ARC));

        g.drawImage(buf, x, y, null);

        // bordo luminoso
        g.setStroke(new BasicStroke(2f));
        g.setColor(alpha(accentLight, (int) (70 + 160 * hover)));
        g.draw(new RoundRectangle2D.Float(x + 1, y + 1, w - 2, h - 2, ARC, ARC));

        g.dispose();
    }

    private void paintButton(Graphics2D b, int bx, int by, int bh, Color accent) {
        String text = testoPulsante == null ? "" : testoPulsante.toUpperCase();
        Font bf = new Font(FONT, Font.BOLD, Math.max(10, Math.round(bh * 0.38f)))
                .deriveFont(Map.of(TextAttribute.TRACKING, 0.12f));
        FontMetrics bfm = b.getFontMetrics(bf);
        int padX = Math.round(bh * 0.5f);
        int gapIcon = Math.round(bh * 0.25f);
        int iconW = Math.round(bh * 0.28f);
        int iconH = Math.round(bh * 0.36f);
        int textW = text.isEmpty() ? 0 : bfm.stringWidth(text);
        int bw = text.isEmpty() ? bh : padX * 2 + textW + gapIcon + iconW;
        buttonRect.setSize(bw, bh);

        double lum = (0.299 * accent.getRed() + 0.587 * accent.getGreen() + 0.114 * accent.getBlue()) / 255.0;
        Color fg = lum > 0.6 ? new Color(25, 25, 40) : Color.WHITE;

        float emph = Math.max(hover * 0.6f, btnHover);
        RoundRectangle2D pill = new RoundRectangle2D.Float(bx, by, bw, bh, bh, bh);

        if (btnHover > 0.01f) {
            b.setColor(alpha(accent, (int) (70 * btnHover)));
            b.setStroke(new BasicStroke(5f));
            b.draw(new RoundRectangle2D.Float(bx - 1, by - 1, bw + 2, bh + 2, bh + 2, bh + 2));
        }
        b.setColor(alpha(mix(accent, Color.WHITE, 0.3f * btnHover), (int) (190 + 65 * emph)));
        b.fill(pill);

        int cy = by + bh / 2;
        int iconX;
        if (text.isEmpty()) {
            iconX = bx + (bw - iconW) / 2 + 1;
        } else {
            b.setFont(bf);
            b.setColor(fg);
            b.drawString(text, bx + padX, by + (bh - bfm.getHeight()) / 2 + bfm.getAscent());
            iconX = bx + padX + textW + gapIcon;
        }
        b.setColor(fg);
        b.fill(new Polygon(new int[]{iconX, iconX, iconX + iconW},
                new int[]{cy - iconH / 2, cy + iconH / 2, cy}, 3));
    }

    /** Pannello semitrasparente con sfondo sfocato (effetto vetro smerigliato). */
    private void paintGlass(Graphics2D b, int gx, int gy, int gw, int gh, int cardW, int cardH,
            double zoom, Color accent) {
        BufferedImage glass = new BufferedImage(gw, gh, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = glass.createGraphics();
        applyHints(g);

        if (studioBlur != null) {
            g.translate(-gx, -gy);
            drawCover(g, studioBlur, 0, 0, cardW, cardH, 0.5f, zoom);
            g.translate(gx, gy);
        } else {
            g.setColor(mix(accent, Color.BLACK, 0.6f));
            g.fillRect(0, 0, gw, gh);
        }

        g.setColor(new Color(10, 12, 30, 105));
        g.fillRect(0, 0, gw, gh);
        g.setPaint(new GradientPaint(0, 0, new Color(255, 255, 255, 70), 0, gh, new Color(255, 255, 255, 12)));
        g.fillRect(0, 0, gw, gh);

        g.dispose();
        mask(glass, new RoundRectangle2D.Float(0, 0, gw, gh, 24, 24));

        b.drawImage(glass, gx, gy, null);
        b.setStroke(new BasicStroke(1.2f));
        b.setColor(new Color(255, 255, 255, 95));
        b.draw(new RoundRectangle2D.Float(gx + 0.5f, gy + 0.5f, gw - 1, gh - 1, 24, 24));
    }

    // =====================================================================
    //  Utilità
    // =====================================================================

    private static void applyHints(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    /** Ritaglia l'immagine lasciando visibile solo la forma data (bordi anti-aliasing). */
    private static void mask(BufferedImage img, Shape shape) {
        BufferedImage m = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D mg = m.createGraphics();
        applyHints(mg);
        mg.setColor(Color.WHITE);
        mg.fill(shape);
        mg.dispose();
        Graphics2D g = img.createGraphics();
        g.setComposite(AlphaComposite.DstIn);
        g.drawImage(m, 0, 0, null);
        g.dispose();
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    private static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a)));
    }

    private static Color mix(Color c, Color other, float t) {
        return new Color(
                (int) (c.getRed() + (other.getRed() - c.getRed()) * t),
                (int) (c.getGreen() + (other.getGreen() - c.getGreen()) * t),
                (int) (c.getBlue() + (other.getBlue() - c.getBlue()) * t));
    }

    private static BufferedImage toImage(Icon icon) {
        if (icon == null || icon.getIconWidth() <= 0 || icon.getIconHeight() <= 0) {
            return null;
        }
        BufferedImage bi = new BufferedImage(icon.getIconWidth(), icon.getIconHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = bi.createGraphics();
        icon.paintIcon(null, g, 0, 0);
        g.dispose();
        return bi;
    }

    private static void drawCover(Graphics2D g, Image img, int x, int y, int w, int h, float focusY, double zoom) {
        int iw = img.getWidth(null);
        int ih = img.getHeight(null);
        double scale = Math.max((double) w / iw, (double) h / ih) * zoom;
        int dw = (int) Math.ceil(iw * scale);
        int dh = (int) Math.ceil(ih * scale);
        int dx = x + (w - dw) / 2;
        int dy = y + (int) ((h - dh) * focusY);
        g.drawImage(img, dx, dy, dw, dh, null);
    }

    /** Sfocatura veloce: riduzione progressiva; l'ingrandimento bilineare completa l'effetto. */
    private static BufferedImage blur(BufferedImage src) {
        if (src == null) {
            return null;
        }
        int targetW = Math.max(8, src.getWidth() / 18);
        int targetH = Math.max(8, src.getHeight() / 18);
        BufferedImage cur = src;
        while (cur.getWidth() > targetW || cur.getHeight() > targetH) {
            int nw = Math.max(targetW, cur.getWidth() / 2);
            int nh = Math.max(targetH, cur.getHeight() / 2);
            BufferedImage next = new BufferedImage(nw, nh, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = next.createGraphics();
            applyHints(g);
            g.drawImage(cur, 0, 0, nw, nh, null);
            g.dispose();
            cur = next;
        }
        return cur;
    }

    /** Ritaglia in un cerchio; se manca l'immagine disegna una sagoma segnaposto. */
    private static BufferedImage circle(BufferedImage src, int d) {
        BufferedImage out = new BufferedImage(d, d, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        applyHints(g);
        if (src != null) {
            drawCover(g, src, 0, 0, d, d, 0.25f, 1.0);
        } else {
            g.setPaint(new GradientPaint(0, 0, new Color(255, 255, 255, 90), d, d, new Color(255, 255, 255, 30)));
            g.fillRect(0, 0, d, d);
            g.setColor(new Color(255, 255, 255, 120));
            g.fill(new Ellipse2D.Float(d * 0.32f, d * 0.18f, d * 0.36f, d * 0.36f));
            g.fill(new Ellipse2D.Float(d * 0.16f, d * 0.60f, d * 0.68f, d * 0.60f));
        }
        g.dispose();
        mask(out, new Ellipse2D.Float(0, 0, d, d));
        return out;
    }

    private static List<String> wrap(String text, FontMetrics fm, int maxW) {
        List<String> lines = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (String word : text.split(" ")) {
            String test = cur.length() == 0 ? word : cur + " " + word;
            if (cur.length() == 0 || fm.stringWidth(test) <= maxW) {
                cur.setLength(0);
                cur.append(test);
            } else {
                lines.add(cur.toString());
                cur.setLength(0);
                cur.append(word);
            }
        }
        if (cur.length() > 0) {
            lines.add(cur.toString());
        }
        return lines;
    }

    private static String clip(String s, FontMetrics fm, int maxW) {
        if (s == null || fm.stringWidth(s) <= maxW) {
            return s == null ? "" : s;
        }
        String ell = "…";
        int n = s.length();
        while (n > 0 && fm.stringWidth(s.substring(0, n) + ell) > maxW) {
            n--;
        }
        return s.substring(0, n) + ell;
    }
}

package buccialexquizzone;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.MultipleGradientPaint;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * Barra di avanzamento in stile "Avanti un altro!".
 *
 * Una fila di quadratini con una pallina che indica la domanda corrente,
 * un riquadro con il premio e un badge circolare.
 *
 *  - rispostaEsatta(): la pallina avanza di una posizione e il quadratino
 *    lasciato indietro si schiaccia e diventa verde.
 *  - rispostaErrata(): il quadratino corrente si schiaccia e diventa rosso,
 *    le risposte esatte date in precedenza diventano gialle e la pallina
 *    avanza (la barra prosegue per il concorrente successivo).
 *  - azzera(): riporta la barra allo stato iniziale.
 *
 * Il componente ha lo sfondo trasparente, quindi si può sovrapporre a
 * qualsiasi immagine o pannello. Tutte le impostazioni sono proprietà
 * JavaBean modificabili dalla finestra "Properties" di NetBeans.
 *
 * @author bucci.alex
 */
public class BarraProgressoQuiz extends JPanel {

    private static final String FONT = "Segoe UI";

    private static final int NORMALE = 0;
    private static final int ESATTA = 1;
    private static final int STORICA = 2;
    private static final int ERRATA = 3;

    // ---- proprietà ----------------------------------------------------------
    private int quadratini = 20;
    private String premio = "100.000";
    private String testoBadge = "0";
    private boolean badgeVisibile = true;
    private boolean animazioni = true;
    private Color coloreBase = new Color(70, 115, 235);
    private Color coloreEsatta = new Color(90, 205, 60);
    private Color coloreStorica = new Color(255, 205, 40);
    private Color coloreErrata = new Color(228, 48, 48);

    // ---- stato --------------------------------------------------------------
    private int[] stato;
    private float[] schiacciamento;
    private Color[] colore;
    private int posizione = 0;      // casella in cui si trova la pallina (== quadratini: percorso finito)
    private float ballFrom = 0f;
    private float ballTo = 0f;
    private float ballT = 1f;
    private float glow = 0f;
    private final transient Timer anim;

    public BarraProgressoQuiz() {
        setOpaque(false);
        setPreferredSize(new Dimension(560, 84));
        setMinimumSize(new Dimension(300, 60));
        anim = new Timer(15, e -> step());
        alloca();
    }

    // =====================================================================
    //  Azioni
    // =====================================================================

    /** Risposta esatta: la pallina avanza e il quadratino lasciato diventa verde e schiacciato. */
    public void rispostaEsatta() {
        if (isCompletata()) {
            return;
        }
        stato[posizione] = ESATTA;
        muoviPallina(posizione + 1);
    }

    /** Risposta errata: il quadratino corrente diventa rosso, le risposte precedenti gialle. */
    public void rispostaErrata() {
        if (isCompletata()) {
            return;
        }
        for (int i = 0; i < posizione; i++) {
            if (stato[i] == ESATTA) {
                stato[i] = STORICA;
            }
        }
        stato[posizione] = ERRATA;
        muoviPallina(posizione + 1);
    }

    /** Riporta la barra allo stato iniziale. */
    public void azzera() {
        alloca();
        anim.stop();
        repaint();
        fireStateChanged();
    }

    /** Casella corrente (0 = inizio, uguale al numero di quadratini = percorso finito). */
    public int getPosizione() {
        return posizione;
    }

    /** Numero di quadratini rossi. */
    public int getErrori() {
        int n = 0;
        for (int s : stato) {
            if (s == ERRATA) {
                n++;
            }
        }
        return n;
    }

    /** Numero di risposte esatte totali (verdi + gialle). */
    public int getRisposteEsatte() {
        int n = 0;
        for (int s : stato) {
            if (s == ESATTA || s == STORICA) {
                n++;
            }
        }
        return n;
    }

    public boolean isCompletata() {
        return posizione >= quadratini;
    }

    // =====================================================================
    //  Proprietà
    // =====================================================================

    public int getQuadratini() {
        return quadratini;
    }

    /** Numero di quadratini della barra (da 3 a 60). Cambiandolo la barra viene azzerata. */
    public void setQuadratini(int quadratini) {
        this.quadratini = Math.max(3, Math.min(60, quadratini));
        alloca();
        repaint();
    }

    public String getPremio() {
        return premio;
    }

    public void setPremio(String premio) {
        this.premio = premio == null ? "" : premio;
        repaint();
    }

    public String getTestoBadge() {
        return testoBadge;
    }

    public void setTestoBadge(String testoBadge) {
        this.testoBadge = testoBadge == null ? "" : testoBadge;
        repaint();
    }

    public boolean isBadgeVisibile() {
        return badgeVisibile;
    }

    public void setBadgeVisibile(boolean badgeVisibile) {
        this.badgeVisibile = badgeVisibile;
        repaint();
    }

    public boolean isAnimazioni() {
        return animazioni;
    }

    public void setAnimazioni(boolean animazioni) {
        this.animazioni = animazioni;
    }

    public Color getColoreBase() {
        return coloreBase;
    }

    public void setColoreBase(Color c) {
        this.coloreBase = c == null ? new Color(70, 115, 235) : c;
        sincronizzaColori();
    }

    public Color getColoreEsatta() {
        return coloreEsatta;
    }

    public void setColoreEsatta(Color c) {
        this.coloreEsatta = c == null ? new Color(90, 205, 60) : c;
        sincronizzaColori();
    }

    public Color getColoreStorica() {
        return coloreStorica;
    }

    public void setColoreStorica(Color c) {
        this.coloreStorica = c == null ? new Color(255, 205, 40) : c;
        sincronizzaColori();
    }

    public Color getColoreErrata() {
        return coloreErrata;
    }

    public void setColoreErrata(Color c) {
        this.coloreErrata = c == null ? new Color(228, 48, 48) : c;
        sincronizzaColori();
    }

    // =====================================================================
    //  Evento "change" (scatta dopo ogni risposta e dopo l'azzeramento)
    // =====================================================================

    public void addChangeListener(ChangeListener l) {
        listenerList.add(ChangeListener.class, l);
    }

    public void removeChangeListener(ChangeListener l) {
        listenerList.remove(ChangeListener.class, l);
    }

    protected void fireStateChanged() {
        ChangeEvent ev = new ChangeEvent(this);
        for (ChangeListener l : listenerList.getListeners(ChangeListener.class)) {
            l.stateChanged(ev);
        }
    }

    // =====================================================================
    //  Logica interna e animazione
    // =====================================================================

    private void alloca() {
        stato = new int[quadratini];
        schiacciamento = new float[quadratini];
        colore = new Color[quadratini];
        for (int i = 0; i < quadratini; i++) {
            colore[i] = coloreBase;
        }
        posizione = 0;
        ballFrom = 0f;
        ballTo = 0f;
        ballT = 1f;
        glow = 0f;
    }

    private void sincronizzaColori() {
        for (int i = 0; i < quadratini; i++) {
            colore[i] = coloreDi(stato[i]);
        }
        repaint();
    }

    private Color coloreDi(int st) {
        switch (st) {
            case ESATTA:
                return coloreEsatta;
            case STORICA:
                return coloreStorica;
            case ERRATA:
                return coloreErrata;
            default:
                return coloreBase;
        }
    }

    private void muoviPallina(int nuova) {
        ballFrom = posizionePallina();
        posizione = nuova;
        ballTo = nuova;
        if (animazioni) {
            ballT = 0f;
            anim.start();
        } else {
            ballFrom = ballTo;
            ballT = 1f;
            for (int i = 0; i < quadratini; i++) {
                schiacciamento[i] = stato[i] != NORMALE ? 1f : 0f;
                colore[i] = coloreDi(stato[i]);
            }
            glow = isCompletata() ? 1f : 0f;
        }
        repaint();
        fireStateChanged();
    }

    private float posizionePallina() {
        float t = ballT * ballT * (3 - 2 * ballT);
        return ballFrom + (ballTo - ballFrom) * t;
    }

    private void step() {
        boolean attivo = false;

        if (ballT < 1f) {
            ballT = Math.min(1f, ballT + 0.05f);
            attivo = true;
        }
        for (int i = 0; i < quadratini; i++) {
            float t = stato[i] != NORMALE ? 1f : 0f;
            if (schiacciamento[i] != t) {
                float d = t - schiacciamento[i];
                schiacciamento[i] = Math.abs(d) < 0.02f ? t : schiacciamento[i] + d * 0.2f;
                attivo = true;
            }
            Color tc = coloreDi(stato[i]);
            if (!colore[i].equals(tc)) {
                colore[i] = vicini(colore[i], tc) ? tc : lerp(colore[i], tc, 0.16f);
                attivo = true;
            }
        }
        float gt = (isCompletata() && ballT >= 1f) ? 1f : 0f;
        if (glow != gt) {
            float d = gt - glow;
            glow = Math.abs(d) < 0.02f ? gt : glow + d * 0.15f;
            attivo = true;
        }

        repaint();
        if (!attivo) {
            anim.stop();
        }
    }

    // =====================================================================
    //  Disegno
    // =====================================================================

    @Override
    protected void paintComponent(Graphics g0) {
        int w = getWidth();
        int h = getHeight();
        if (w < 80 || h < 30) {
            return;
        }
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        int margin = Math.max(4, h / 14);
        int boxH = Math.max(18, Math.round(h * 0.32f));
        int bevel = Math.round(boxH * 0.28f);

        Font premioFont = new Font(FONT, Font.BOLD, Math.max(10, Math.round(boxH * 0.58f)));
        FontMetrics pfm = g.getFontMetrics(premioFont);
        int textW = pfm.stringWidth(premio);
        int boxW = Math.max(textW + bevel + Math.round(boxH * 0.9f), Math.round(w * 0.18f));
        int boxX = w - boxW - margin;
        int boxY = h - margin - boxH;
        int cy = boxY + boxH / 2;

        float barX0 = margin + 2;
        float barX1 = boxX - boxH * 0.3f;
        float pitch = (barX1 - barX0) / quadratini;
        float sq = Math.min(pitch * 0.74f, boxH * 0.55f);
        float baseY = cy + sq / 2f;

        float bp = posizionePallina();

        // ---- quadratini ----
        for (int i = 0; i < quadratini; i++) {
            boolean coperto = stato[i] == NORMALE && Math.abs(bp - i) < 0.5f && !isCompletata();
            if (coperto) {
                continue;
            }
            float cx = barX0 + pitch * (i + 0.5f);
            float size = sq * (i == quadratini - 1 ? 1.3f : 1f);
            float s = schiacciamento[i];
            float hh = size * (1 - 0.72f * s);
            float ww = size * (1 + 0.18f * s);
            disegnaQuadratino(g, cx - ww / 2, baseY - hh, ww, hh, colore[i], s);
        }

        // ---- pallina ----
        float db = sq * 1.5f;
        float bx = barX0 + pitch * (bp + 0.5f);
        float hopMax = sq * 1.1f;
        float hop = (ballFrom != ballTo) ? (float) Math.sin(Math.PI * ballT) * hopMax : 0f;
        float by = baseY - db / 2f - hop;

        float hopK = hopMax > 0 ? hop / hopMax : 0f;
        float shW = db * 0.95f * (1 - 0.35f * hopK);
        g.setColor(new Color(0, 0, 0, (int) (80 * (1 - 0.6f * hopK))));
        g.fill(new Ellipse2D.Float(bx - shW / 2, baseY - db * 0.08f, shW, db * 0.2f));

        Color verde = coloreEsatta;
        g.setPaint(new RadialGradientPaint(
                new Point2D.Float(bx, by), db * 0.62f,
                new Point2D.Float(bx - db * 0.2f, by - db * 0.24f),
                new float[]{0f, 0.45f, 1f},
                new Color[]{mix(verde, Color.WHITE, 0.75f), verde, mix(verde, Color.BLACK, 0.55f)},
                MultipleGradientPaint.CycleMethod.NO_CYCLE));
        g.fill(new Ellipse2D.Float(bx - db / 2, by - db / 2, db, db));
        g.setColor(new Color(255, 255, 255, 150));
        g.fill(new Ellipse2D.Float(bx - db * 0.28f, by - db * 0.38f, db * 0.3f, db * 0.2f));

        // ---- riquadro del premio ----
        if (glow > 0.01f) {
            g.setColor(new Color(255, 215, 80, (int) (120 * glow)));
            g.setStroke(new BasicStroke(6f));
            g.draw(new RoundRectangle2D.Float(boxX - 2, boxY - 2, boxW + 4, boxH + 4, 8, 8));
        }
        Color faccia = mix(coloreBase, new Color(40, 60, 200), 0.35f);
        g.setColor(mix(faccia, Color.BLACK, 0.45f));
        g.fill(new RoundRectangle2D.Float(boxX, boxY, boxW, boxH, 6, 6));
        g.setPaint(new GradientPaint(0, boxY, mix(faccia, Color.WHITE, 0.35f), 0, boxY + boxH, mix(faccia, Color.BLACK, 0.1f)));
        g.fill(new RoundRectangle2D.Float(boxX + bevel, boxY, boxW - bevel, boxH, 6, 6));
        g.setColor(new Color(255, 255, 255, 70));
        g.setStroke(new BasicStroke(1f));
        g.draw(new RoundRectangle2D.Float(boxX + 0.5f, boxY + 0.5f, boxW - 1, boxH - 1, 6, 6));

        g.setFont(premioFont);
        int tx = boxX + boxW - Math.round(boxH * 0.35f) - textW;
        int ty = boxY + (boxH - pfm.getHeight()) / 2 + pfm.getAscent();
        g.setColor(new Color(0, 0, 40, 130));
        g.drawString(premio, tx + 1, ty + 1);
        g.setColor(Color.WHITE);
        g.drawString(premio, tx, ty);

        // ---- badge circolare ----
        if (badgeVisibile) {
            int d = Math.round(boxH * 1.65f);
            int bcx = boxX + boxW / 2;
            int bcy = Math.max(d / 2 + 1, boxY - 3 - d / 2);
            g.setPaint(new GradientPaint(0, bcy - d / 2f, new Color(235, 240, 250), 0, bcy + d / 2f, new Color(110, 120, 145)));
            g.fill(new Ellipse2D.Float(bcx - d / 2f, bcy - d / 2f, d, d));
            float in = d * 0.09f;
            g.setPaint(new RadialGradientPaint(
                    new Point2D.Float(bcx, bcy - d * 0.1f), d * 0.5f,
                    new float[]{0f, 1f},
                    new Color[]{new Color(60, 85, 140), new Color(14, 22, 52)},
                    MultipleGradientPaint.CycleMethod.NO_CYCLE));
            g.fill(new Ellipse2D.Float(bcx - d / 2f + in, bcy - d / 2f + in, d - 2 * in, d - 2 * in));

            int fs = Math.round(d * (testoBadge.length() > 3 ? 0.30f : 0.40f));
            Font bf = new Font(FONT, Font.BOLD, Math.max(9, fs));
            FontMetrics bfm = g.getFontMetrics(bf);
            g.setFont(bf);
            g.setColor(Color.WHITE);
            g.drawString(testoBadge, bcx - bfm.stringWidth(testoBadge) / 2f,
                    bcy - bfm.getHeight() / 2f + bfm.getAscent());
        }

        g.dispose();
    }

    private static void disegnaQuadratino(Graphics2D g, float x, float y, float w, float h, Color c, float schiacciato) {
        float arc = Math.max(2f, h * 0.28f);
        g.setPaint(new GradientPaint(0, y, mix(c, Color.WHITE, 0.45f), 0, y + h, mix(c, Color.BLACK, 0.12f)));
        g.fill(new RoundRectangle2D.Float(x, y, w, h, arc, arc));
        g.setColor(mix(c, Color.BLACK, 0.45f));
        g.setStroke(new BasicStroke(1f));
        g.draw(new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, w - 1, h - 1, arc, arc));
        if (schiacciato < 0.6f) {
            g.setColor(new Color(255, 255, 255, 110));
            g.fill(new RoundRectangle2D.Float(x + w * 0.15f, y + h * 0.12f, w * 0.7f, Math.max(1.5f, h * 0.12f), 2, 2));
        }
    }

    private static Color mix(Color a, Color b, float t) {
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    private static Color lerp(Color a, Color b, float t) {
        return mix(a, b, t);
    }

    private static boolean vicini(Color a, Color b) {
        return Math.abs(a.getRed() - b.getRed()) + Math.abs(a.getGreen() - b.getGreen())
                + Math.abs(a.getBlue() - b.getBlue()) < 9;
    }
}
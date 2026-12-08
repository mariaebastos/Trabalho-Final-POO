
package jogo.interfaceusuario;

import javax.swing.JPanel;
import java.awt.*;

public class HUDPanel extends JPanel {
    private static final Color ROSA = new Color(234, 181, 204);
    private static final Color CLARO = new Color(255, 243, 235);
    private static final Color DOURADO = new Color(245, 202, 128);
    private static final Color ATIVO = new Color(255, 139, 180);
    private static final Color INATIVO = new Color(146, 88, 113);
    private static final Font ROTULO = new Font("SansSerif", Font.BOLD, 12);
    private static final Font NUMERO = new Font("SansSerif", Font.BOLD, 28);
    private static final int[][] CORACAO = {
            {0,1,1,0,1,1,0}, {1,1,1,1,1,1,1}, {1,1,1,1,1,1,1},
            {0,1,1,1,1,1,0}, {0,0,1,1,1,0,0}, {0,0,0,1,0,0,0}
    };
    private int pontos, vidas = 3, coletados, total = 5;
    private String objetivo = "Colete os baús";

    public HUDPanel() { setPreferredSize(new Dimension(960, 80)); }

    public void atualizarHUD(int pontos, int vidas, int coletados, int total, String objetivo) {
        this.pontos = pontos; this.vidas = vidas; this.coletados = coletados;
        this.total = total; this.objetivo = objetivo; repaint();
    }

    private void rotulo(Graphics2D g, String texto, int x) {
        g.setFont(ROTULO); g.setColor(ROSA); g.drawString(texto, x, 23);
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        // Mantém todo o HUD proporcional à resolução lógica 960x80.
        g2.scale(getWidth() / 960.0, getHeight() / 80.0);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0,0,new Color(73,33,57),960,0,new Color(113,51,78)));
        g2.fillRect(0,0,960,80);
        g2.setColor(new Color(229,138,175)); g2.fillRect(0,77,960,3);
        rotulo(g2,"VIDAS",28);
        for (int i=0; i<3; i++) {
            g2.setColor(i<vidas ? ATIVO : INATIVO);
            for (int y=0; y<CORACAO.length; y++)
                for (int x=0; x<CORACAO[y].length; x++)
                    if (CORACAO[y][x]==1) g2.fillRect(28+i*38+x*4,34+y*4,4,4);
        }
        rotulo(g2,"PONTUAÇÃO",255);
        g2.setColor(DOURADO); g2.setFont(NUMERO); g2.drawString(String.format("%03d",pontos),255,59);
        rotulo(g2,"TESOUROS",466);
        g2.setColor(CLARO); g2.setFont(NUMERO); g2.drawString(coletados+"/"+total,466,59);
        for (int i=0; i<total; i++) {
            g2.setColor(i<coletados ? DOURADO : INATIVO);
            g2.fillRoundRect(535+i*27,40,22,13,4,4);
        }
        rotulo(g2,"MISSÃO",710);
        String titulo = vidas<=0 ? "Fim de jogo" : coletados>=total ? "Missão cumprida!" : coletados>=total-1 ? "Tesouro final liberado!" : objetivo;
        String sub = vidas<=0 || coletados>=total ? "Pressione R para jogar" : coletados>=total-1 ? "Encontre o baú especial" : "Explore o arquipélago";
        g2.setFont(new Font("SansSerif",Font.BOLD,15)); g2.setColor(CLARO); g2.drawString(titulo,710,44);
        g2.setFont(new Font("SansSerif",Font.PLAIN,12)); g2.setColor(ROSA); g2.drawString(sub,710,62);
        g2.setColor(new Color(192,124,154,100));
        for(int x : new int[]{223,434,682}) g2.drawLine(x,17,x,63);
        g2.dispose();
    }
}




package jogo.cenario;

import jogo.entidades.Entidade;
import jogo.entidades.Heroi;
import jogo.nucleo.Jogo;
import javax.swing.JPanel;
import java.awt.*;
import java.awt.image.BufferedImage;

public class DrawPanel extends JPanel {

    public static final int LARGURA = Mapa.LARGURA;
    public static final int ALTURA = Mapa.ALTURA;
    private final Jogo jogo;
    private final Mapa mapa;
    private final BufferedImage cenario;

    public DrawPanel(Jogo jogo) {
        this.jogo = jogo;
        mapa = jogo.getMapa();
        setPreferredSize(new Dimension(LARGURA, ALTURA));
        setBackground(new Color(25, 89, 127));
        setDoubleBuffered(true);
        setFocusable(true);
        cenario = criarCenario();
    }

    private BufferedImage criarCenario() {
        BufferedImage imagem = new BufferedImage(LARGURA, ALTURA, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = imagem.createGraphics();
        // Mesma rasterização sem suavização usada nas máscaras do Mapa.
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setPaint(new TexturePaint(Sprites.AGUA, new Rectangle(0, 0, 256, 256)));
        g.fillRect(0, 0, LARGURA, ALTURA);
        desenharBarreiras(g);
        desenharRecifes(g);
        desenharIlhas(g);
        g.dispose();
        return imagem;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        // Desenha em coordenadas lógicas 960x560, ampliadas para o espaço disponível.
        g2.scale(getWidth() / (double) LARGURA, getHeight() / (double) ALTURA);
        g2.drawImage(cenario, 0, 0, null);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        desenharAreaAtaque(g2);
        for (Entidade entidade : jogo.getEntidades()) entidade.desenhar(g2);
        if (jogo.isVitoria() || jogo.isDerrota()) desenharResultado(g2);
        g2.dispose();
    }

    private void desenharBarreiras(Graphics2D g) {
        g.setColor(new Color(20, 55, 77));
        for (Rectangle r : mapa.getBarreiras()) g.fill(r);
    }

    private void desenharRecifes(Graphics2D g) {
        TexturePaint textura = new TexturePaint(Sprites.CORAL,
                new Rectangle(0, 0, 144, 96));
        for (Shape forma : mapa.getRecifes()) {
            // A base torna todo o contorno sólido visível, mesmo se a textura tiver transparência.
            g.setColor(new Color(47, 35, 80));
            g.fill(forma);
            g.setPaint(textura);
            g.fill(forma);
        }
    }

    private void desenharIlhas(Graphics2D g) {
        for (Shape ilha : mapa.getIlhas()) {
            Rectangle r = ilha.getBounds();
            Graphics2D areia = (Graphics2D) g.create();
            areia.setColor(new Color(229, 201, 151));
            areia.fill(ilha);
            areia.clip(ilha);
            areia.setColor(new Color(211, 181, 133));
            for (int y = r.y + 7; y < r.y + r.height; y += 12) {
                for (int x = r.x + 7; x < r.x + r.width; x += 13)
                    areia.fillRect(x + (x + y) % 5, y, 2, 2);
            }
            areia.dispose();
        }
    }

    private void desenharAreaAtaque(Graphics2D g) {
        Heroi heroi = jogo.getHeroi();
        if (!heroi.isAtacando()) return;
        double raio = heroi.getRaioAtaque(System.nanoTime() / 1_000_000);
        int x = (int)Math.round(heroi.getCentroX() - raio);
        int y = (int)Math.round(heroi.getCentroY() - raio);
        int tamanho = (int)Math.round(raio * 2);
        g.setColor(new Color(174, 227, 250, 55));
        g.fillOval(x, y, tamanho, tamanho);
        g.setColor(new Color(190, 235, 255));
        g.setStroke(new BasicStroke(2));
        g.drawOval(x, y, tamanho, tamanho);
        g.setStroke(new BasicStroke(1));
    }

    private void centralizar(Graphics2D g, String texto, Font fonte, Color cor, int y) {
        g.setFont(fonte);
        g.setColor(cor);
        g.drawString(texto, (LARGURA - g.getFontMetrics().stringWidth(texto)) / 2, y);
    }

    private void desenharResultado(Graphics2D g) {
        boolean venceu = jogo.isVitoria();
        Color destaque = venceu ? new Color(245, 202, 128) : new Color(255, 151, 188);
        g.setColor(new Color(9, 19, 36, 190));
        g.fillRect(0, 0, LARGURA, ALTURA);
        g.setColor(new Color(12, 14, 28, 150));
        g.fillRoundRect(225, 146, 510, 286, 28, 28);
        g.setPaint(new GradientPaint(0, 136, new Color(83, 35, 64), 0, 422, new Color(40, 25, 48)));
        g.fillRoundRect(225, 136, 510, 286, 28, 28);
        g.setColor(destaque);
        g.fillRoundRect(455, 153, 50, 4, 4, 4);
        centralizar(g, venceu ? "MISSÃO CONCLUÍDA" : "FIM DE JOGO", new Font("SansSerif", Font.BOLD, 13), destaque, 184);
        centralizar(g, venceu ? "Tesouro conquistado!" : "A aventura chegou ao fim", new Font("Serif", Font.BOLD, 31), new Color(255, 243, 235), 229);
        centralizar(g, "Pontos: " + jogo.getPontuacao() + "     •     Tesouros: " + jogo.getTesourosColetados() + "/5", new Font("SansSerif", Font.PLAIN, 17), new Color(234, 181, 204), 270);
        g.setColor(destaque);
        g.fillRoundRect(354, 305, 48, 48, 10, 10);
        g.setColor(new Color(49, 24, 42));
        g.setFont(new Font("SansSerif", Font.BOLD, 23));
        g.drawString("R", 370, 337);
        g.setColor(destaque);
        g.setFont(new Font("SansSerif", Font.BOLD, 19));
        g.drawString("Jogar novamente", 417, 336);
        centralizar(g, "Pressione a tecla R para iniciar outra partida", new Font("SansSerif", Font.PLAIN, 13), new Color(234, 181, 204), 389);
    }
}









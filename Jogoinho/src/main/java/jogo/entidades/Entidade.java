package jogo.entidades;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class Entidade implements Atualizavel {
    protected int x;
    protected int y;
    protected int largura;
    protected int altura;
    protected int velocidade;
    protected BufferedImage sprite;
    protected Color corFallback;
    private BufferedImage imagemExibida;
    private boolean[] pixelsSolidos;

    public Entidade(int x, int y, int largura, int altura,
                    int velocidade, Color corFallback) {
        this.x = x;
        this.y = y;
        this.largura = largura;
        this.altura = altura;
        this.velocidade = velocidade;
        this.corFallback = corFallback;
    }

    public Entidade(int x, int y, int largura, int altura,
                    int velocidade, BufferedImage sprite) {
        this(x, y, largura, altura, velocidade, Color.WHITE, sprite);
    }

    public Entidade(int x, int y, int largura, int altura,
                    int velocidade, Color corFallback, BufferedImage sprite) {
        this(x, y, largura, altura, velocidade, corFallback);
        setSprite(sprite);
    }

    @Override
    public void atualizar() {
    }

    @Override
    public void desenhar(Graphics g) {
        if (sprite != null) {
            g.drawImage(imagemExibida, x, y, null);
        } else {
            g.setColor(corFallback);
            g.fillRect(x, y, largura, altura);
        }
    }

    @Override
    public Rectangle getBounds() {
        return new Rectangle(x, y, largura, altura);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getLargura() {
        return largura;
    }

    public int getAltura() {
        return altura;
    }

    public int getVelocidade() {
        return velocidade;
    }

    public void setX(int x) {
        this.x = x;
    }

    public void setY(int y) {
        this.y = y;
    }

    public void setVelocidade(int velocidade) {
        this.velocidade = velocidade;
    }

    public void setSprite(BufferedImage sprite) {
        this.sprite = sprite;
        imagemExibida = null;
        pixelsSolidos = null;
        if (sprite == null) return;

        // A mesma imagem redimensionada serve ao desenho e à colisão.
        imagemExibida = new BufferedImage(largura, altura,
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = imagemExibida.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        // Remove apenas margens transparentes da área usada no desenho.
        int minX = sprite.getWidth(), minY = sprite.getHeight();
        int maxX = -1, maxY = -1;
        for (int sy = 0; sy < sprite.getHeight(); sy++) {
            for (int sx = 0; sx < sprite.getWidth(); sx++) {
                if ((sprite.getRGB(sx, sy) >>> 24) >= 128) {
                    minX = Math.min(minX, sx); minY = Math.min(minY, sy);
                    maxX = Math.max(maxX, sx); maxY = Math.max(maxY, sy);
                }
            }
        }
        if (maxX >= minX && maxY >= minY) {
            BufferedImage recorte = sprite.getSubimage(minX, minY,
                    maxX - minX + 1, maxY - minY + 1);
            double escala = Math.min(largura / (double) recorte.getWidth(),
                    altura / (double) recorte.getHeight());
            int w = Math.max(1, (int)Math.round(recorte.getWidth() * escala));
            int h = Math.max(1, (int)Math.round(recorte.getHeight() * escala));
            g.drawImage(recorte, (largura - w) / 2, (altura - h) / 2, w, h, null);
        }
        g.dispose();
        pixelsSolidos = new boolean[largura * altura];
        for (int py = 0; py < altura; py++) {
            for (int px = 0; px < largura; px++) {
                pixelsSolidos[py * largura + px] =
                        (imagemExibida.getRGB(px, py) >>> 24) >= 128;
            }
        }
    }

    public boolean pixelSolido(int px, int py) {
        int lx = px - x;
        int ly = py - y;
        return lx >= 0 && ly >= 0 && lx < largura && ly < altura
                && (pixelsSolidos == null || pixelsSolidos[ly * largura + lx]);
    }

    public boolean intersectaMascara(BufferedImage mascara) {
        Rectangle area = getBounds().intersection(new Rectangle(
                0, 0, mascara.getWidth(), mascara.getHeight()));
        for (int py = area.y; py < area.y + area.height; py++) {
            for (int px = area.x; px < area.x + area.width; px++) {
                if (pixelSolido(px, py) && (mascara.getRGB(px, py) >>> 24) != 0)
                    return true;
            }
        }
        return false;
    }

    public boolean intersectaSprite(Rectangle obstaculo) {
        return intersectaForma(obstaculo);
    }

    public boolean intersectaForma(Shape forma) {
        Rectangle area = getBounds().intersection(forma.getBounds());
        for (int py = area.y; py < area.y + area.height; py++) {
            for (int px = area.x; px < area.x + area.width; px++) {
                if (pixelSolido(px, py) && forma.contains(px + 0.5, py + 0.5))
                    return true;
            }
        }
        return false;
    }

    public boolean intersectaEntidade(Entidade outra) {
        return intersectaEntidade(outra, 0, 0);
    }

    private boolean intersectaEntidade(Entidade outra, int dx, int dy) {
        Rectangle deslocada = getBounds();
        deslocada.translate(dx, dy);
        Rectangle area = deslocada.intersection(outra.getBounds());
        for (int py = area.y; py < area.y + area.height; py++) {
            for (int px = area.x; px < area.x + area.width; px++) {
                if (pixelSolido(px - dx, py - dy) && outra.pixelSolido(px, py))
                    return true;
            }
        }
        return false;
    }

    // Contato real, inclusive diagonal, sem distância invisível de dano.
    public boolean tocaEntidade(Entidade outra) {
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (intersectaEntidade(outra, dx, dy)) return true;
            }
        }
        return false;
    }
}




package jogo.cenario;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

public class Sprites {
    public static final BufferedImage BARCO = carregar("/sprites/barco.png");
    public static final BufferedImage SEREIA = carregar("/sprites/sereia.png");
    public static final BufferedImage BAU = carregar("/sprites/bau.png");
    public static final BufferedImage BAU_FINAL = carregar("/sprites/bau_final.png");
    public static final BufferedImage AGUA = carregar("/sprites/agua.png");
    public static final BufferedImage CORAL = carregar("/sprites/coral.png");

    private static BufferedImage carregar(String caminho) {
        try (InputStream arquivo = Sprites.class.getResourceAsStream(caminho)) {
            if (arquivo == null) throw new IllegalStateException("Imagem não encontrada: " + caminho);
            BufferedImage imagem = ImageIO.read(arquivo);
            if (imagem == null) throw new IllegalStateException("Formato inválido: " + caminho);
            return imagem;
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao carregar: " + caminho, e);
        }
    }
}

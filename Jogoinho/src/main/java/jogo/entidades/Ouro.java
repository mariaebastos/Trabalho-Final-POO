package jogo.entidades;

import java.awt.Color;
import java.awt.image.BufferedImage;

public class Ouro extends Entidade {
    private final int valor;
    private final boolean tesouroFinal;

    public Ouro(int x, int y, int largura, int altura, int valor) {
        this(x, y, largura, altura, valor, false);
    }

    public Ouro(int x, int y, int largura, int altura, int valor, boolean tesouroFinal) {
        super(x, y, largura, altura, 0, tesouroFinal ? Color.ORANGE : Color.YELLOW);
        this.valor = valor;
        this.tesouroFinal = tesouroFinal;
    }

    public Ouro(int x, int y, int largura, int altura, int valor, BufferedImage sprite) {
        this(x, y, largura, altura, valor, false, sprite);
    }

    public Ouro(int x, int y, int largura, int altura, int valor,
                boolean tesouroFinal, BufferedImage sprite) {
        super(x, y, largura, altura, 0, Color.YELLOW, sprite);
        this.valor = valor;
        this.tesouroFinal = tesouroFinal;
    }

    public int getValor() {
        return valor;
    }
    public boolean isTesouroFinal() {
        return tesouroFinal;
    }
}



package jogo.entidades;

import java.awt.Color;

public class Heroi extends Entidade {
    private boolean cima;
    private boolean baixo;
    private boolean esquerda;
    private boolean direita;
    private int vidas;
    private int limiteLargura = 960;
    private int limiteAltura = 560;

    private boolean atacando;
    private long inicioAtaqueMs;
    private long proximoAtaqueMs;
    private int idAtaque;

    private static final long DURACAO_ATAQUE_MS = 280;
    private static final long RECARGA_ATAQUE_MS = 200;
    private static final double RAIO_MAXIMO = 68;

    public Heroi(int x, int y, int largura, int altura,
                 int velocidade, Color cor, int vidas) {
        super(x, y, largura, altura, velocidade, cor);
        this.vidas = vidas;
    }

    public void setDirecoes(boolean cima, boolean baixo,
                            boolean esquerda, boolean direita) {
        this.cima = cima;
        this.baixo = baixo;
        this.esquerda = esquerda;
        this.direita = direita;
    }

    @Override
    public void atualizar() {
        if (cima != baixo) y += cima ? -velocidade : velocidade;
        if (esquerda != direita) x += esquerda ? -velocidade : velocidade;
        x = Math.max(0, Math.min(x, limiteLargura - largura));
        y = Math.max(0, Math.min(y, limiteAltura - altura));
    }

    public void setLimites(int largura, int altura) {
        limiteLargura = largura;
        limiteAltura = altura;
    }

    public void tentarAtacar(long agoraMs) {
        if (atacando || agoraMs < proximoAtaqueMs) return;
        atacando = true;
        inicioAtaqueMs = agoraMs;
        idAtaque++;
    }

    public void atualizarAtaque(long agoraMs) {
        if (atacando && agoraMs - inicioAtaqueMs >= DURACAO_ATAQUE_MS) {
            atacando = false;
            proximoAtaqueMs = agoraMs + RECARGA_ATAQUE_MS;
        }
    }

    public boolean isAtacando() {
        return atacando;
    }
    public int getIdAtaque() {
        return idAtaque;
    }
    public double getRaioAtaque(long agoraMs) {
        if (!atacando) return 0;
        double progresso = Math.min(1.0, (agoraMs - inicioAtaqueMs) / (double) DURACAO_ATAQUE_MS);
        return 12 + (RAIO_MAXIMO - 12) * progresso;
    }

    public double getCentroX() {
        return x + largura / 2.0;
    }
    public double getCentroY() {
        return y + altura / 2.0;
    }
    public int getVidas() {
        return vidas;
    }
    public void perderVida() {
        if (vidas > 0) vidas--;
    }
    public void setVidas(int vidas) {
        this.vidas = Math.max(0, vidas);
    }
}
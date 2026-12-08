package jogo.entidades;

import jogo.cenario.Mapa;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public class Inimigo extends Entidade {
    private static final double VELOCIDADE_PERSEGUICAO = 2.5;
    private static final int RAIO_DETECCAO = 90;
    private static final int RAIO_DESISTENCIA = 120;
    private static final int TEMPO_ATORDOADO = 500;
    private static final int DISTANCIA_REPULSAO = 36;
    private final Rectangle patrulha;
    private final int origemX, origemY;
    private int direcao = 1;
    private int vidas = 2;
    private int ultimoAtaqueHeroiRecebido = -1;
    private long atordoadoAte = Long.MIN_VALUE;
    private boolean perseguindo, retornando;
    private double restoX, restoY;
    private Heroi heroiAlvo;
    private Mapa mapaAtual;

    public Inimigo(int x, int y, int tamanho, int velocidade,
                   Color cor, Rectangle patrulha) {
        super(x, y, tamanho, tamanho, velocidade, cor);
        this.patrulha = new Rectangle(patrulha);
        origemX = x;
        origemY = y;
    }

    @Override
    public void atualizar() {
        if (mapaAtual != null) patrulhar(mapaAtual);
    }

    public void atualizar(Heroi heroi, Mapa mapa, long agoraMs) {
        heroiAlvo = heroi;
        mapaAtual = mapa;
        if (!estaVivo() || isAtordoado(agoraMs)) return;
        if (detectouHeroi(heroi)) {
            if (!perseguindo) zerarRestos();
            perseguindo = true;
            retornando = true;
            perseguir(heroi, mapa);
        } else {
            if (perseguindo) zerarRestos();
            perseguindo = false;
            if (retornando) retornar(mapa);
            else atualizar();
        }
    }

    private boolean detectouHeroi(Heroi heroi) {
        double cx = heroi.getCentroX(), cy = heroi.getCentroY();
        int raio = perseguindo ? RAIO_DESISTENCIA : RAIO_DETECCAO;
        return patrulha.contains(cx, cy)
                && Math.hypot(cx - x - largura / 2.0,
                cy - y - altura / 2.0) <= raio;
    }

    private void perseguir(Heroi heroi, Mapa mapa) {
        moverEmDirecao(mapa, heroi.getCentroX() - x - largura / 2.0,
                heroi.getCentroY() - y - altura / 2.0, VELOCIDADE_PERSEGUICAO);
    }

    private void retornar(Mapa mapa) {
        moverEmDirecao(mapa, origemX - x, origemY - y, velocidade);
        if (x == origemX && y == origemY) {
            retornando = false;
            zerarRestos();
        }
    }

    private void patrulhar(Mapa mapa) {
        boolean horizontal = patrulha.width >= patrulha.height;
        int ax = x, ay = y;
        mover(mapa, horizontal ? velocidade * direcao : 0,
                horizontal ? 0 : velocidade * direcao);
        if (x - ax != (horizontal ? velocidade * direcao : 0)
                || y - ay != (horizontal ? 0 : velocidade * direcao))
            direcao *= -1;
    }

    private void zerarRestos() { restoX = restoY = 0; }

    private void moverEmDirecao(Mapa mapa, double dx, double dy, double rapidez) {
        double distancia = Math.hypot(dx, dy);
        if (distancia == 0) { zerarRestos(); return; }
        double fator = Math.min(1, rapidez / distancia);
        double px = dx * fator + restoX, py = dy * fator + restoY;
        int ix = (int) px, iy = (int) py;
        restoX = px - ix;
        restoY = py - iy;
        mover(mapa, ix, iy);
    }

    private boolean posicaoValida(Mapa mapa) {
        return patrulha.contains(getBounds()) && !mapa.colidiuComObstaculo(this)
                && (heroiAlvo == null || !intersectaEntidade(heroiAlvo));
    }

    private void mover(Mapa mapa, int dx, int dy) {
        int passos = Math.max(Math.abs(dx), Math.abs(dy));
        for (int i = 0; i < passos; i++) {
            if (i < Math.abs(dx)) {
                int anterior = x;
                x += Integer.signum(dx);
                if (!posicaoValida(mapa)) { x = anterior; restoX = 0; }
            }
            if (i < Math.abs(dy)) {
                int anterior = y;
                y += Integer.signum(dy);
                if (!posicaoValida(mapa)) { y = anterior; restoY = 0; }
            }
        }
    }

    public void repelir(Heroi heroi, Mapa mapa, long agoraMs) {
        heroiAlvo = heroi;
        atordoadoAte = agoraMs + TEMPO_ATORDOADO;
        retornando = true;
        perseguindo = false;
        zerarRestos();
        double dx = x + largura / 2.0 - heroi.getCentroX();
        double dy = y + altura / 2.0 - heroi.getCentroY();
        double distancia = Math.hypot(dx, dy);
        if (distancia == 0) { dx = 1; distancia = 1; }
        mover(mapa, (int)Math.round(DISTANCIA_REPULSAO * dx / distancia),
                (int)Math.round(DISTANCIA_REPULSAO * dy / distancia));
    }

    public boolean isAtordoado(long agoraMs) { return agoraMs < atordoadoAte; }

    @Override
    public void desenhar(Graphics g) {
        super.desenhar(g);
        if (isAtordoado(System.nanoTime() / 1_000_000)) {
            g.setColor(new Color(255, 221, 144));
            g.drawOval(x + largura / 2 - 5, y - 5, 10, 4);
        }
    }

    public int getVidas() {
        return vidas;
    }
    public boolean estaVivo() {
        return vidas > 0;
    }
    public void perderVida() {
        if (vidas > 0) vidas--;
    }
    public int getUltimoAtaqueHeroiRecebido() {
        return ultimoAtaqueHeroiRecebido;
    }
    public void setUltimoAtaqueHeroiRecebido(int id) {
        ultimoAtaqueHeroiRecebido = id;
    }
}







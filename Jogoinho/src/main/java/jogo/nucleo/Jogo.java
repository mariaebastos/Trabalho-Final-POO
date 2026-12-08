
package jogo.nucleo;

import jogo.cenario.Mapa;
import jogo.cenario.Sprites;
import java.awt.geom.Ellipse2D;
import jogo.entidades.Entidade;
import jogo.entidades.Heroi;
import jogo.entidades.Inimigo;
import jogo.entidades.Ouro;
import jogo.interfaceusuario.GameKeyHandler;

import java.awt.Color;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Jogo {

    private final Mapa mapa = new Mapa();
    private final List<Inimigo> inimigos = new ArrayList<>();
    private final List<Ouro> tesouros = new ArrayList<>();
    private final List<Entidade> entidades = new ArrayList<>();

    private Heroi heroi;
    private GameKeyHandler controles;

    private int pontuacao;
    private int tesourosColetados;

    private boolean vitoria;
    private boolean derrota;
    private boolean ataquePressionadoAnterior;
    private boolean reiniciarPressionadoAnterior;

    private long ultimoDanoHeroiMs;

    private static final long INVULNERABILIDADE_MS = 1350;
    private static final int TOTAL_TESOUROS = 5;

    public Jogo() {
        reiniciar();
    }

    public void reiniciar() {
        inimigos.clear();
        tesouros.clear();
        entidades.clear();

        pontuacao = 0;
        tesourosColetados = 0;
        vitoria = false;
        derrota = false;
        ataquePressionadoAnterior = false;
        reiniciarPressionadoAnterior = false;
        ultimoDanoHeroiMs = System.nanoTime() / 1_000_000 - INVULNERABILIDADE_MS;

        heroi = new Heroi(
                44, 290, 48, 48, 3,
                new Color(35, 96, 211), 3
        );

        heroi.setSprite(Sprites.BARCO);
        heroi.setLimites(Mapa.LARGURA, Mapa.ALTURA);

        criarInimigos();
        criarTesouros();
        organizarEntidades();
        verificarPosicoesIniciais();

        if (controles != null) {
            controles.limparTeclas();
        }
    }

    private void criarInimigos() {
        adicionarInimigo(120, 190, 16, 172, 224, 243);
        adicionarInimigo(290, 95, 220, 16, 185, 159);
        adicionarInimigo(620, 95, 535, 16, 220, 159);
        adicionarInimigo(850, 245, 740, 175, 204, 252);
        adicionarInimigo(300, 460, 225, 415, 255, 129);
        adicionarInimigo(680, 460, 480, 415, 325, 129);
    }

    private void adicionarInimigo(
            int x, int y,
            int patrulhaX, int patrulhaY,
            int patrulhaLargura, int patrulhaAltura) {

        Color cor = inimigos.size() % 2 == 0
                ? new Color(212, 61, 101)
                : new Color(237, 104, 151);

        Inimigo inimigo = new Inimigo(
                x, y, 24, 2, cor,
                new Rectangle(
                        patrulhaX, patrulhaY,
                        patrulhaLargura, patrulhaAltura
                )
        );
        inimigo.setSprite(Sprites.SEREIA);
        inimigos.add(inimigo);
    }

    private void criarTesouros() {
        tesouros.add(new Ouro(143, 109, 28, 28, 10));
        tesouros.add(new Ouro(456, 105, 28, 28, 10));
        tesouros.add(new Ouro(800, 105, 28, 28, 10));
        tesouros.add(new Ouro(147, 454, 28, 28, 10));
        tesouros.add(new Ouro(824, 444, 72, 56, 50, true));
        for (Ouro ouro : tesouros)
            ouro.setSprite(ouro.isTesouroFinal() ? Sprites.BAU_FINAL : Sprites.BAU);
    }

    private void organizarEntidades() {
        entidades.clear();
        entidades.addAll(tesouros);
        entidades.addAll(inimigos);
        entidades.add(heroi);
    }

    private void verificarPosicoesIniciais() {
        if (mapa.colidiuComObstaculo(heroi))
            throw new IllegalStateException("Barco dentro de obstáculo");
        for (Inimigo inimigo : inimigos) {
            if (mapa.colidiuComObstaculo(inimigo) || heroi.intersectaEntidade(inimigo))
                throw new IllegalStateException("Sereia em posição inválida");
        }
        for (Ouro ouro : tesouros) {
            if (mapa.indiceIlha(ouro.getBounds()) < 0)
                throw new IllegalStateException("Baú fora da ilha");
        }
    }

    public void atualizar() {
        boolean reiniciarPressionado =
                controles != null && controles.isReiniciar();

        if ((vitoria || derrota)
                && reiniciarPressionado
                && !reiniciarPressionadoAnterior) {

            reiniciar();
            reiniciarPressionadoAnterior = true;
            return;
        }

        reiniciarPressionadoAnterior = reiniciarPressionado;

        if (vitoria || derrota) {
            return;
        }

        long agoraMs = System.nanoTime() / 1_000_000;

        if (controles != null) {
            heroi.setDirecoes(
                    controles.isCima(),
                    controles.isBaixo(),
                    controles.isEsquerda(),
                    controles.isDireita()
            );
        }

        boolean ataquePressionado =
                controles != null && controles.isAtacar();

        if (ataquePressionado && !ataquePressionadoAnterior) {
            heroi.tentarAtacar(agoraMs);
        }

        ataquePressionadoAnterior = ataquePressionado;
        heroi.atualizarAtaque(agoraMs);

        atualizarHeroi(agoraMs);

        if (derrota) {
            return;
        }

        atualizarInimigos(agoraMs);
        verificarCombate(agoraMs);
        removerInimigosMortos();
        verificarContatoInimigos(agoraMs);

        if (!derrota) {
            verificarColeta();
        }
    }

    private void atualizarHeroi(long agoraMs) {
        int ax = heroi.getX(), ay = heroi.getY();
        heroi.atualizar();
        int dx = heroi.getX() - ax, dy = heroi.getY() - ay;
        heroi.setX(ax);
        heroi.setY(ay);
        moverHeroi(dx, true, agoraMs);
        if (!derrota) moverHeroi(dy, false, agoraMs);
    }

    private void moverHeroi(int deslocamento, boolean horizontal, long agoraMs) {
        int direcao = Integer.signum(deslocamento);
        for (int i = 0; i < Math.abs(deslocamento); i++) {
            int ax = heroi.getX(), ay = heroi.getY();
            if (horizontal) heroi.setX(ax + direcao);
            else heroi.setY(ay + direcao);
            boolean coral = mapa.colidiuComRecife(heroi);
            if (coral || mapa.colidiuComIlha(heroi)
                    || mapa.colidiuComBarreira(heroi) || colidiuComInimigo()) {
                heroi.setX(ax);
                heroi.setY(ay);
                if (coral) danificarHeroi(agoraMs);
                break;
            }
        }
    }

    private boolean colidiuComInimigo() {
        for (Inimigo inimigo : inimigos)
            if (inimigo.estaVivo() && heroi.intersectaEntidade(inimigo)) return true;
        return false;
    }

    private void atualizarInimigos(long agoraMs) {
        for (Inimigo inimigo : inimigos) inimigo.atualizar(heroi, mapa, agoraMs);
    }

    private void verificarCombate(long agoraMs) {
        if (!heroi.isAtacando()) {
            return;
        }

        double raioHeroi = heroi.getRaioAtaque(agoraMs);

        for (Inimigo inimigo : inimigos) {
            if (!inimigo.estaVivo()) {
                continue;
            }

            boolean acertou = inimigo.intersectaForma(new Ellipse2D.Double(
                    heroi.getCentroX() - raioHeroi, heroi.getCentroY() - raioHeroi,
                    raioHeroi * 2, raioHeroi * 2));

            if (acertou &&
                    inimigo.getUltimoAtaqueHeroiRecebido()
                            != heroi.getIdAtaque()) {

                inimigo.setUltimoAtaqueHeroiRecebido(
                        heroi.getIdAtaque()
                );

                inimigo.perderVida();
                if (inimigo.estaVivo()) inimigo.repelir(heroi, mapa, agoraMs);
            }
        }
    }

    private void verificarContatoInimigos(long agoraMs) {
        for (Inimigo inimigo : inimigos) {
            if (inimigo.estaVivo() && !inimigo.isAtordoado(agoraMs)
                    && heroi.tocaEntidade(inimigo)) {
                danificarHeroi(agoraMs);
                return;
            }
        }
    }

    private void removerInimigosMortos() {
        Iterator<Inimigo> iterator = inimigos.iterator();

        while (iterator.hasNext()) {
            Inimigo inimigo = iterator.next();

            if (!inimigo.estaVivo()) {
                pontuacao += 5;
                iterator.remove();
                entidades.remove(inimigo);
            }
        }
    }

    private void danificarHeroi(long agoraMs) {
        if (agoraMs - ultimoDanoHeroiMs
                < INVULNERABILIDADE_MS) {
            return;
        }

        heroi.perderVida();
        ultimoDanoHeroiMs = agoraMs;

        if (heroi.getVidas() <= 0) {
            derrota = true;
        }
    }

    private void verificarColeta() {
        Iterator<Ouro> iterator = tesouros.iterator();

        while (iterator.hasNext()) {
            Ouro ouro = iterator.next();
            int indice = mapa.indiceIlha(ouro.getBounds());
            if (!mapa.alcancouIlha(heroi, indice)) continue;

            if (ouro.isTesouroFinal()
                    && tesourosColetados < 4) {
                continue;
            }

            pontuacao += ouro.getValor();
            tesourosColetados++;

            iterator.remove();
            entidades.remove(ouro);

            if (ouro.isTesouroFinal()) {
                vitoria = true;
                return;
            }
        }
    }

    public void setControles(GameKeyHandler controles) {
        this.controles = controles;
    }

    public Mapa getMapa() {
        return mapa;
    }

    public Heroi getHeroi() {
        return heroi;
    }

    public List<Inimigo> getInimigos() {
        return inimigos;
    }

    public List<Ouro> getTesouros() {
        return tesouros;
    }

    public List<Entidade> getEntidades() {
        return entidades;
    }

    public int getPontuacao() {
        return pontuacao;
    }

    public int getTesourosColetados() {
        return tesourosColetados;
    }

    public int getTotalTesouros() {
        return TOTAL_TESOUROS;
    }

    public boolean isVitoria() {
        return vitoria;
    }

    public boolean isDerrota() {
        return derrota;
    }

    public String getObjetivo() {
        if (vitoria) {
            return "Vitória! Pressione R para jogar novamente";
        }

        if (derrota) {
            return "Derrota! Pressione R para tentar novamente";
        }

        if (tesourosColetados < 4) {
            return "Colete os 4 baús comuns";
        }

        return "Encontre o tesouro especial";
    }
}










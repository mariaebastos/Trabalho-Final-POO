package jogo.interfaceusuario;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class GameKeyHandler extends KeyAdapter {
    private boolean w, a, s, d;
    private boolean cima, baixo, esquerda, direita;
    private boolean espaco, reiniciar;

    @Override
    public void keyPressed(KeyEvent e) {
        alterar(e.getKeyCode(), true);
    }

    @Override
    public void keyReleased(KeyEvent e) {
        alterar(e.getKeyCode(), false);
    }

    private void alterar(int tecla, boolean pressionada) {
        switch (tecla) {
            case KeyEvent.VK_W -> w = pressionada;
            case KeyEvent.VK_A -> a = pressionada;
            case KeyEvent.VK_S -> s = pressionada;
            case KeyEvent.VK_D -> d = pressionada;
            case KeyEvent.VK_UP -> cima = pressionada;
            case KeyEvent.VK_DOWN -> baixo = pressionada;
            case KeyEvent.VK_LEFT -> esquerda = pressionada;
            case KeyEvent.VK_RIGHT -> direita = pressionada;
            case KeyEvent.VK_SPACE -> espaco = pressionada;
            case KeyEvent.VK_R -> reiniciar = pressionada;
            default -> { }
        }
    }

    public boolean isCima() {
        return w || cima;
    }
    public boolean isBaixo() {
        return s || baixo;
    }
    public boolean isEsquerda() {
        return a || esquerda; }
    public boolean isDireita() { return d || direita;
    }
    public boolean isAtacar() {
        return espaco;
    }
    public boolean isReiniciar() {
        return reiniciar;
    }

    public void limparTeclas() {
        w = a = s = d = false;
        cima = baixo = esquerda = direita = false;
        espaco = reiniciar = false;
    }
}


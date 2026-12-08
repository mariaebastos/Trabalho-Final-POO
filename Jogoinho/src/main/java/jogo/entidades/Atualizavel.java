package jogo.entidades;

import java.awt.Graphics;
import java.awt.Rectangle;

public interface Atualizavel {
    void atualizar();
    void desenhar(Graphics g);
    Rectangle getBounds();
}


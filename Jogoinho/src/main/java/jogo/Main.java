package jogo;

import jogo.nucleo.MainFramePanel;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFramePanel janela = new MainFramePanel();
            janela.setVisible(true);
        });
    }
}

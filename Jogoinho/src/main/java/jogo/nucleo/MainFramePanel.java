
package jogo.nucleo;

import jogo.cenario.DrawPanel;
import jogo.interfaceusuario.GameKeyHandler;
import jogo.interfaceusuario.HUDPanel;
import jogo.interfaceusuario.MenuPanel;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainFramePanel extends JFrame {
    private static final int LARGURA_BASE = 960;
    private static final int ALTURA_BASE = 640;
    private static final int ALTURA_HUD = 80;

    private final HUDPanel hudPanel;
    private final DrawPanel drawPanel;
    private final MenuPanel menuPanel;
    private final Jogo jogo;
    private final GameKeyHandler controles;
    private final GameLoop gameLoop;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel telas = new JPanel(cardLayout);

    public MainFramePanel() {
        setTitle("Arquipélago do Tesouro");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);

        jogo = new Jogo();
        hudPanel = new HUDPanel();
        drawPanel = new DrawPanel(jogo);
        menuPanel = new MenuPanel(this::iniciarJogo);
        controles = new GameKeyHandler();
        jogo.setControles(controles);
        drawPanel.addKeyListener(controles);
        gameLoop = new GameLoop(jogo, this::atualizarInterface);

        JPanel telaJogo = new JPanel(new BorderLayout());
        telaJogo.add(hudPanel, BorderLayout.NORTH);
        telaJogo.add(drawPanel, BorderLayout.CENTER);
        telas.add(menuPanel, "MENU");
        telas.add(telaJogo, "JOGO");

        // Centraliza a resolução lógica 960x640 em qualquer monitor.
        // A escala é a mesma nos dois eixos: sem deformar sprites ou mapa.
        JPanel superficie = new JPanel(new GridBagLayout());
        superficie.setBackground(new Color(22, 23, 35));
        superficie.add(telas);
        superficie.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                double escala = Math.min(
                        superficie.getWidth() / (double) LARGURA_BASE,
                        superficie.getHeight() / (double) ALTURA_BASE);
                if (escala <= 0) return;

                int largura = Math.max(1, (int) Math.round(LARGURA_BASE * escala));
                int altura = Math.max(1, (int) Math.round(ALTURA_BASE * escala));
                int alturaHud = Math.max(1, (int) Math.round(ALTURA_HUD * escala));

                telas.setPreferredSize(new Dimension(largura, altura));
                hudPanel.setPreferredSize(new Dimension(largura, alturaHud));
                menuPanel.ajustarEscala(escala);
                superficie.revalidate();
            }
        });
        setContentPane(superficie);
        cardLayout.show(telas, "MENU");

        addWindowFocusListener(new WindowAdapter() {
            @Override public void windowLostFocus(WindowEvent e) {
                controles.limparTeclas();
            }
        });
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                gameLoop.parar();
            }
        });

        pack();
        // Usa o modo de tela cheia real, independente do gerenciador de janelas.
        GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getDefaultScreenDevice().setFullScreenWindow(this);
        atualizarInterface();
    }

    private void atualizarInterface() {
        hudPanel.atualizarHUD(jogo.getPontuacao(), jogo.getHeroi().getVidas(),
                jogo.getTesourosColetados(), jogo.getTotalTesouros(), jogo.getObjetivo());
        drawPanel.repaint();
    }

    public void iniciarJogo() {
        jogo.reiniciar();
        cardLayout.show(telas, "JOGO");
        atualizarInterface();
        SwingUtilities.invokeLater(() -> drawPanel.requestFocusInWindow());
        gameLoop.iniciar();
    }
}

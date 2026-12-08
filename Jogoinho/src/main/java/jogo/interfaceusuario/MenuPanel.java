
package jogo.interfaceusuario;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

public class MenuPanel extends JPanel {

    private static final Color FUNDO =
            new Color(48, 27, 48);

    private static final Color ROSA_ESCURO =
            new Color(113, 51, 78);

    private static final Color ROSA_CLARO =
            new Color(234, 181, 204);

    private static final Color DOURADO =
            new Color(245, 202, 128);

    private static final Color BRANCO =
            new Color(255, 243, 235);

    private static final Color BORDA =
            new Color(200, 137, 166);

    private final BufferedImage fundo;
    private double fatorEscala = 1.0;

    // Atualiza fontes, botões, espaçamentos e bordas usando medidas originais.
    public void ajustarEscala(double escala) {
        fatorEscala = escala;
        setBorder(new EmptyBorder(px(35, escala), px(70, escala),
                px(25, escala), px(70, escala)));
        for (Component componente : getComponents()) escalarComponente(componente, escala);
        revalidate();
        repaint();
    }

    private static int px(int tamanho, double escala) {
        return (int) Math.round(tamanho * escala);
    }

    private static Dimension escalar(Dimension original, double escala) {
        return new Dimension(px(original.width, escala), px(original.height, escala));
    }

    private static Border escalarBorda(Border original, double escala) {
        if (original instanceof EmptyBorder) {
            Insets in = original.getBorderInsets(null);
            return new EmptyBorder(px(in.top, escala), px(in.left, escala),
                    px(in.bottom, escala), px(in.right, escala));
        }
        if (original instanceof CompoundBorder composta) {
            return new CompoundBorder(escalarBorda(composta.getOutsideBorder(), escala),
                    escalarBorda(composta.getInsideBorder(), escala));
        }
        if (original instanceof LineBorder linha) {
            return BorderFactory.createLineBorder(linha.getLineColor(),
                    Math.max(1, px(linha.getThickness(), escala)), linha.getRoundedCorners());
        }
        return original;
    }

    private void escalarComponente(Component componente, double escala) {
        if (componente instanceof JComponent jc) {
            if (jc.getClientProperty("fonteBase") == null && jc.getFont() != null)
                jc.putClientProperty("fonteBase", jc.getFont());
            Font base = (Font) jc.getClientProperty("fonteBase");
            if (base != null) jc.setFont(base.deriveFont((float) (base.getSize2D() * escala)));

            // Dimensionamento explícito é necessário para BoxLayout e botões.
            if (componente instanceof JButton || componente instanceof Box.Filler
                    || Boolean.TRUE.equals(jc.getClientProperty("redimensionar"))
                    || jc.getClientProperty("tamanhoBase") != null) {
                if (jc.getClientProperty("tamanhoBase") == null) {
                    jc.putClientProperty("tamanhoBase", jc.getPreferredSize());
                    jc.putClientProperty("minimoBase", jc.getMinimumSize());
                    jc.putClientProperty("maximoBase", jc.getMaximumSize());
                }
                jc.setPreferredSize(escalar((Dimension) jc.getClientProperty("tamanhoBase"), escala));
                jc.setMinimumSize(escalar((Dimension) jc.getClientProperty("minimoBase"), escala));
                jc.setMaximumSize(escalar((Dimension) jc.getClientProperty("maximoBase"), escala));
            }
            if (jc.getClientProperty("bordaBase") == null && jc.getBorder() != null)
                jc.putClientProperty("bordaBase", jc.getBorder());
            Border borda = (Border) jc.getClientProperty("bordaBase");
            if (borda != null) jc.setBorder(escalarBorda(borda, escala));
        }
        if (componente instanceof Container filhos) {
            for (Component filho : filhos.getComponents()) escalarComponente(filho, escala);
        }
    }

    public MenuPanel(Runnable iniciarJogo) {

        fundo = carregarFundo();

        setPreferredSize(new Dimension(960, 640));

        setLayout(new BorderLayout());

        setBorder(new EmptyBorder(35, 70, 25, 70));

        criarConteudoCentral(iniciarJogo);
        criarRodape();
    }

    private void criarConteudoCentral(Runnable iniciarJogo) {

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);

        JPanel conteudo = new JPanel();

        conteudo.setOpaque(false);

        conteudo.setLayout(
                new BoxLayout(conteudo, BoxLayout.Y_AXIS)
        );

        JLabel titulo = criarRotulo(
                "ARQUIPÉLAGO",
                new Font("Serif", Font.BOLD, 59),
                BRANCO
        );

        JLabel titulo2 = criarRotulo(
                "DO TESOURO",
                new Font("Serif", Font.BOLD, 48),
                DOURADO
        );

        conteudo.add(titulo);
        conteudo.add(titulo2);

        conteudo.add(Box.createVerticalStrut(15));

        conteudo.add(criarSeparador());

        conteudo.add(Box.createVerticalStrut(40));

        JButton novoJogo = criarBotao("Novo jogo", true);

        JButton sair = criarBotao("Sair", false);

        novoJogo.addActionListener(e -> iniciarJogo.run());

        sair.addActionListener(e -> {

            Window janela =
                    SwingUtilities.getWindowAncestor(this);

            if (janela != null) {

                janela.dispatchEvent(
                        new java.awt.event.WindowEvent(
                                janela,
                                java.awt.event.WindowEvent.WINDOW_CLOSING
                        )
                );
            }
        });

        conteudo.add(novoJogo);

        conteudo.add(Box.createVerticalStrut(15));

        conteudo.add(sair);

        centro.add(conteudo);

        add(centro, BorderLayout.CENTER);
    }

    private JLabel criarRotulo(
            String texto, Font fonte, Color cor) {

        JLabel label = new JLabel(texto);

        label.setFont(fonte);
        label.setForeground(cor);

        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        return label;
    }

    private JPanel criarSeparador() {

        JPanel separador = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();
                g2.scale(fatorEscala, fatorEscala);
                int largura = (int) Math.round(getWidth() / fatorEscala);
                int altura = (int) Math.round(getHeight() / fatorEscala);

                g2.setColor(DOURADO);

                int cx = largura / 2;
                int cy = altura / 2;

                g2.drawLine(0, cy, cx - 20, cy);

                g2.drawLine(
                        cx + 20, cy,
                        largura, cy
                );

                Polygon losango = new Polygon(
                        new int[]{cx, cx + 6, cx, cx - 6},
                        new int[]{cy - 6, cy, cy + 6, cy},
                        4
                );

                g2.fillPolygon(losango);

                g2.dispose();
            }
        };

        separador.setOpaque(false);

        Dimension tamanho = new Dimension(230, 14);

        separador.setPreferredSize(tamanho);
        separador.setMaximumSize(tamanho);
        separador.putClientProperty("redimensionar", Boolean.TRUE);

        separador.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        return separador;
    }

    private JButton criarBotao(
            String texto, boolean principal) {

        JButton botao = new JButton(texto) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();
                g2.scale(fatorEscala, fatorEscala);
                int largura = (int) Math.round(getWidth() / fatorEscala);
                int altura = (int) Math.round(getHeight() / fatorEscala);

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                Color cor = principal
                        ? DOURADO
                        : new Color(73, 33, 57);

                if (getModel().isRollover()) {

                    cor = principal
                            ? new Color(255, 222, 164)
                            : new Color(124, 62, 92);
                }

                if (getModel().isPressed()) {

                    cor = cor.darker();
                }

                g2.setColor(cor);

                g2.fillRoundRect(
                        1, 1,
                        largura - 2,
                        altura - 2,
                        12, 12
                );

                if (!principal) {

                    g2.setColor(BORDA);

                    g2.drawRoundRect(
                            1, 1,
                            largura - 3,
                            altura - 3,
                            12, 12
                    );
                }

                if (principal) {

                    g2.setColor(FUNDO);

                    int cy = altura / 2;

                    Polygon play = new Polygon(
                            new int[]{34, 34, 48},
                            new int[]{cy - 9, cy + 9, cy},
                            3
                    );

                    g2.fillPolygon(play);
                }

                if (isFocusOwner()) {

                    g2.setColor(
                            principal ? FUNDO : BRANCO
                    );

                    g2.setStroke(new BasicStroke(2));

                    g2.drawRoundRect(
                            5, 5,
                            largura - 11,
                            altura - 11,
                            9, 9
                    );
                }

                g2.dispose();

                super.paintComponent(g);
            }
        };

        botao.setFont(
                new Font("SansSerif", Font.BOLD, 21)
        );

        botao.setForeground(
                principal ? FUNDO : BRANCO
        );

        Dimension tamanho = new Dimension(
                320, principal ? 62 : 58
        );

        botao.setPreferredSize(tamanho);
        botao.setMinimumSize(tamanho);
        botao.setMaximumSize(tamanho);

        botao.setAlignmentX(Component.CENTER_ALIGNMENT);

        botao.setContentAreaFilled(false);
        botao.setOpaque(false);
        botao.setBorderPainted(false);
        botao.setFocusPainted(false);
        botao.setRolloverEnabled(true);

        botao.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        return botao;
    }

    private void criarRodape() {

        JPanel rodape = new JPanel(new BorderLayout());

        rodape.setOpaque(false);

        JSeparator linha = new JSeparator();

        linha.setForeground(
                new Color(150, 94, 124)
        );

        rodape.add(linha, BorderLayout.NORTH);

        JPanel controles = new JPanel(
                new GridLayout(1, 3, 20, 0)
        );

        controles.setOpaque(false);

        controles.setBorder(
                new EmptyBorder(17, 0, 0, 0)
        );

        controles.add(
                criarControle("WASD / SETAS", "Navegar")
        );

        controles.add(
                criarControle("ESPAÇO", "Atacar")
        );

        controles.add(
                criarControle("R", "Reiniciar após a partida")
        );

        rodape.add(controles, BorderLayout.CENTER);

        add(rodape, BorderLayout.SOUTH);
    }

    private JPanel criarControle(
            String tecla, String descricao) {

        JPanel painel = new JPanel();

        painel.setOpaque(false);

        painel.setLayout(
                new BoxLayout(painel, BoxLayout.Y_AXIS)
        );

        JLabel nomeTecla = criarRotulo(
                tecla,
                new Font("SansSerif", Font.BOLD, 12),
                BRANCO
        );

        nomeTecla.setOpaque(true);
        nomeTecla.setBackground(FUNDO);

        nomeTecla.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDA),
                        new EmptyBorder(6, 12, 6, 12)
                )
        );

        JLabel texto = criarRotulo(
                descricao,
                new Font("SansSerif", Font.PLAIN, 13),
                ROSA_CLARO
        );

        painel.add(nomeTecla);
        painel.add(Box.createVerticalStrut(8));
        painel.add(texto);

        return painel;
    }

    private BufferedImage carregarFundo() {

        try (InputStream arquivo =
                     getClass().getResourceAsStream(
                             "/menu/fundo.png"
                     )) {

            return arquivo == null
                    ? null
                    : ImageIO.read(arquivo);

        } catch (IOException e) {

            return null;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        int w = getWidth();
        int h = getHeight();

        g2.setPaint(new GradientPaint(
                0, 0, FUNDO,
                w, h, ROSA_ESCURO
        ));

        g2.fillRect(0, 0, w, h);

        if (fundo != null) {

            double escala = Math.max(
                    w / (double) fundo.getWidth(),
                    h / (double) fundo.getHeight()
            );

            int largura = (int) Math.ceil(
                    fundo.getWidth() * escala
            );

            int altura = (int) Math.ceil(
                    fundo.getHeight() * escala
            );

            g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR
            );

            g2.drawImage(
                    fundo,
                    (w - largura) / 2,
                    (h - altura) / 2,
                    largura,
                    altura,
                    null
            );

            g2.setColor(new Color(30, 15, 32, 135));

            g2.fillRect(0, 0, w, h);
        }

        g2.setColor(new Color(234, 181, 204, 65));

        g2.drawRoundRect(
                20, 20,
                w - 41,
                h - 41,
                16, 16
        );

        g2.dispose();
    }
}



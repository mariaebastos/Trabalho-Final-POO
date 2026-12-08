package jogo.cenario;

import jogo.entidades.Entidade;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Area;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Mapa {
    public static final int LARGURA = 960;
    public static final int ALTURA = 560;

    private final List<Shape> ilhas = new ArrayList<>();
    private final List<Shape> recifes = new ArrayList<>();
    private final List<Rectangle> barreiras = new ArrayList<>();
    private final List<BufferedImage> areasColeta = new ArrayList<>();
    private final BufferedImage mascaraIlhas;
    private final BufferedImage mascaraRecifes;
    private final BufferedImage mascaraBarreiras;

    public Mapa() {
        adicionarIlha(95, 82, 125, 90);
        adicionarIlha(405, 78, 130, 88);
        adicionarIlha(755, 75, 125, 95);
        adicionarIlha(100, 422, 125, 93);
        adicionarIlha(805, 427, 110, 90);

        // Seis ramificações curvas, alternando entradas pelo norte e sul.
        adicionarRecife(28, 254, 190, 281, 190, 292, 210, 280, 246, 285, 286);
        adicionarRecife(30, 350, 400, 379, 398, 385, 366, 375, 332);
        adicionarRecife(30, 432, 190, 461, 190, 470, 219, 455, 252, 465, 286);
        adicionarRecife(30, 530, 400, 558, 397, 565, 366, 555, 333);
        adicionarRecife(30, 612, 190, 640, 190, 650, 220, 635, 253, 645, 286);
        adicionarRecife(28, 690, 400, 718, 398, 725, 365, 725, 332);

        // Pequenas ramificações irregulares, integradas ao mesmo obstáculo.
        adicionarRamo(0, 14, 284, 211, 270, 222, 266, 236);
        adicionarRamo(1, 13, 380, 383, 398, 392, 406, 388);
        adicionarRamo(2, 16, 468, 219, 485, 223, 493, 235);
        adicionarRamo(3, 12, 560, 387, 541, 378, 536, 366);
        adicionarRamo(4, 15, 644, 195, 665, 200, 674, 215);
        adicionarRamo(5, 12, 723, 389, 706, 382, 700, 375);

        barreiras.add(new Rectangle(0, 0, LARGURA, 16));
        barreiras.add(new Rectangle(0, ALTURA - 16, LARGURA, 16));
        barreiras.add(new Rectangle(0, 0, 16, ALTURA));
        barreiras.add(new Rectangle(LARGURA - 16, 0, 16, ALTURA));
        mascaraIlhas = criarMascara(ilhas);
        mascaraRecifes = criarMascara(recifes);
        mascaraBarreiras = criarMascara(barreiras);
    }

    private void adicionarIlha(int x, int y, int w, int h) {
        Shape ilha = new RoundRectangle2D.Double(x, y, w, h, 48, 48);
        ilhas.add(ilha);
        Area coleta = new Area(ilha);
        coleta.add(new Area(new BasicStroke(12).createStrokedShape(ilha)));
        areasColeta.add(criarMascara(List.of(coleta)));
    }

    private void adicionarRecife(float espessura, int... pontos) {
        recifes.add(criarRamo(espessura, pontos));
    }

    private void adicionarRamo(int indice, float espessura, int... pontos) {
        Area forma = new Area(recifes.get(indice));
        forma.add(new Area(criarRamo(espessura, pontos)));
        recifes.set(indice, forma);
    }

    private Shape criarRamo(float espessura, int... pontos) {
        Path2D.Double caminho = new Path2D.Double();
        caminho.moveTo(pontos[0], pontos[1]);
        for (int i = 2; i < pontos.length - 2; i += 2) {
            double mx = (pontos[i] + pontos[i + 2]) / 2.0;
            double my = (pontos[i + 1] + pontos[i + 3]) / 2.0;
            caminho.quadTo(pontos[i], pontos[i + 1], mx, my);
        }
        caminho.lineTo(pontos[pontos.length - 2], pontos[pontos.length - 1]);
        return new BasicStroke(espessura, BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND).createStrokedShape(caminho);
    }

    private BufferedImage criarMascara(List<? extends Shape> formas) {
        BufferedImage imagem = new BufferedImage(LARGURA, ALTURA,
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = imagem.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setColor(Color.WHITE);
        for (Shape forma : formas) g.fill(forma);
        g.dispose();
        return imagem;
    }

    public List<Shape> getIlhas() {
        return Collections.unmodifiableList(ilhas);
    }
    public List<Shape> getRecifes() {
        return Collections.unmodifiableList(recifes);
    }
    public List<Rectangle> getBarreiras() {
        return Collections.unmodifiableList(barreiras);
    }
    public boolean colidiuComIlha(Entidade e) {
        return e.intersectaMascara(mascaraIlhas);
    }
    public boolean colidiuComRecife(Entidade e) {
        return e.intersectaMascara(mascaraRecifes);
    }
    public boolean colidiuComBarreira(Entidade e) {
        return e.intersectaMascara(mascaraBarreiras);
    }
    public boolean colidiuComObstaculo(Entidade e) {
        return colidiuComIlha(e) || colidiuComRecife(e) || colidiuComBarreira(e);
    }
    public int indiceIlha(Rectangle area) {
        for (int i = 0; i < ilhas.size(); i++) {
            if (ilhas.get(i).contains(area)) return i;
        }
        return -1;
    }
    public boolean alcancouIlha(Entidade e, int indice) {
        return indice >= 0 && indice < areasColeta.size()
                && e.intersectaMascara(areasColeta.get(indice));
    }
}



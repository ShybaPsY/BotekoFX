package botekofx;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

/** Faixa de azulejo de boteco, desenhada peca por peca para caber em qualquer largura. */
public class Azulejo extends Region {
    private static final double LADO = 28;
    private static final Color FUNDO = Color.web("#f4f8fb"), AZUL = Color.web("#1f6fb5"), ESCURO = Color.web("#0b3f70"), REJUNTE = Color.web("#c5d5e2");

    private final Canvas canvas = new Canvas();

    public Azulejo() {
        getChildren().add(canvas);
        setMinHeight(LADO);
        setPrefHeight(LADO);
        setMaxHeight(LADO);
        setMinWidth(0);
        setMouseTransparent(true);
    }

    @Override
    protected void layoutChildren() {
        canvas.setWidth(getWidth());
        canvas.setHeight(LADO);
        GraphicsContext g = canvas.getGraphicsContext2D();
        for (double x = 0; x < getWidth(); x += LADO)
            peca(g, x);
    }

    private void peca(GraphicsContext g, double x) {
        g.setFill(FUNDO);
        g.fillRect(x, 0, LADO, LADO);
        double meio = LADO / 2;
        // um quarto de circulo em cada canto: junto com as pecas vizinhas vira uma flor
        g.setFill(AZUL);
        g.save();
        g.beginPath();
        g.rect(x, 0, LADO, LADO);
        g.clip();
        for (double cx : new double[]{x, x + LADO})
            for (double cy : new double[]{0, LADO})
                g.fillOval(cx - 9, cy - 9, 18, 18);
        g.setFill(FUNDO);
        for (double cx : new double[]{x, x + LADO})
            for (double cy : new double[]{0, LADO})
                g.fillOval(cx - 4.5, cy - 4.5, 9, 9);
        g.restore();
        g.setFill(ESCURO);
        g.fillPolygon(new double[]{x + meio, x + meio + 7, x + meio, x + meio - 7}, new double[]{meio - 7, meio, meio + 7, meio}, 4);
        g.setFill(FUNDO);
        g.fillOval(x + meio - 2, meio - 2, 4, 4);
        g.setStroke(REJUNTE);
        g.setLineWidth(1);
        g.strokeRect(x + .5, .5, LADO, LADO - 1);
    }
}

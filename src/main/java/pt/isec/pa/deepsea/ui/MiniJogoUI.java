package pt.isec.pa.deepsea.ui;

import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import pt.isec.pa.deepsea.model.DeepSeaManager;
import pt.isec.pa.deepsea.model.state.DeepSeaState;

import java.util.Objects;

public class MiniJogoUI extends BorderPane {
    private DeepSeaManager manager;
    private MiniJogoCanvas canvas;
    private Pane areaPane;
    private ImageView imagemFundo;

    public MiniJogoUI(DeepSeaManager manager) {
        this.manager = manager;
        createViews();
        registerHandlers();
        update();
    }

    private void createViews() {
        canvas = new MiniJogoCanvas(manager);

        areaPane = new Pane(canvas);
        areaPane.setStyle("-fx-background-color: transparent;");
        areaPane.setMinSize(0, 0);

        Image img = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/ImageUIMenuInicial.png")));
        imagemFundo = new ImageView(img);
        imagemFundo.setOpacity(0.3);
        imagemFundo.setPreserveRatio(false);

        StackPane stackCentro = new StackPane();
        stackCentro.getChildren().addAll(imagemFundo, areaPane);

        stackCentro.setStyle("-fx-background-color: #051930;");
        stackCentro.setMinSize(0, 0);

        this.setMinSize(0, 0);
        this.setCenter(stackCentro);
    }

    private void registerHandlers() {
        areaPane.widthProperty().addListener((obs, oldVal, newVal) -> {
            canvas.setWidth(newVal.doubleValue());
            canvas.desenhaPuzzle();
        });
        areaPane.heightProperty().addListener((obs, oldVal, newVal) -> {
            canvas.setHeight(newVal.doubleValue());
            canvas.desenhaPuzzle();
        });

        if (imagemFundo != null) {
            imagemFundo.fitWidthProperty().bind(this.widthProperty());
            imagemFundo.fitHeightProperty().bind(this.heightProperty());
        }

        manager.addPropertyChangeListener(DeepSeaManager.PROP, evt -> update());
    }

    public void update() {
        this.setVisible(manager.getState() == DeepSeaState.MINI_JOGO);

        if (this.isVisible()) {
            javafx.application.Platform.runLater(this::requestFocus);
            canvas.desenhaPuzzle();
        }
    }
}

class MiniJogoCanvas extends Canvas {
    private DeepSeaManager manager;

    public MiniJogoCanvas(DeepSeaManager manager) {
        super(500, 500);
        this.manager = manager;

        this.setOnMouseClicked(event -> processarClique(event.getX(), event.getY()));
    }

    public void desenhaPuzzle() {
        GraphicsContext gc = this.getGraphicsContext2D();
        gc.clearRect(0, 0, getWidth(), getHeight());
        int[][] tabuleiro = manager.getPuzzle();
        if (tabuleiro == null) return;



        double tamanhoCaixa = Math.min(Math.min(getWidth(), getHeight()) - 40, 500);
        double startX = (getWidth() - tamanhoCaixa) / 2;
        double startY = (getHeight() - tamanhoCaixa) / 2;


        gc.setFill(Color.web("#051930"));
        gc.fillRoundRect(startX, startY, tamanhoCaixa, tamanhoCaixa, 15, 15);


        gc.setFill(Color.LIGHTBLUE);
        gc.setTextAlign(TextAlignment.CENTER);


        double tituloFontSize = Math.min(tamanhoCaixa * 0.08, 40);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, tituloFontSize));
        gc.setTextBaseline(VPos.TOP);
        gc.fillText("Mini Jogo", getWidth() / 2, startY + 20);

        double movesFontSize = Math.min(tamanhoCaixa * 0.045, 24);
        gc.setFont(Font.font("Arial", movesFontSize));
        gc.fillText("Movimentos Restantes: " + manager.getMovesLeft(), getWidth() / 2, startY + 25 + tituloFontSize);

        double padding = 8.0;
        double cabecalhoAltura = 80.0 + tituloFontSize;

        double margemGrelha = 30.0;
        double areaGrelha = tamanhoCaixa - cabecalhoAltura - margemGrelha;

        int rows = 4;
        int cols = 4;
        double cellW = (areaGrelha - ((cols - 1))) / cols;
        double cellH = (areaGrelha - ((rows - 1))) / rows;

        double gridLarguraTotal = (cellW * cols) + ((cols - 1));
        double gridStartX = startX + (tamanhoCaixa - gridLarguraTotal) / 2;
        double gridStartY = startY + cabecalhoAltura;

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                int valor = tabuleiro[i][j];

                if (valor != 0) {
                    double px = gridStartX + (j * (cellW + padding));
                    double py = gridStartY + (i * (cellH + padding));

                    gc.setFill(Color.web("#0a2f5c"));
                    gc.fillRoundRect(px, py, cellW, cellH, 10, 10);

                    gc.setFill(Color.WHITE);
                    gc.setFont(Font.font("System", FontWeight.BOLD, cellH * 0.45));
                    gc.setTextAlign(TextAlignment.CENTER);
                    gc.setTextBaseline(VPos.CENTER);
                    gc.fillText(String.valueOf(valor), px + (cellW / 2), py + (cellH / 2));
                }
            }
        }
    }

    private void processarClique(double mouseX, double mouseY) {
        int[][] tabuleiro = manager.getPuzzle();
        if (tabuleiro == null) return;

        double maxTamanho = 500;
        double tamanhoCaixa = Math.min(Math.min(getWidth(), getHeight()) - 40, maxTamanho);
        double startX = (getWidth() - tamanhoCaixa) / 2;
        double startY = (getHeight() - tamanhoCaixa) / 2;

        double tituloFontSize = Math.min(tamanhoCaixa * 0.08, 40);

        double padding = 12.0;
        double cabecalhoAltura = 80.0 + tituloFontSize;
        double margemGrelha = 30.0;
        double areaGrelha = tamanhoCaixa - cabecalhoAltura - margemGrelha - (padding * 2);

        double cellW = (areaGrelha - (padding * 3)) / 4;
        double cellH = (areaGrelha - (padding * 3)) / 4;

        double gridLarguraTotal = (cellW * 4) + (padding * 3);
        double gridStartX = startX + (tamanhoCaixa - gridLarguraTotal) / 2;
        double gridStartY = startY + cabecalhoAltura;

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                int valor = tabuleiro[i][j];

                if (valor != 0) {
                    double px = gridStartX + (j * (cellW + padding));
                    double py = gridStartY + (i * (cellH + padding));

                    if (mouseX >= px && mouseX <= px + cellW && mouseY >= py && mouseY <= py + cellH) {
                        manager.jogarPuzzle(valor);
                        return;
                    }
                }
            }
        }
    }
}
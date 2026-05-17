package pt.isec.pa.deepsea.ui;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import pt.isec.pa.deepsea.model.DeepSeaManager;
import pt.isec.pa.deepsea.model.state.DeepSeaState;

import java.util.Objects;

public class FundoUI extends BorderPane {
    private DeepSeaManager manager;
    private FundoCanvas canvas;
    private Pane areaPane;
    private ImageView imagemFundo;

    public FundoUI(DeepSeaManager manager) {
        this.manager = manager;
        createViews();
        registerHandlers();
        update();
    }

    private void createViews() {
        canvas = new FundoCanvas(manager);
        areaPane = new Pane(canvas);
        areaPane.setStyle("-fx-background-color: transparent;");

        areaPane.setMinSize(0, 0);

        Image img = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/ImageUIMenuInicial.png")));
        imagemFundo = new ImageView(img);
        imagemFundo.setOpacity(0.3);
        imagemFundo.setPreserveRatio(false);

        StackPane stackCentro = new StackPane();
        stackCentro.getChildren().addAll(imagemFundo, areaPane);

        stackCentro.setMinSize(0, 0);
        stackCentro.setStyle("-fx-background-color: #051930;");

        this.setMinSize(0, 0);
        this.setCenter(stackCentro);
    }

    private void registerHandlers() {
        areaPane.widthProperty().addListener((obs, oldVal, newVal) -> {
            canvas.setWidth(newVal.doubleValue());
            canvas.desenhaFundo();
        });
        areaPane.heightProperty().addListener((obs, oldVal, newVal) -> {
            canvas.setHeight(newVal.doubleValue());
            canvas.desenhaFundo();
        });

        if (imagemFundo != null) {
            imagemFundo.fitWidthProperty().bind(this.widthProperty());
            imagemFundo.fitHeightProperty().bind(this.heightProperty());
        }

        manager.addPropertyChangeListener(DeepSeaManager.PROP, evt -> update());
        this.setOnKeyPressed(event -> {
            int dx = 0, dy = 0;
            if (event.getCode() == KeyCode.UP)    dx = -1;
            if (event.getCode() == KeyCode.DOWN)  dx = 1;
            if (event.getCode() == KeyCode.LEFT)  dy = -1;
            if (event.getCode() == KeyCode.RIGHT) dy = 1;
            if (event.getCode() == KeyCode.SPACE) {
                manager.sobeFosso();
            }

            if (dx != 0 || dy != 0) {

                if (manager.moverDrone(dx, dy)) {
                    update();
                }
            }
        });

}
    private void update(){
        this.setVisible(manager.getState() == DeepSeaState.FUNDO_MAR);
        if (this.isVisible()) {
            javafx.application.Platform.runLater(this::requestFocus);
            canvas.desenhaFundo();
        }
    }
}

class FundoCanvas extends Canvas {
    private DeepSeaManager manager;
    private Image imgDrone,monstroMarinho,artefacto,minerio;

    public FundoCanvas(DeepSeaManager manager) {
       super(500,500);
       this.manager=manager;
       carregarImagens();
    }

    public void desenhaFundo() {
        GraphicsContext gc=this.getGraphicsContext2D();
        gc.clearRect(0, 0, getWidth(), getHeight());
        String[][] grelha = manager.getGrelhaFundo();
        int linhaDrone = -1, colunaDrone = -1;


        int rows = grelha.length;
        int cols = grelha[0].length;

        double tamanhoGrelhaVisual = Math.min(getWidth(), getHeight()) - 40;
        double cellW = tamanhoGrelhaVisual / cols;
        double cellH = tamanhoGrelhaVisual / rows;

        double offsetX = (getWidth() - tamanhoGrelhaVisual) / 2;
        double offsetY = (getHeight() - tamanhoGrelhaVisual) / 2;

        gc.setFill(Color.web("#0a2f5c"));
        gc.fillRect(offsetX, offsetY, tamanhoGrelhaVisual, tamanhoGrelhaVisual);

        for (int i = 0; i < grelha.length; i++) {
            for (int j = 0; j < grelha[i].length; j++) {

                double PosX = offsetX + (j * cellW);
                double PosY = offsetY + (i * cellH);

                gc.setStroke(Color.web("#1d538f"));
                gc.setLineWidth(1);
                gc.strokeRect(PosX, PosY, cellW, cellH);
                desenhaObstaculo(gc, grelha[i][j], PosX, PosY, cellW, cellH);

                String type = grelha[i][j];

            }
        }
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(3);
        gc.strokeRect(offsetX, offsetY, tamanhoGrelhaVisual, tamanhoGrelhaVisual);

        if(manager.getDroneAtivo()!=-1) {
            linhaDrone = manager.getDroneAtivoPosX();
            colunaDrone = manager.getDroneAtivoPosY();
        }

        double droneX =offsetX + (colunaDrone * cellW);
        double droneY = offsetY + (linhaDrone * cellH);
        if (imgDrone != null) {
            gc.drawImage(imgDrone, droneX, droneY, cellW, cellH);
        } else {
            gc.setFill(Color.RED);
            gc.fillRect(droneX, droneY, cellW, cellH);
        }

    }

    private void desenhaObstaculo(GraphicsContext gc,String type,double x,double y, double w, double h){
        double padding=3;
        if(imgDrone==null||monstroMarinho==null||artefacto==null||minerio==null) {
            switch (type) {
                case "A" -> {
                    gc.setFill(Color.GOLD);
                    gc.fillOval(x+padding,y + padding, w - 2 * padding, h - 2 * padding);
                }
                case "M" -> {
                    gc.setFill(Color.RED);
                    gc.fillRect(x+padding,y + padding, w - 2 * padding, h - 2 * padding);
                }
                case "m" -> {
                    gc.setFill(Color.SILVER);
                    gc.fillOval(x+padding,y + padding, w - 2 * padding, h - 2 * padding);
                }
                case "~" -> {
                }
            }
        }else{
            switch (type) {
                case "A" -> {gc.drawImage(artefacto,x, y, w, h);}
                case "M" -> {gc.drawImage(monstroMarinho,x, y, w, h);}
                case "m" -> {gc.drawImage(minerio, x, y, w, h);}
                case "~" -> {}
            }

        }
    }

    private void carregarImagens(){
        try{
            imgDrone = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/FotoDrone.png")));
            monstroMarinho=new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/monstroMarinho.png")));
            artefacto=new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/artefacto.png")));
            minerio=new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/minerio.png")));
        }catch(Exception e){
            System.out.println("Erro: Não foi possível carregar a imagem '/images/FotoDrone.png'.");
            imgDrone=null;
            monstroMarinho=null;
            artefacto=null;
            minerio=null;
        }
    }

}
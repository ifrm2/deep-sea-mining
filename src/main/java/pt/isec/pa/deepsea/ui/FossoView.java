package pt.isec.pa.deepsea.ui;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import pt.isec.pa.deepsea.model.DeepSeaManager;
import pt.isec.pa.deepsea.model.state.DeepSeaState;
import java.util.Objects;

public class FossoView extends BorderPane {
    private DeepSeaManager manager;
    private FossoCanvas canvas;
    private Pane areaPane;
    private ImageView imagemFundo;

    public FossoView(DeepSeaManager manager){
        this.manager=manager;
        createViews();
        registerHandlers();
        update();
    }

    private void createViews() {
        canvas = new FossoCanvas(manager);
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

    private void registerHandlers(){
        areaPane.widthProperty().addListener((obs, oldVal, newVal) -> {
            canvas.setWidth(newVal.doubleValue());
            canvas.desenhaFosso();
        });
        areaPane.heightProperty().addListener((obs, oldVal, newVal) -> {
            canvas.setHeight(newVal.doubleValue());
            canvas.desenhaFosso();
        });

        if (imagemFundo != null) {
            imagemFundo.fitWidthProperty().bind(this.widthProperty());
            imagemFundo.fitHeightProperty().bind(this.heightProperty());
        }

        manager.addPropertyChangeListener(DeepSeaManager.PROP, event -> {
            update();
        });

        this.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case UP -> {
                    manager.moverDrone(-1,0);
                }
                case DOWN -> {
                    manager.moverDrone(1,0);
                }
                case LEFT ->{
                    manager.moverDrone(0,-1);
                }
                case RIGHT -> {
                    manager.moverDrone(0,1);
                }
                default -> {return;}
            }
            event.consume();
        });
    }
    private void update(){
        this.setVisible(manager.getState() == DeepSeaState.DESCE_FOSSO||manager.getState() == DeepSeaState.SOBE_FOSSO);
        if (this.isVisible()) {
            javafx.application.Platform.runLater(this::requestFocus);
            canvas.desenhaFosso();
        }
    }
}


class FossoCanvas extends Canvas{
    private DeepSeaManager manager;
    private Image drone,rocha,animalMarinho,correnteMaritima;

    public FossoCanvas(DeepSeaManager manager) {
        super(500,500);
        carregarImagens();
        this.manager = manager;
    }

    public void desenhaFosso(){
        GraphicsContext gc = this.getGraphicsContext2D();
        gc.clearRect(0, 0, getWidth(), getHeight());
        String[][] grelha = manager.getGrelhaFundo();
        int linhaDrone = -1, colunaDrone = -1;

        gc.clearRect(0, 0, getWidth(), getHeight());
        String[][] grid = manager.getGrelhaFosso();
        if(grid == null) {
            return;
        }
        int rows = grid.length;
        int cols = grid[0].length;

        double tamGrid = Math.min(getWidth(), getHeight()) - 40;

        double cellW = tamGrid/cols;
        double cellH = tamGrid/rows;

        double offsetX = (getWidth() - tamGrid) / 2;
        double offsetY = (getHeight() - tamGrid) / 2;

        gc.setFill(Color.web("#0a2f5c"));
        gc.fillRect(offsetX, offsetY, tamGrid, tamGrid);


        for(int i = 0; i < grid.length; i++) {
            for(int j = 0; j < grid[i].length; j++) {
                double posX = offsetX + (j * cellW);
                double posY =offsetY +( i * cellH);
                gc.setStroke(Color.web("#1d538f"));
                gc.setLineWidth(1);
                gc.strokeRect(posX, posY, cellW, cellH);
                desenhaObjeto(gc, grid[i][j],  posX, posY, cellW, cellH);
            }
        }
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(3);
        gc.strokeRect(offsetX, offsetY, tamGrid, tamGrid);
    }



    private void desenhaObjeto(GraphicsContext gc, String type, double x, double y, double w, double h) {
        double padding = 3;
        if(rocha==null||animalMarinho==null||correnteMaritima==null) {
            switch (type) {
                case "R" -> {
                    gc.setFill(Color.GRAY);
                    gc.fillRect(x + padding, y + padding, w - 2 * padding, h - 2 * padding);
                }
                case "A" -> {
                    gc.setFill(Color.MAGENTA);
                    gc.fillOval(x + padding, y + padding, w - 2 * padding, h - 2 * padding);
                }
                case "C" -> {
                    gc.setFill(Color.CYAN);
                    gc.fillOval(x + padding, y + padding, w - 2 * padding, h - 2 * padding);
                }
                case "D" -> {
                    gc.setFill(Color.RED);
                    gc.fillRect(x + padding, y + padding, w - 2 * padding, h - 2 * padding);
                    gc.setStroke(Color.WHITE);
                    gc.strokeRect(x + padding, y + padding, w - 2 * padding, h - 2 * padding);
                }
            }
        }else{
            switch (type) {
                case "R" -> {
                    gc.drawImage(rocha, x, y, w, h);
                }
                case "A" -> {
                    gc.drawImage(animalMarinho, x, y, w, h);
                }
                case "C" -> {
                    gc.drawImage(correnteMaritima, x, y, w, h);
                }
                case "D" -> {
                    gc.drawImage(drone, x, y, w, h);
                }
            }
        }
    }

    private void carregarImagens(){
        try{
            drone=new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/FotoDrone.png")));
            rocha=new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/rocha.png")));
            animalMarinho=new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/animalMarinho.png")));
            correnteMaritima=new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/CorrenteMaritima.png")));
        }catch(Exception e){
            System.out.println("Erro: Não foi possível carregar a imagem '/images/FotoDrone.png'.");
            rocha=null;
            animalMarinho=null;
            correnteMaritima=null;

        }
    }

}

package pt.isec.pa.deepsea.ui;

import javafx.application.Platform;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import pt.isec.pa.deepsea.model.DeepSeaManager;
import pt.isec.pa.deepsea.model.state.DeepSeaState;

import java.util.Objects;
import java.util.Optional;

public class SuperficieUI extends BorderPane {

    private DeepSeaManager model;
    private SuperficieCanvas canvas;//grelha azul superficie
    private Pane areaPane;//Moldura para o Canvas - De modo a melhorar o controlo do tamanho do canvas
    private ImageView imagemFundo;

    private double anguloNavio = 0;//Rotacao do Navio

    public SuperficieUI(DeepSeaManager model) {
        this.model = model;
        createViews();
        registerHandlers();
        update();
    }

    private void createViews() {
        canvas = new SuperficieCanvas();
        areaPane = new Pane(canvas);
        Image img = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/ImageUIMenuInicial.png")));
        imagemFundo = new ImageView(img);
        StackPane stackCentro = new StackPane();//usamos isto para meter o fundo atras do areaPane

        areaPane.setStyle("-fx-background-color: transparent;");// faz com que o fundo fosse transparente para nao tapar o fundo
        areaPane.setMinSize(0, 0);//garante que o layout e flexivel e nao quebra se encolhermos a janela do jogo

        imagemFundo.setOpacity(0.3);
        imagemFundo.setPreserveRatio(false);

        stackCentro.getChildren().addAll(imagemFundo, areaPane);
        stackCentro.setMinSize(0, 0);
        stackCentro.setStyle("-fx-background-color: #051930;");

        this.setMinSize(0, 0);//garante que o layout e flexivel e nao quebra se encolhermos a janela do jogo
        this.setCenter(stackCentro);//como o SUperficieUI herda de um BorderPane isto mete o nosso stack Centro(conjunto de imagem como o canvas) mesmo no centro
    }

    private void registerHandlers() {

        //ChangeListeners para o canvas pois este e estatico e nao cresce logo precisamos disto para quando a janela aumentar ou diminuir ele tambem diminuir
        areaPane.widthProperty().addListener((obs, oldVal, newVal) -> {
            canvas.setWidth(newVal.doubleValue());
            canvas.desenhar();
        });
        areaPane.heightProperty().addListener((obs, oldVal, newVal) -> {
            canvas.setHeight(newVal.doubleValue());
            canvas.desenhar();
        });


        if (imagemFundo != null) {
            imagemFundo.fitWidthProperty().bind(this.widthProperty());
            imagemFundo.fitHeightProperty().bind(this.heightProperty());
        }

        //faz com que o jogo "atualize" tendo em conta algo que aconteca no jogo tipo moveNavio
        model.addPropertyChangeListener(DeepSeaManager.PROP, evt -> update());

        //Movimentacao
        this.setOnKeyPressed(event -> {
            if (!this.isVisible()) return;
            int direcaoX = 0;
            int direcaoY = 0;

            switch (event.getCode()) {
                case UP:
                case W:
                    direcaoX = -1;
                    anguloNavio = 0;
                    break;
                case DOWN:
                case S:
                    direcaoX = 1;
                    anguloNavio = 180;
                    break;
                case LEFT:
                case A:
                    direcaoY = -1;
                    anguloNavio = 270;
                    break;
                case RIGHT:
                case D:
                    direcaoY = 1;
                    anguloNavio = 90;
                    break;
                case SPACE:
                    event.consume();
                    abrirJanelaSelecaoDrone();
                    return;
                default:
                    return;
            }

            boolean moveu = model.moveNavio(direcaoX, direcaoY);

            if (moveu) {
                canvas.desenhar();
                event.consume(); // diz que o evento ja foi consumido para nao passar esse evento a mais nada
            }
        });
    }

    private void abrirJanelaSelecaoDrone(){
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Lancamento de Drone");
        alerta.setHeaderText(" Escolha o Drone para Iniciar a descida ao Fosso");
        alerta.setContentText("Selecione um dos 3 drones disponiveis na frota:");

        ButtonType btnDrone1 = new ButtonType("Drone 1");
        ButtonType btnDrone2 = new ButtonType("Drone 2");
        ButtonType btnDrone3 = new ButtonType("Drone 3");
        ButtonType btnCancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);

        alerta.getButtonTypes().setAll(btnDrone1, btnDrone2, btnDrone3, btnCancelar);

        DialogPane dialogPane = alerta.getDialogPane();
        dialogPane.setStyle(
                "-fx-background-color: #17178a; " +
                        "-fx-font-family: 'Segoe UI'; " +
                        "-fx-font-weight: bold;"
        );

        dialogPane.lookup(".header-panel").setStyle("-fx-background-color: #788cf1;");//lookup conseguimos fazer a procura pelas classes do css interna do jfx por isso consigo procurar o header-panel para deixar com cor diferente
        if(dialogPane.lookup(".content") != null) {
            dialogPane.lookup(".content").setStyle("-fx-text-fill: white;");
        }

        Optional<ButtonType> resultado = alerta.showAndWait();//pausa a janela da SuperficieUI

        if (resultado.isPresent()) {//verificamos se obtivemos alguma resposta
            int idDroneEscolhido = -1;

            if (resultado.get() == btnDrone1) {
                idDroneEscolhido = 1;
            } else if (resultado.get() == btnDrone2) {
                idDroneEscolhido = 2;
            } else if (resultado.get() == btnDrone3) {
                idDroneEscolhido = 3;
            }

            if (idDroneEscolhido != -1) {
                boolean sucesso = model.iniciarDescida(idDroneEscolhido);

                if (sucesso) {
                    System.out.println("Drone " + idDroneEscolhido + " enviado para as profundezas!");
                } else {
                    Alert erroAlert = new Alert(Alert.AlertType.WARNING, "Não foi possível lançar o Drone " + idDroneEscolhido + ". Verifica o combustível ou integridade!", ButtonType.OK);
                    erroAlert.showAndWait();
                }
            }
        }
    }

    private void update() {
        this.setVisible(model.getState() == DeepSeaState.SUPERFICIE);

        if(this.isVisible()){
            canvas.desenhar();
            Platform.runLater(this::requestFocus);//serve oara depois do update o controlo do teclado fique focado nesta janela e o run later diz que e executado depois do desenho da interface
        }
    }


    class SuperficieCanvas extends Canvas {

        private Image imgNavio;
        private Image imgArtefacto;

        public SuperficieCanvas() {
            super(500, 500);
            carregarImagens();
        }

        private void carregarImagens() {
            try {
                imgNavio = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/FotoNavio.png")));
                imgArtefacto = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/artefacto.png")));
            } catch (Exception e) {
                System.out.println("Erro: Não foi possível carregar a imagem '/images/FotoNavio.png'.");
                imgNavio = null;
            }
        }

        public void desenhar() {
            GraphicsContext gc = this.getGraphicsContext2D();

            //Apagamos TUDO o que estava desenhado antes no Canvas
            gc.clearRect(0, 0, getWidth(), getHeight());

            String[][] grelhaSimbolos = model.getGrelhaSuperficie();
            if (grelhaSimbolos == null) return;

            int tamanhoMatriz = grelhaSimbolos.length;

            // 4. CÁLCULO DA GRELHA RESPONSIVA
            // Definimos o tamanho máximo que a grelha pode ter, usando o menor valor entre largura e altura
            // (para manter a grelha sempre num quadrado perfeito) e subtraímos 40px para dar uma margem de segurança.
            // Dividimos o tamanho total da grelha pelo número de células (ex: 10) para saber os píxeis exatos de cada quadrado.
            double tamanhoGrelhaVisual = Math.min(getWidth(), getHeight()) - 40;
            double tamanhoCelula = tamanhoGrelhaVisual / tamanhoMatriz;


            // Calculamos o deslocamento (Offset) para garantir que a grelha fica perfeitamente no meio no Canvas.
            double offsetX = (getWidth() - tamanhoGrelhaVisual) / 2;
            double offsetY = (getHeight() - tamanhoGrelhaVisual) / 2;

            // Pintamos um quadrado gigante azul escuro que serve de base para o mar inteiro.
            gc.setFill(Color.web("#0a2f5c"));
            gc.fillRect(offsetX, offsetY, tamanhoGrelhaVisual, tamanhoGrelhaVisual);


            //CICLO PARA DESENHAR AS CÉLULAS INDIVIDUAIS
            for (int i = 0; i < tamanhoMatriz; i++) {
                for (int j = 0; j < tamanhoMatriz; j++) {

                    // Calculamos a coordenada exata de início de cada quadradinho no ecrã.
                    double x = offsetX + (j * tamanhoCelula);
                    double y = offsetY + (i * tamanhoCelula);

                    // Desenhamos a linha (borda) de cada célula com um azul mais claro
                    gc.setStroke(Color.web("#1d538f"));
                    gc.setLineWidth(1);
                    gc.strokeRect(x, y, tamanhoCelula, tamanhoCelula);


                    // Verificamos o que está escondido nesta célula de acordo com o modelo.
                    String simbolo = grelhaSimbolos[i][j];

                    if (simbolo.equals("?") || simbolo.equals("A")){

                        // Encontramos o centro exato da célula atual para a bolinha não ficar encostada ao canto.
                        double centroX = x + (tamanhoCelula / 2);
                        double centroY = y + (tamanhoCelula / 2);

                        // O raio da "bolinha de calor"
                        double raio = tamanhoCelula * 0.6;

                        RadialGradient gradienteRadar = new RadialGradient(
                                0,
                                0,
                                centroX, centroY, raio,
                                false,
                                CycleMethod.NO_CYCLE,
                                new Stop(0.0, javafx.scene.paint.Color.web("#ffff00", 0.8)),
                                new Stop(0.5, javafx.scene.paint.Color.web("#ff3333", 0.5)),
                                new Stop(1.0, javafx.scene.paint.Color.web("#0a2f5c", 0.0))
                        );

                        gc.setFill(gradienteRadar);
                        gc.fillOval(centroX - raio, centroY - raio, raio * 2, raio * 2);


                        gc.setFill(Color.web("#ffffff", 0.7));
                        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, tamanhoCelula * 0.4));
                        gc.fillText("?", x + (tamanhoCelula * 0.38), y + (tamanhoCelula * 0.65));
                    }
                }
            }

            //MolduraExterior
            gc.setStroke(Color.WHITE);
            gc.setLineWidth(3);
            gc.strokeRect(offsetX, offsetY, tamanhoGrelhaVisual, tamanhoGrelhaVisual);

            int linhaNavio = model.getNavioPosX();
            int colunaNavio = model.getNavioPosY();

            //Calculamos a posição do navio no ecrã. Somamos 10% (0.1) para que ele não fique "colado" às bordas da célula.
            double navioX = offsetX + (colunaNavio * tamanhoCelula) + (tamanhoCelula * 0.1);
            double navioY = offsetY + (linhaNavio * tamanhoCelula) + (tamanhoCelula * 0.1);
            double tamanhoNavio = tamanhoCelula * 0.8;

            if (imgNavio != null) {
                gc.save();

                double centroNavioX = navioX + (tamanhoNavio / 2);
                double centroNavioY = navioY + (tamanhoNavio / 2);

                gc.translate(centroNavioX, centroNavioY);
                gc.rotate(anguloNavio);
                gc.drawImage(imgNavio, -tamanhoNavio / 2, -tamanhoNavio / 2, tamanhoNavio, tamanhoNavio);
                gc.restore();
            } else {

                gc.setFill(Color.RED);
                gc.fillRect(navioX, navioY, tamanhoNavio, tamanhoNavio);
            }
        }
    }
}
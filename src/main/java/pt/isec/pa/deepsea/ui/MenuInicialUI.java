package pt.isec.pa.deepsea.ui;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.util.Objects;


public class MenuInicialUI extends StackPane {

    private Button btnNovoJogo;
    private Button btnCarregarJogo;
    private Button btnSair;
    private Label titulo;

    public MenuInicialUI(){
        createViews();
        registerHandlers();
    }

    private void createViews(){
        Image img = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/ImageUIMenuInicial.png")));
        ImageView fundo = new ImageView(img);

        fundo.setOpacity(0.4);
        fundo.fitWidthProperty().bind(this.widthProperty());
        fundo.fitHeightProperty().bind(this.heightProperty());//Isto faz com que a imagem no caso a largura e a altura estejem "presas" a largura e altura da propria janela

        this.setStyle("-fx-background-color: black;");

        titulo = new Label("DEEP SEA MINING");
        titulo.setAlignment(Pos.CENTER);

        VBox caixaBotoes = new VBox(20);//Organizar botoes verticalmente
        caixaBotoes.setAlignment(Pos.CENTER);

        btnNovoJogo = new Button("Novo Jogo");
        btnCarregarJogo = new Button("Carregar Jogo");
        btnSair = new Button("Sair");

        btnNovoJogo.setPrefWidth(150);
        btnCarregarJogo.setPrefWidth(150);
        btnSair.setPrefWidth(150);

        caixaBotoes.getChildren().addAll(titulo,btnNovoJogo,btnCarregarJogo,btnSair);
        this.getChildren().addAll(fundo, caixaBotoes);
    }

    private void registerHandlers() {
        this.widthProperty().addListener((_, _, newVal) -> { //Isto serve para tornar o MenuInicial Responsivo a mudancas de tamanho do ecra

            double larguraEcra = newVal.doubleValue();

            double larguraBotao = larguraEcra * 0.30; // O botão ocupa 30% do ecrã
            double tamanhoFonteBotoes = larguraEcra * 0.025; // A letra do botão é 2.5% do ecrã
            double tamanhoFonteTitulo = larguraEcra * 0.06; // O título é 6% do ecrã

            btnNovoJogo.setPrefWidth(larguraBotao);
            btnCarregarJogo.setPrefWidth(larguraBotao);
            btnSair.setPrefWidth(larguraBotao);

            Font fonteBotoes = new Font("Arial", tamanhoFonteBotoes);
            btnNovoJogo.setFont(fonteBotoes);
            btnCarregarJogo.setFont(fonteBotoes);
            btnSair.setFont(fonteBotoes);
            titulo.setStyle("-fx-font-size: " + tamanhoFonteTitulo + "px; " + "-fx-font-weight: bold; " + "-fx-font-family: 'Arial'; " + "-fx-text-fill: linear-gradient(to bottom, #87CEFA, #00008B);");
        });

        btnSair.setOnAction(e -> System.exit(0));
    }


    //como o menuInicial e totalmente aparte do jogo e nao deve ter qualquer acesso a um manager
    //criei estes metodos como public e meti os fora para que o MainJFX possa eventualmente usa los para assim dar inicio ao jogo
    //O motivo de ter feito assim foi por ter tido problemas no comecar jogo sem ter acesso ao Manager logo optei por esta maneira
    //O set on action diz que o botao foi usado
    public void setAcaoNovoJogo(EventHandler< ActionEvent> acao) {
        btnNovoJogo.setOnAction(acao);
    }

    public void setAcaoCarregarJogo(EventHandler< ActionEvent> acao) {
        btnCarregarJogo.setOnAction(acao);
    }
}

package pt.isec.pa.deepsea.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import pt.isec.pa.deepsea.model.DeepSeaManager;
import pt.isec.pa.deepsea.model.state.DeepSeaState;

import java.io.File;

public class MainJFX extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        DeepSeaManager manager=new DeepSeaManager();
        MenuInicialUI menuInicial = new MenuInicialUI();
        RootPane rootJogo=new RootPane(manager);
        Scene scene = new Scene(menuInicial, 800, 600);

        menuInicial.setAcaoNovoJogo(e -> {
            manager.novoJogo();
            scene.setRoot(rootJogo);
        });

        menuInicial.setAcaoCarregarJogo(e -> {
            FileChooser fileChooser = new javafx.stage.FileChooser();
            fileChooser.setTitle("Escolher o ficheiro de gravação");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Ficheiros de Jogo (*.dat)", "*.dat")
            );

            File ficheiroEscolhido = fileChooser.showOpenDialog(stage);

            if (ficheiroEscolhido != null) {
                String caminho = ficheiroEscolhido.getAbsolutePath();
                boolean carregou = manager.carregarJogo(caminho);
                if (carregou) {
                    scene.setRoot(rootJogo);
                } else {
                    Alert erro = new Alert(Alert.AlertType.ERROR);
                    erro.setTitle("Erro");
                    erro.setHeaderText("Falha ao Carregar");
                    erro.setContentText("O ficheiro escolhido não é válido ou está corrompido.");
                    erro.showAndWait();
                }
            }
        });

        stage.setScene(scene);
        stage.setTitle("Deep Sea Mining - Teste de Progresso");
        stage.setMinWidth(800);
        stage.setMinHeight(600);

        stage.show();
    }
}

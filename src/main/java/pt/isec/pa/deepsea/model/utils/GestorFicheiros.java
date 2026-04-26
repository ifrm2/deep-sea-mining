package pt.isec.pa.deepsea.model.utils;

import pt.isec.pa.deepsea.model.DeepSeaManager;
import java.io.*;


/**
 * Classe utilitária responsável pela gestão de ficheiros e persistência de dados.
 * <p>
 * Implementa os mecanismos de serialização para gravar (guardar) e recuperar (carregar)
 * o estado completo do jogo (através da instância principal do modelo) em ficheiros binários.
 * Isto permite que o progresso do jogador seja guardado em segurança e retomado posteriormente.
 * </p>
 *
 * @author João Barão, Ivo Gomes, Inês Moreira
 * @version 1.0
 */
public class GestorFicheiros {

    public GestorFicheiros(){}

    public static boolean guardar(DeepSeaManager manager, String nomeFicheiro) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(nomeFicheiro))) {
            oos.writeObject(manager);
            DeepSeaLog.getInstance().log("[Sistema] Jogo guardado com sucesso!");
            return true;
        } catch (IOException e) {
            System.err.println("Erro ao guardar o ficheiro: " + e.getMessage());
            return false;
        }
    }

    public static DeepSeaManager carregar(String nomeFicheiro) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(nomeFicheiro))) {
            DeepSeaLog.getInstance().log("[Sistema] Jogo Carregado com sucesso!");
            return (DeepSeaManager) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Erro ao carregar o ficheiro: " + e.getMessage());
            return null;
        }
    }
}
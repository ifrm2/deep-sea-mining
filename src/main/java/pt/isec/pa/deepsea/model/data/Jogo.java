package pt.isec.pa.deepsea.model.data;

import java.io.Serializable;

import static pt.isec.pa.deepsea.model.data.Settings.Settings.*;

/**
 * Classe principal de dados que agrega todos os componentes de uma sessão de jogo.
 * <p>
 * Atua como a raiz dos objetos do modelo, mantendo as instâncias do
 * {@link Navio} e da {@link Superficie}. É responsável por inicializar o mundo
 * e fornecer uma representação visual (em texto) do estado da superfície.
 * </p>
 * * @author João Barão, Ivo Gomes, Inês Moreira
 * @version 1.0
 */
public class Jogo implements Serializable {

    private static final long serialVersionUID = 1L;


    /** Instância do navio que o jogador controla na superfície. */
    private Navio navio;

    /** Instância da superfície que contém a grelha de exploração e os fossos/fundos. */
    private Superficie superficie;


    /**
     * Construtor da classe Jogo.
     * Inicializa uma nova instância do {@link Navio} e gera uma nova {@link Superficie},
     * criando assim um mundo de jogo pronto a ser explorado.
     */
    public Jogo() {
        this.navio = new Navio();
        this.superficie=new Superficie();
    }


    /**
     * Devolve o objeto que gere a camada da superfície.
     * @return A instância de {@link Superficie} atual.
     */
    public Superficie getSuperficie(){
        return superficie;
    }
    /**
     * Devolve o objeto que representa o navio e o seu inventário de drones.
     * @return A instância de {@link Navio} atual.
     */
    public Navio getNavio(){
        return navio;
    }


    /**
     * Gera uma representação visual da grelha de superfície em formato de texto.
     * <p>
     * A representação utiliza os seguintes símbolos:
     * <ul>
     * <li><b>[N]</b> - Posição atual do Navio.</li>
     * <li><b>[A]</b> - Artefacto detetado.</li>
     * <li><b>[?]</b> - Zona de interesse (vizinha de um artefacto).</li>
     * <li><b>[ ]</b> - Mar aberto.</li>
     * </ul>
     * </p>
     * @return String formatada com a visualização do mapa da superfície.
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("--------SUPERFICIE--------\n");
        for(int i = 0; i< SUPERFICIE; i++){
            for(int j = 0; j < SUPERFICIE; j++){
                if(i==navio.getPosX() && j==navio.getPosY()){
                    sb.append("[N] ");
                } else if (superficie.eArtefactoVizinho(i, j) && !superficie.eArtefacto(i, j)) {
                    sb.append("[?] ");
                } else if (superficie.eArtefacto(i, j)) {
                    sb.append("[A] ");
                } else {
                    sb.append("[ ] ");
                }
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}

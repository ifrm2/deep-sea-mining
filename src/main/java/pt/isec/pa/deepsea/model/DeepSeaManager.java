package pt.isec.pa.deepsea.model;

import pt.isec.pa.deepsea.model.data.*;
import pt.isec.pa.deepsea.model.state.DeepSeaContext;
import pt.isec.pa.deepsea.model.utils.GestorFicheiros;
import pt.isec.pa.deepsea.model.state.DeepSeaState;
import pt.isec.pa.deepsea.model.utils.DeepSeaLog;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static pt.isec.pa.deepsea.model.data.Settings.Settings.*;


/**
 * Classe DeepSeaManager(Facade) responsável por simplificar a interação entre a interface de utilizador e a lógica do jogo.
 * <p>
 * O {@code DeepSeaManager} atua como o ponto central de controlo, expondo métodos para consulta de dados
 * (como as grelhas dos mapas, inventários e estados dos drones) e para a execução de ações de jogo,
 * delegando-as para a Máquina de Estados. Gere também a persistência de dados através da integração
 * com o sistema de ficheiros.
 * </p>
 *
 * @author João Barão, Ivo Gomes, Inês Moreira
 * @version 1.0
 */
public class DeepSeaManager implements Serializable {

    private static final long serialVersionUID = 1L;

    private DeepSeaContext context;
    private Jogo jogo;
    transient private GestorFicheiros gestor;

    public DeepSeaManager() {
        this.jogo = new Jogo();
        gestor = new GestorFicheiros();
        this.context = new DeepSeaContext(this.jogo);
    }
    /// grelha Superficie
    public String[][] getGrelhaSuperficie() {
        String[][] matriz = new String[SUPERFICIE][SUPERFICIE];

        for(int i = 0; i < SUPERFICIE; i++){
            for (int j = 0; j < SUPERFICIE; j++){
                if(jogo.getNavio().getPosX() == i && jogo.getNavio().getPosY() == j){
                    matriz[i][j] = "N";
                } else if (jogo.getSuperficie().eArtefactoVizinho(i, j) && !jogo.getSuperficie().eArtefacto(i, j)) {
                    matriz[i][j] = "?";
                } else if (jogo.getSuperficie().eArtefacto(i, j)) {
                    matriz[i][j] = "A";
                } else{
                    matriz[i][j] = "~";
                }
            }
        }
        return matriz;
    }
    ///grelha fosso
    public String[][] getGrelhaFosso() {
       ElementoSuperficie elemento = jogo.getSuperficie().getElementoSuperficie()[jogo.getNavio().getPosX()][jogo.getNavio().getPosY()];
       String[][] matriz = new String[FOSSO][FOSSO];
       for(int i = 0; i < FOSSO; i++){
           for(int j = 0; j < FOSSO; j++){
               if(elemento.getFosso().getElementoFosso(i,j) instanceof Rocha){
                   matriz[i][j] = "R";
               }else if(elemento.getFosso().getElementoFosso(i,j) instanceof AnimalMarinho){
                   matriz[i][j] = "A";
               } else if (elemento.getFosso().getElementoFosso(i, j) instanceof CorrenteMaritima) {
                   matriz[i][j] = "C";
               } else
                   matriz[i][j] = "~";
           }
       }
       return  matriz;
    }

    /// grelha fundo
    public String[][] getGrelhaFundo() {
        ElementoSuperficie elemento = jogo.getSuperficie().getElementoSuperficie()[jogo.getNavio().getPosX()][jogo.getNavio().getPosY()];
        String[][] matriz = new String[FUNDO][FUNDO];
        for (int i = 0; i < FUNDO; i++) {
            for (int j = 0; j < FUNDO; j++) {
                if (elemento.getFundo().getElementoFundo(i, j) instanceof Agua) {
                    matriz[i][j] = "~";
                } else if (elemento.getFundo().getElementoFundo(i, j) instanceof Artefacto) {
                    matriz[i][j] = "A";
                } else if (elemento.getFundo().getElementoFundo(i, j) instanceof Monstro) {
                    matriz[i][j] = "M";
                } else if (elemento.getFundo().getElementoFundo(i, j) instanceof Minerio) {
                    matriz[i][j] = "m";
                } else {
                    matriz[i][j] = " ";
                }
            }
        }
        return matriz;
    }
    public int getQntArtefactos() {
        int navioX = jogo.getNavio().getPosX();
        int navioY = jogo.getNavio().getPosY();
        return jogo.getSuperficie().getElementoSuperficie()[navioX][navioY].getFundo().getQntArtefactos();
    }
    /// puzzle
    public int[][] getPuzzle(){
        Puzzle p = context.getPuzzle();
        if(p != null){
            return p.getTabuleiro();
        }
        return  null;
    }
    public int getMovesLeft(){
        return context.getPuzzle().getMovesLeft();
    }

    public boolean guardarJogo(String nomeFicheiroEscolhidoPeloUser) {
        return GestorFicheiros.guardar(this, nomeFicheiroEscolhidoPeloUser);
    }


    public boolean carregarJogo(String nomeFicheiroEscolhidoPeloUser) {
        DeepSeaManager recuperado = GestorFicheiros.carregar(nomeFicheiroEscolhidoPeloUser);
        if (recuperado != null) {
            this.context = recuperado.context;
            this.jogo = recuperado.jogo;
            return true;
        }
        return false;
    }
    ///getters Navio
    public int getNavioPosX() {
        return this.jogo.getNavio().getPosX();
    }
    public int getNavioPosY() {
        return this.jogo.getNavio().getPosY();
    }
    public double getCombustivelNavio(){
        return jogo.getNavio().getCombustivel();
    }
    public int getArtefacto(){
        return jogo.getNavio().getArtefactos().size();
    }

    public List<Artefacto> getArtefactos(){
        return jogo.getNavio().getCopiaArtefactos();
//        List<String> artefactos = new ArrayList<>();
//        for(Artefacto a : jogo.getNavio().getArtefactos()) {
//            artefactos.add(a.toString());
//        }
//        return  artefactos;
    }
    public int getQtdMinerios(){
        return jogo.getNavio().getQntMinerios();
    }
    public List<String> getDronesPorCombustivel(){
        List<String> drones = new ArrayList<>();
        for (Drone d : jogo.getNavio().getDronesOrdenadosCombustivel()){
            drones.add(d.toString());
        }
        return drones;
    }
    public List<String> getDronesPorCasco(){
        List<String> drones = new ArrayList<>();
        for (Drone d : jogo.getNavio().getDronesOrdenadosCasco()){
            drones.add(d.toString());
        }
        return  drones;
    }
    ///geters Log
    public List<String> getLog() {
        return DeepSeaLog.getInstance().getLog();
    }


    public void resetLog() {
        DeepSeaLog.getInstance().reset();
    }


    public void addLog(String msg) {
        DeepSeaLog.getInstance().log(msg);
    }

    public void guardarLog(String nomeFicheiroEscolhidoPeloUser){
        DeepSeaLog.getInstance().guardarLog(nomeFicheiroEscolhidoPeloUser);
    }
    
    ///getters Superficie
    public boolean isArtefactoNaPosAtual() {
        boolean res = jogo.getSuperficie().eArtefacto(jogo.getNavio().getPosX(), jogo.getNavio().getPosY());
        return res;
    }
    public  boolean isVizinhoArtefactoDaPosAtual() {
        boolean res = jogo.getSuperficie().eArtefactoVizinho(jogo.getNavio().getPosX(), jogo.getNavio().getPosY());
        return res;
    }
    ///drone
    public double getDroneAtivoCombustivel(){
        int id = jogo.getNavio().getDroneAtivo();
        if(id != -1){
            return  jogo.getNavio().getDrone(id).getCombustivel();
        }
        return 0;
    }
    public double getIntegridadeDrone(){
        int id = jogo.getNavio().getDroneAtivo();
        if(id != -1){
            return jogo.getNavio().getDrone(id).getCasco();
        }
        return 0;
    }
    public List<String> getDroneInventario(){
        List<String> res = new ArrayList<>();
        int id = jogo.getNavio().getDroneAtivo();
        if(id != -1){
            Collection<Item> inventario = jogo.getNavio().getDrone(id).getInventario();
            for(Item item : inventario){
                res.add(item.getTipo());
            }
        }
        return res;
    }
    public double getDroneCombustivelMaximo(){return jogo.getNavio().getDrone(jogo.getNavio().getDroneAtivo()).getCapacidadeMax();}
    ///estados
    public DeepSeaState getState() {
        return context.getState();
    }
    /// açoes
    public boolean moveNavio(int direcaoX, int direcaoY){
        return context.moveNavio(direcaoX,direcaoY);
    }
    public boolean abastecerDrone(int idDrone, double qtd){
        return context.abastecerDrone(idDrone, qtd);
    }
    public boolean iniciarDescida(int idDrone){
        return context.iniciarDescida(idDrone);
    }
    public boolean moverDrone(int direcaoX, int direcaoY){
        return context.moverDrone(direcaoX,direcaoY);
    }
    public boolean jogarPuzzle(int valorPecaAMover){
        return  context.jogarPuzzle(valorPecaAMover);
    }
    public boolean reparaDrone(int idDrone, double qtdVidaRecuperar){
        return context.reparaDrone(idDrone,qtdVidaRecuperar);
    }
    public boolean melhoraDrone(int idDrone,int tipoUpgrade){
        return context.melhoraDrone(idDrone,tipoUpgrade);
    }
    public boolean sobeFosso(){return context.sobeFosso();}

    private void readObject(java.io.ObjectInputStream in) throws java.io.IOException, ClassNotFoundException {

        in.defaultReadObject();

        Drone.resetContador();
        for (Drone d : jogo.getNavio().getDronesOrdenadosCasco()) {
            Drone.recalibrarContador(d.getId());
        }

        Obstaculo.resetContador();
        for (Obstaculo o : jogo.getSuperficie().getTodosObstaculos()){
            Obstaculo.recalibrarContador(o.getId());
        }

        this.gestor = new GestorFicheiros();
    }
}

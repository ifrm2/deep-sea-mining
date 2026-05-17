package pt.isec.pa.deepsea.model;

import pt.isec.pa.deepsea.model.data.*;
import pt.isec.pa.deepsea.model.data.Settings.Settings;
import pt.isec.pa.deepsea.model.state.DeepSeaContext;
import pt.isec.pa.deepsea.model.state.DeepSeaState;
import pt.isec.pa.deepsea.model.utils.DeepSeaLog;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.*;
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
public class DeepSeaManager {
    private PropertyChangeSupport pcs;
    private DeepSeaContext context;

    public static final String PROP = "_update_";


    public DeepSeaManager() {
        this.context = new DeepSeaContext();
        this.pcs = new PropertyChangeSupport(this);
    }
    /// grelha Superficie
    public String[][] getGrelhaSuperficie() {
        int tamanho = getTamanhoGrelhaSuperficie();
        String[][] grelhaVisual = new String[tamanho][tamanho];

        for (int i = 0; i < tamanho; i++) {
            for (int j = 0; j < tamanho; j++) {
                if (context.getJogo().getSuperficie().eArtefacto(i, j)) {
                    grelhaVisual[i][j] = "A";
                }
                else if(context.getJogo().getSuperficie().eArtefactoVizinho(i, j)) {
                    grelhaVisual[i][j] = "?";
                }
                else {
                    grelhaVisual[i][j] = " ";
                }
            }
        }
        return grelhaVisual;
    }

    public int getTamanhoGrelhaSuperficie(){
        return SUPERFICIE;
    }



    ///grelha fosso
    public String[][] getGrelhaFosso() {
        ElementoSuperficie elemento = context.getJogo().getSuperficie().getElementoSuperficie()[context.getJogo().getNavio().getPosX()][context.getJogo().getNavio().getPosY()];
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
        int idAtivo = context.getJogo().getNavio().getDroneAtivo();
        if (idAtivo != -1) {
            Drone d = context.getJogo().getNavio().getDrone(idAtivo);
            if (d.getEstado() == EstadoDrone.FOSSO) {
                matriz[d.getPosX()][d.getPosY()] = "D";
            }
        }
        return  matriz;
    }



    /// grelha fundo
    public String[][] getGrelhaFundo() {
        ElementoSuperficie elemento = context.getJogo().getSuperficie().getElementoSuperficie()[context.getJogo().getNavio().getPosX()][context.getJogo().getNavio().getPosY()];
        String[][] matriz = new String[FUNDO][FUNDO];
        for (int i = 0; i < FUNDO; i++) {
            for (int j = 0; j < FUNDO; j++) {
                if (elemento.getFundo().getElementoFundo(i, j) instanceof Agua) {
                    matriz[i][j] = "~";
                } else if (elemento.getFundo().getElementoFundo(i, j) instanceof Artefacto) {
                    if(elemento.getFundo().getElementoFundo(i,j).isVisivel())
                        matriz[i][j] = "A";
                    else
                        matriz[i][j]="";
                } else if (elemento.getFundo().getElementoFundo(i, j) instanceof Monstro) {
                    if(elemento.getFundo().getElementoFundo(i,j).isVisivel())
                        matriz[i][j] = "M";
                    else
                        matriz[i][j]="";
                } else if (elemento.getFundo().getElementoFundo(i, j) instanceof Minerio) {
                    if(elemento.getFundo().getElementoFundo(i,j).isVisivel())
                        matriz[i][j] = "m";
                    else
                        matriz[i][j]="";
                } else {
                    matriz[i][j] = " ";
                }
            }
        }
        return matriz;
    }

    public int getQntArtefactosJogo(){
        return N_ARTEFACTOS;
    }
    public int getQntArtefactos() {
        int navioX = context.getJogo().getNavio().getPosX();
        int navioY = context.getJogo().getNavio().getPosY();
        return context.getJogo().getSuperficie().getElementoSuperficie()[navioX][navioY].getFundo().getQntArtefactos();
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
    ///getters Navio
    public int getNavioPosX() {
        return this.context.getJogo().getNavio().getPosX();
    }
    public int getNavioPosY() {
        return this.context.getJogo().getNavio().getPosY();
    }
    public double getCombustivelNavio(){
        return context.getJogo().getNavio().getCombustivel();
    }
    public int getArtefacto(){
        return context.getJogo().getNavio().getArtefactos().size();
    }

    public List<Artefacto> getArtefactos(){
        return context.getJogo().getNavio().getCopiaArtefactos();
    }
    public int getQtdMinerios(){
        return context.getJogo().getNavio().getQntMinerios();
    }
    public List<String> getDronesPorCombustivel(){
        List<String> drones = new ArrayList<>();
        for (Drone d : context.getJogo().getNavio().getDronesOrdenadosCombustivel()){
            drones.add(d.toString());
        }
        return drones;
    }
    public List<String> getDronesPorCasco(){
        List<String> drones = new ArrayList<>();
        for (Drone d : context.getJogo().getNavio().getDronesOrdenadosCasco()){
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
        pcs.firePropertyChange(PROP, 0, 1);
    }

    public void addLog(String msg) {
        DeepSeaLog.getInstance().log(msg);
    }

    public void guardarLog(String nomeFicheiroEscolhidoPeloUser){
        DeepSeaLog.getInstance().guardarLog(nomeFicheiroEscolhidoPeloUser);
    }
    ///Guardar/CarregarJogo
    public boolean guardarJogo(String nomeFicheiro) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(nomeFicheiro))) {
            oos.writeObject(this.context);
            DeepSeaLog.getInstance().log("[Sistema] Jogo guardado com sucesso!");
            return true;
        } catch (IOException e) {
            System.err.println("Erro ao guardar o ficheiro: " + e.getMessage());
            return false;
        }
    }

    public void novoJogo() {
        Drone.resetContador();

        this.context = new DeepSeaContext();

        pcs.firePropertyChange(PROP, null, null);
    }

    public boolean carregarJogo(String nomeFicheiro) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(nomeFicheiro))) {
            DeepSeaContext recuperado = (DeepSeaContext) ois.readObject();
            if (recuperado != null) {
                this.context = recuperado; // Substituímos o context atual pelo carregado
                pcs.firePropertyChange(PROP,null,null);
                DeepSeaLog.getInstance().log("[Sistema] Jogo Carregado com sucesso!");
                return true;
            }
            return false;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Erro ao carregar o ficheiro: " + e.getMessage());
            return false;
        }
    }
    ///getters Superficie
    public boolean isArtefactoNaPosAtual() {
        return context.getJogo().getSuperficie().eArtefacto(context.getJogo().getNavio().getPosX(), context.getJogo().getNavio().getPosY());
    }
    public  boolean isVizinhoArtefactoDaPosAtual() {
        return context.getJogo().getSuperficie().eArtefactoVizinho(context.getJogo().getNavio().getPosX(), context.getJogo().getNavio().getPosY());
    }
    ///drone
    public int getDroneAtivoPosX(){return context.getJogo().getNavio().getPosDroneAtivoX();}
    public int getDroneAtivoPosY(){return context.getJogo().getNavio().getPosDroneAtivoY();}
    public int getDroneAtivo(){return context.getJogo().getNavio().getDroneAtivo();}
    public double getDroneAtivoCombustivel(){
        int id = context.getJogo().getNavio().getDroneAtivo();
        if(id != -1){
            return  context.getJogo().getNavio().getDrone(id).getCombustivel();
        }
        return 0;
    }
    public double getIntegridadeDrone(){
        int id = context.getJogo().getNavio().getDroneAtivo();
        if(id != -1){
            return context.getJogo().getNavio().getDrone(id).getCasco();
        }
        return 0;
    }
    public List<String> getDroneInventario(){
        List<String> res = new ArrayList<>();
        int id = context.getJogo().getNavio().getDroneAtivo();
        if(id != -1){
            Collection<Item> inventario = context.getJogo().getNavio().getDrone(id).getInventario();
            for(Item item : inventario){
                res.add(item.getTipo());
            }
        }
        return res;
    }
    public double getDroneCombustivelMaximo(){return context.getJogo().getNavio().getDrone(context.getJogo().getNavio().getDroneAtivo()).getCapacidadeMax();}
    ///estados
    public DeepSeaState getState() {
        return context.getState();
    }
    /// açoes
    public boolean moveNavio(int direcaoX, int direcaoY){

        boolean res = context.moveNavio(direcaoX,direcaoY);

        if(res){
            pcs.firePropertyChange(PROP,null,null);
        }

        return res;
    }
    public boolean abastecerDrone(int idDrone, double qtd){
        if(context.abastecerDrone(idDrone,qtd)){
            pcs.firePropertyChange(PROP,null,null);
            return true;
        }
        return false;
    }
    public boolean iniciarDescida(int idDrone){
        boolean res = context.iniciarDescida(idDrone);
        if (res) pcs.firePropertyChange(PROP, null, null);
        return res;
    }
    public boolean moverDrone(int direcaoX, int direcaoY){
        boolean res = context.moverDrone(direcaoX, direcaoY);
        if (res) {
            pcs.firePropertyChange(PROP, null, null);
        }
        return res;
    }
    public boolean jogarPuzzle(int valorPecaAMover){
        boolean res=context.jogarPuzzle(valorPecaAMover);
        pcs.firePropertyChange(PROP, null, null);
        return res;
    }
    public boolean reparaDrone(int idDrone, double qtdVidaRecuperar){
        if(context.reparaDrone(idDrone,qtdVidaRecuperar)){
            pcs.firePropertyChange(PROP,null,null);
            return true;
        }
        return false;
    }
    public boolean melhoraDrone(int idDrone,int tipoUpgrade){
        if(context.melhoraDrone(idDrone,tipoUpgrade)){
            pcs.firePropertyChange(PROP,null,null);
            return true;
        }
        return false;
    }
    public boolean sobeFosso(){
        boolean res=context.sobeFosso();
        if(res){
            pcs.firePropertyChange(PROP,null,null);
        }
        return res;
    }

    private void readObject(java.io.ObjectInputStream in) throws java.io.IOException, ClassNotFoundException {
        in.defaultReadObject();
        Drone.resetContador();
        for (Drone d : context.getJogo().getNavio().getDronesOrdenadosCasco()) {
            Drone.recalibrarContador(d.getId());
        }
        Obstaculo.resetContador();
        for (Obstaculo o : context.getJogo().getSuperficie().getTodosObstaculos()){
            Obstaculo.recalibrarContador(o.getId());
        }
    }
    public void addPropertyChangeListener(String prop, PropertyChangeListener listener) {
        pcs.addPropertyChangeListener(prop,listener);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        pcs.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        pcs.removePropertyChangeListener(listener);
    }

}


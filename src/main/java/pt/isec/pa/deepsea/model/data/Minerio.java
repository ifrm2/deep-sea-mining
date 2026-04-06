package pt.isec.pa.deepsea.model.data;

import static pt.isec.pa.deepsea.model.data.Settings.Settings.*;

public class Minerio extends Item implements ElementoFundo{
    private int id;
    private static int ProxID = 0;
    private int posX;
    private int posY;
    private int qnt;
    private boolean visivel;

    public Minerio(int qnt,int posx,int posy){
        this.posX = posx;
        this.posY = posy;
        this.id = ++ProxID;
        this.qnt = qnt;
    }

    public void setPosX(int posx){
        this.posX = posx;
    }

    public int getPosX(){
        return this.posX;
    }

    public void setPosY(int posy){
        this.posY = posy;
    }

    public int getPosY(){
        return this.posY;
    }

    public int getQnt(){
        return this.qnt;
    }

    @Override
    public String getTipo() {
        return "Minerio";
    }

    @Override
    public double getCustoRecolha() {
        return CUSTO_RECOLHA_MINERIO;
    }

    @Override
    public String toString() {
        StringBuilder sb =new StringBuilder();
        sb.append(String.format("Minerio- %d\n Qnt: %d",id,qnt));
        return sb.toString();
    }

    @Override
    public boolean isVisivel() {
        return this.visivel;
    }

    @Override
    public void setVisivel(boolean visivel) {
        this.visivel = visivel;
    }
}

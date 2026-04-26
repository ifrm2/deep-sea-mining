package pt.isec.pa.deepsea.model.data;

import pt.isec.pa.deepsea.model.utils.DeepSeaLog;

public class Oficina {

    private static final long serialVersionUID = 1L;
    private final Navio navio;
    private Drone droneEmArranjo;

    public Oficina(Navio navio) {
        this.navio = navio;
        this.droneEmArranjo = null;
    }

    public boolean selecionarDrone(int idDrone) {
        Drone d = navio.getDrone(idDrone);
        if (d != null && d.getEstado() == EstadoDrone.REPOUSO) {
            this.droneEmArranjo = d;
            return true;
        }
        return false;
    }

    public boolean reparaCasco(int idDrone, double qntCascoRecuperar) {
        if(!selecionarDrone(idDrone)) return false;

        if(droneEmArranjo.getCasco() >= droneEmArranjo.getCascoMax()){
            DeepSeaLog.getInstance().log("[OFICINA]: Drone " + idDrone + " já tem o casco no máximo.");
            return false;
        }

        double reparacao = Math.min(droneEmArranjo.getCascoMax() - droneEmArranjo.getCasco(), qntCascoRecuperar);
        double custoReparacao = reparacao * 0.2;

        if (navio.getCombustivel() < custoReparacao) {
            DeepSeaLog.getInstance().log("[OFICINA]: Falha na reparação do Drone " + idDrone + " (Combustível insuficiente).");
            return false;
        }

        navio.gastaCombustivel(custoReparacao);
        droneEmArranjo.setCasco(droneEmArranjo.getCasco() + reparacao);
        DeepSeaLog.getInstance().log("[OFICINA]: Sucesso na reparação do Drone " + idDrone + ". Casco: " + (int)droneEmArranjo.getCasco());
        return true;
    }

    public boolean abastecerDrone(int idDrone, double qnt) {
        if(!selecionarDrone(idDrone)){
            return false;
        }
        if(navio.getCombustivel()<qnt){
            DeepSeaLog.getInstance().log("[OFICINA]: Falha no abastecimento do Drone n-" + droneEmArranjo.getId());
            return false;
        }
        navio.gastaCombustivel(qnt);
        droneEmArranjo.setCombustivel(qnt);
        DeepSeaLog.getInstance().log("[OFICINA]: Drone n-" + droneEmArranjo.getId() + "abastecido");
        return true;
    }

    public boolean melhorarCapacidadeCombustivel(int idDrone) {
        if(!selecionarDrone(idDrone)) return false;

        // LOG DE FALHA: Limite de upgrades
        if (droneEmArranjo.getNUpgrades() >= 5) {
            DeepSeaLog.getInstance().log("[OFICINA]: Drone " + idDrone + " atingiu o limite de 5 upgrades.");
            return false;
        }

        int nivel = droneEmArranjo.getNivelUpgradeCombustivel();
        int custoMinerios = (nivel == 0) ? 20 : (nivel == 1) ? 30 : (nivel == 2) ? 40 : -1;

        if (custoMinerios == -1) return false;

        // LOG DE FALHA: Recursos
        if (navio.getQntMinerios() < custoMinerios) {
            DeepSeaLog.getInstance().log("[OFICINA]: Minérios insuficientes para upgrade de Tanque (" + custoMinerios + " necessários).");
            return false;
        }

        navio.setQntMinerios(navio.getQntMinerios() - custoMinerios);

        if (nivel == 0) droneEmArranjo.aumentarCapacidadeCombustivel(20.0);
        else if (nivel == 1) droneEmArranjo.aumentarCapacidadeCombustivel(30.0);
        else if (nivel == 2) droneEmArranjo.aumentarCapacidadeCombustivel(50.0);

        droneEmArranjo.aumentarNUpgrades();

        DeepSeaLog.getInstance().log("[OFICINA]: Upgrade Tanque Nível " + (nivel + 1) + " concluído no Drone " + idDrone);
        return true;
    }

    public boolean melhorarCasco(int idDrone) {
        if(!selecionarDrone(idDrone)) return false;
        if (droneEmArranjo.getNUpgrades() >= 5) {
            DeepSeaLog.getInstance().log("[OFICINA]: Drone " + idDrone + " atingiu o limite de 5 upgrades.");
            return false;
        }

        int nivel = droneEmArranjo.getNivelUpgradeCasco();
        int custoMinerios = (nivel == 0) ? 20 : (nivel == 1) ? 25 : (nivel == 2) ? 60 : -1;

        if (custoMinerios == -1) return false;

        if (navio.getQntMinerios() < custoMinerios) {
            DeepSeaLog.getInstance().log("[OFICINA]: Minérios insuficientes para upgrade de Blindagem (" + custoMinerios + " necessários).");
            return false;
        }

        navio.setQntMinerios(navio.getQntMinerios() - custoMinerios);

        if (nivel == 0) droneEmArranjo.aumentarCascoMaximo(20.0);
        else if (nivel == 1) droneEmArranjo.aumentarCascoMaximo(10.0);
        else if (nivel == 2) droneEmArranjo.aumentarCascoMaximo(50.0);

        droneEmArranjo.aumentarNUpgrades();

        DeepSeaLog.getInstance().log("[OFICINA]: Upgrade Blindagem Nível " + (nivel + 1) + " concluído no Drone " + idDrone);
        return true;
    }
}




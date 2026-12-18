package smartgrid.energia;

/**
 * Batteria: non produce energia da sola.
 * Immagazzina l'energia in eccesso (accumula) e la restituisce
 * quando serve (rilascia). Lo decide ParcoCentrali, su richiesta del Membro A,
 * DOPO aver confrontato la produzione con il fabbisogno delle citta'.
 */
public class CentraleAccumulo extends Centrale {

    private int capacitaMassima;
    private int caricaAttuale;

    public CentraleAccumulo(String id, String nome, int prezzoBase, int costoFisso, int capacitaMassima) {
        // capacitaNominale = 0 perche' la batteria non produce
        super(id, nome, prezzoBase, 0, costoFisso);
        this.capacitaMassima = capacitaMassima;
        this.caricaAttuale = 0;
    }

    @Override
    protected int calcolaProduzioneTeorica(Meteo meteo) {
        return 0;
    }

    /**
     * Prova a immagazzinare 'eccesso' unita' di energia.
     * @return quante unita' ha accettato davvero (puo' essere meno se e' quasi piena)
     */
    public int accumula(int eccesso) {
        if (eccesso <= 0 || !isOperativa()) {
            return 0;
        }
        int spazio = capacitaMassima - caricaAttuale;
        int accettata = Math.min(eccesso, spazio);
        caricaAttuale += accettata;
        return accettata;
    }

    /**
     * Prova a cedere 'richiesta' unita' di energia.
     * @return quante unita' ha ceduto davvero (al massimo la carica attuale)
     */
    public int rilascia(int richiesta) {
        if (richiesta <= 0 || !isOperativa()) {
            return 0;
        }
        int ceduta = Math.min(richiesta, caricaAttuale);
        caricaAttuale -= ceduta;
        return ceduta;
    }

    public int getCaricaAttuale() {
        return caricaAttuale;
    }

    public int getCapacitaMassima() {
        return capacitaMassima;
    }

    @Override
    public String toString() {
        return nome + " [" + id + "] batteria " + caricaAttuale + "/" + capacitaMassima;
    }
}

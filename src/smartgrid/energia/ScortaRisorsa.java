package smartgrid.energia;

/**
 * La scorta di UNA risorsa dentro il mercato, con il suo prezzo dinamico.
 *
 * Legge della domanda e dell'offerta:
 *   prezzo = prezzoMax - (prezzoMax - prezzoMin) * disponibile / capacitaMassima
 * - mercato pieno  (disponibile = capacitaMassima) -> prezzoMin
 * - mercato vuoto  (disponibile = 0)               -> prezzoMax
 */
public class ScortaRisorsa {

    private TipoRisorsa tipo;
    private int disponibile;
    private int capacitaMassima;
    private int prezzoMin;
    private int prezzoMax;
    private int rifornimentoBase;   // unita' aggiunte a ogni round PER GIOCATORE

    public ScortaRisorsa(TipoRisorsa tipo, int disponibile, int capacitaMassima,
                         int prezzoMin, int prezzoMax, int rifornimentoBase) {
        this.tipo = tipo;
        this.capacitaMassima = capacitaMassima;
        this.disponibile = Math.min(disponibile, capacitaMassima);
        this.prezzoMin = prezzoMin;
        this.prezzoMax = prezzoMax;
        this.rifornimentoBase = rifornimentoBase;
    }

    /** Prezzo della PROSSIMA unita' acquistata. */
    public int prezzoUnitario() {
        return prezzoCon(disponibile);
    }

    /**
     * Prezzo di un'unita' se nel mercato ce ne fossero 'quantitaInMercato'.
     * Si moltiplica PRIMA di dividere: con gli int, 3 / 12 farebbe 0!
     */
    private int prezzoCon(int quantitaInMercato) {
        return prezzoMax - (prezzoMax - prezzoMin) * quantitaInMercato / capacitaMassima;
    }

    /**
     * Costo totale per comprare q unita', SENZA comprarle (simulazione).
     * Il prezzo si calcola unita' per unita': ogni unita' tolta fa salire
     * il prezzo della successiva, quindi chi compra tanto paga di piu'.
     */
    public int costoPer(int q) {
        if (q < 0 || q > disponibile) {
            throw new RisorseInsufficientiException("Richieste " + q + " unita' di " + tipo
                    + ", disponibili " + disponibile);
        }
        int totale = 0;
        int rimaste = disponibile;      // copia locale: 'disponibile' non cambia
        for (int i = 0; i < q; i++) {
            totale += prezzoCon(rimaste);
            rimaste--;
        }
        return totale;
    }

    /** Toglie davvero q unita' dalla scorta. */
    public void preleva(int q) {
        if (q < 0 || q > disponibile) {
            throw new RisorseInsufficientiException("Richieste " + q + " unita' di " + tipo
                    + ", disponibili " + disponibile);
        }
        disponibile -= q;
    }

    /** Aggiunge q unita' senza superare la capacita' massima. */
    public void rifornisci(int q) {
        if (q < 0) {
            throw new IllegalArgumentException("Quantita' negativa: " + q);
        }
        disponibile = Math.min(capacitaMassima, disponibile + q);
    }

    // ---- getter ----

    public TipoRisorsa getTipo() { return tipo; }
    public int getDisponibile() { return disponibile; }
    public int getCapacitaMassima() { return capacitaMassima; }
    public int getRifornimentoBase() { return rifornimentoBase; }
}

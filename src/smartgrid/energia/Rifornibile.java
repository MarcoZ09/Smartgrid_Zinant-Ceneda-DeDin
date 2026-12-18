package smartgrid.energia;

/**
 * Interfaccia delle centrali che si riforniscono di materie prime
 * (CentraleFossile e CentraleNucleare).
 *
 * Nella Fase 3 il gioco puo' chiedere a QUALUNQUE centrale Rifornibile
 * che risorsa usa e quanto spazio ha, senza sapere di che classe e'.
 * Rinnovabili e batterie non la implementano: non si puo' caricare
 * carbone in un pannello solare.
 */
public interface Rifornibile {

    /** La risorsa che questa centrale consuma. */
    TipoRisorsa getTipoRisorsa();

    /** Quante unita' ha in magazzino adesso. */
    int getScorte();

    /** Quante unita' si possono ancora caricare. */
    int getSpazioLibero();

    /**
     * Aggiunge risorse al magazzino.
     * @throws IllegalArgumentException se la quantita' e' negativa o non c'e' spazio
     */
    void carica(int quantita);
}

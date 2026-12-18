package smartgrid.energia;

/**
 * Gli stati possibili del Meteo.
 *
 * Ogni condizione sa quanto rendono il solare e l'eolico
 * (1.0 = 100% della capacita', 0.0 = niente).
 *
 * ATTENZIONE: l'ordine dei valori conta! ordinal() di SOLEGGIATO e' 0,
 * di VENTOSO e' 1, ecc. e la classe Meteo usa questi numeri come indici
 * di riga e colonna della matrice delle transizioni.
 */
public enum CondizioneMeteo {
    //          solare  eolico
    SOLEGGIATO(1.0,    0.3),
    VENTOSO   (0.6,    1.0),
    NUVOLOSO  (0.3,    0.5),
    TEMPESTA  (0.1,    0.0);   // pale ferme per sicurezza

    private final double fattoreSolare;
    private final double fattoreEolico;

    CondizioneMeteo(double fattoreSolare, double fattoreEolico) {
        this.fattoreSolare = fattoreSolare;
        this.fattoreEolico = fattoreEolico;
    }

    /** Restituisce il fattore di resa per la fonte richiesta. */
    public double getFattore(FonteRinnovabile fonte) {
        if (fonte == FonteRinnovabile.SOLARE) {
            return fattoreSolare;
        }
        return fattoreEolico;
    }
}

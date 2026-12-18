package smartgrid.energia;

import java.util.Random;

/**
 * Meteo come CATENA DI MARKOV: il tempo del prossimo turno dipende
 * solo da quello attuale.
 *
 * transizioni[i][j] = probabilita' di passare dallo stato i allo stato j.
 * Gli indici sono gli ordinal() di CondizioneMeteo:
 * 0 = SOLEGGIATO, 1 = VENTOSO, 2 = NUVOLOSO, 3 = TEMPESTA.
 * Ogni riga deve sommare a 1.
 */
public class Meteo {

    private static final double[][] TRANSIZIONI_DEFAULT = {
        //  SOLE  VENTO  NUVOLE TEMPESTA      <- verso
        { 0.50, 0.20, 0.20, 0.10 },   // da SOLEGGIATO
        { 0.25, 0.40, 0.25, 0.10 },   // da VENTOSO
        { 0.25, 0.25, 0.35, 0.15 },   // da NUVOLOSO
        { 0.20, 0.30, 0.30, 0.20 }    // da TEMPESTA
    };

    private CondizioneMeteo corrente;
    private double[][] transizioni;
    private Random random;

    /** Meteo "vero": ogni partita e' diversa. */
    public Meteo() {
        this(new Random());
    }

    /**
     * Meteo con un Random scelto da fuori.
     * Con new Random(42) la sequenza di condizioni e' sempre la stessa:
     * comodo per i test e per la presentazione.
     */
    public Meteo(Random random) {
        this.random = random;
        this.transizioni = TRANSIZIONI_DEFAULT;
        this.corrente = CondizioneMeteo.SOLEGGIATO;
    }

    /**
     * Estrae la condizione del nuovo turno (Fase 1).
     *
     * Esempio: corrente = SOLEGGIATO, estratto = 0.65
     *   somma = 0.50        -> 0.65 < 0.50? no
     *   somma = 0.70        -> 0.65 < 0.70? si' -> VENTOSO
     */
    public CondizioneMeteo avanzaTurno() {
        double estratto = random.nextDouble();          // numero in [0, 1)
        double[] riga = transizioni[corrente.ordinal()];
        CondizioneMeteo[] stati = CondizioneMeteo.values();

        double somma = 0;
        for (int j = 0; j < stati.length; j++) {
            somma += riga[j];
            if (estratto < somma) {
                corrente = stati[j];
                return corrente;
            }
        }
        // Ci si arriva solo se la riga somma a poco meno di 1 per arrotondamenti
        corrente = stati[stati.length - 1];
        return corrente;
    }

    public CondizioneMeteo getCondizione() {
        return corrente;
    }

    /** Fattore di resa (0.0 - 1.0) della fonte con il meteo attuale. */
    public double getFattoreResa(FonteRinnovabile fonte) {
        return corrente.getFattore(fonte);
    }

    /** Comando cheat: impone la condizione meteo (usato dal parser del Membro C). */
    public void forzaCondizione(CondizioneMeteo condizione) {
        this.corrente = condizione;
    }
}

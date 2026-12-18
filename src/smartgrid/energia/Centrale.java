package smartgrid.energia;

/**
 * Classe astratta che raccoglie tutto cio' che hanno in comune le centrali:
 * dati di base, usura, manutenzione e blocco.
 *
 * E' astratta perche' una "centrale generica" non esiste:
 * si crea sempre una sottoclasse (Fossile, Rinnovabile, Nucleare, Accumulo).
 *
 * L'efficienza e' salvata come PERCENTUALE INTERA (100 = 100%).
 * Con un double, togliendo 0.05 piu' volte si ottengono valori come
 * 0.8999999 e i conti con floor sbagliano di 1: con gli interi questo non succede.
 */
public abstract class Centrale {

    /** L'efficienza non scende mai sotto questa percentuale. */
    public static final int EFFICIENZA_MINIMA = 30;

    protected String id;
    protected String nome;
    protected int prezzoBase;          // prezzo di partenza all'asta
    protected int capacitaNominale;    // energia prodotta a efficienza 100%
    protected int efficienza;          // percentuale: 100 = nuova
    protected int usuraPerUtilizzo;    // punti percentuali persi a ogni produzione
    protected int costoFisso;          // costo da pagare a ogni turno
    protected int turniBlocco;         // > 0 = la centrale e' ferma
    protected double emissioniUltimoTurno; // CO2 emessa nell'ultima produzione

    public Centrale(String id, String nome, int prezzoBase, int capacitaNominale, int costoFisso) {
        this.id = id;
        this.nome = nome;
        this.prezzoBase = prezzoBase;
        this.capacitaNominale = capacitaNominale;
        this.costoFisso = costoFisso;
        this.efficienza = 100;
        this.usuraPerUtilizzo = 5;
        this.turniBlocco = 0;
        this.emissioniUltimoTurno = 0;
    }

    /**
     * TEMPLATE METHOD: i passi sono uguali per tutte le centrali e non si
     * possono cambiare (final). Le sottoclassi decidono solo il passo 2,
     * implementando calcolaProduzioneTeorica().
     *
     * @return l'energia effettivamente prodotta in questo turno
     */
    public final int produci(Meteo meteo) {
        emissioniUltimoTurno = 0;      // si riparte da zero a ogni turno

        // 1. Se e' bloccata salta questa produzione e consuma un turno di blocco
        if (turniBlocco > 0) {
            turniBlocco--;
            return 0;
        }

        // 2. Parte polimorfica: ogni sottoclasse calcola a modo suo
        int teorica = calcolaProduzioneTeorica(meteo);

        // 3. L'efficienza riduce la produzione (divisione intera = arrotonda per difetto)
        int effettiva = teorica * efficienza / 100;

        // 4. Solo se ha lavorato davvero, la centrale si usura
        if (effettiva > 0) {
            applicaUsura();
        }
        return effettiva;
    }

    /** Il passo che cambia da una sottoclasse all'altra. */
    protected abstract int calcolaProduzioneTeorica(Meteo meteo);

    /** Toglie usuraPerUtilizzo all'efficienza, senza scendere sotto il minimo. */
    protected void applicaUsura() {
        efficienza = Math.max(EFFICIENZA_MINIMA, efficienza - usuraPerUtilizzo);
    }

    /**
     * Costo per riportare l'efficienza al 100%: proporzionale all'usura.
     * Esempio: prezzoBase 40, efficienza 80 -> 40 * 20 / 200 = 4 crediti.
     * Il pagamento lo gestisce il Membro C.
     */
    public int getCostoManutenzione() {
        return prezzoBase * (100 - efficienza) / 200;
    }

    /** Riporta l'efficienza al 100% (dopo che C ha fatto pagare il giocatore). */
    public void effettuaManutenzione() {
        efficienza = 100;
    }

    /**
     * Ferma la centrale: salta le prossime 'turni' produzioni.
     * Esempio: C chiama blocca(1) se il costo fisso nucleare non e' pagato.
     */
    public void blocca(int turni) {
        if (turni < 0) {
            throw new IllegalArgumentException("I turni di blocco non possono essere negativi");
        }
        turniBlocco = turni;
    }

    public boolean isOperativa() {
        return turniBlocco == 0;
    }

    /** CO2 emessa nell'ultima produzione. Diversa da 0 solo per le fossili. */
    public double getEmissioniUltimoTurno() {
        return emissioniUltimoTurno;
    }

    // ---- getter ----

    public String getId() { return id; }
    public String getNome() { return nome; }
    public int getPrezzoBase() { return prezzoBase; }
    public int getCapacitaNominale() { return capacitaNominale; }
    public int getEfficienza() { return efficienza; }
    public int getCostoFisso() { return costoFisso; }
    public int getTurniBlocco() { return turniBlocco; }

    @Override
    public String toString() {
        return nome + " [" + id + "] cap=" + capacitaNominale + " eff=" + efficienza + "%";
    }
}

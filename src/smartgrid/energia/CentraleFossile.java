package smartgrid.energia;

/**
 * Centrale a CARBONE o GAS: produce sempre la sua capacita' se ha abbastanza
 * combustibile, e inquina (CO2 = consumo x emissioni per unita').
 */
public class CentraleFossile extends Centrale implements Rifornibile {

    private TipoRisorsa combustibile;
    private int consumoPerTurno;
    private int scorte;
    private int capacitaStoccaggio;

    public CentraleFossile(String id, String nome, int prezzoBase, int capacitaNominale,
                           int costoFisso, TipoRisorsa combustibile, int consumoPerTurno) {
        super(id, nome, prezzoBase, capacitaNominale, costoFisso);  // chiama il costruttore di Centrale
        if (combustibile == TipoRisorsa.URANIO) {
            throw new IllegalArgumentException("Una centrale fossile non puo' usare uranio");
        }
        this.combustibile = combustibile;
        this.consumoPerTurno = consumoPerTurno;
        this.scorte = 0;
        this.capacitaStoccaggio = consumoPerTurno * 2;   // scorta per 2 turni
    }

    @Override
    protected int calcolaProduzioneTeorica(Meteo meteo) {
        // Il meteo non c'entra: conta solo avere il combustibile
        if (scorte < consumoPerTurno) {
            return 0;
        }
        scorte -= consumoPerTurno;
        emissioniUltimoTurno = consumoPerTurno * combustibile.getEmissioniPerUnita();
        return capacitaNominale;
    }

    // ---- metodi dell'interfaccia Rifornibile ----

    @Override
    public TipoRisorsa getTipoRisorsa() {
        return combustibile;
    }

    @Override
    public int getScorte() {
        return scorte;
    }

    @Override
    public int getSpazioLibero() {
        return capacitaStoccaggio - scorte;
    }

    @Override
    public void carica(int quantita) {
        if (quantita < 0 || quantita > getSpazioLibero()) {
            throw new IllegalArgumentException("Quantita' non valida: " + quantita
                    + " (spazio libero " + getSpazioLibero() + ")");
        }
        scorte += quantita;
    }

    public int getConsumoPerTurno() {
        return consumoPerTurno;
    }
}

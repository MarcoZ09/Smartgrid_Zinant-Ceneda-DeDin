package smartgrid.energia;

/**
 * Centrale nucleare: altissima produzione, consuma URANIO, zero CO2.
 * Ha un costo fisso alto: se il Membro C non riesce a farlo pagare,
 * chiama blocca(1) e la centrale salta la produzione successiva.
 */
public class CentraleNucleare extends Centrale implements Rifornibile {

    private int consumoUranio;
    private int scorte;
    private int capacitaStoccaggio;

    public CentraleNucleare(String id, String nome, int prezzoBase, int capacitaNominale,
                            int costoFisso, int consumoUranio) {
        super(id, nome, prezzoBase, capacitaNominale, costoFisso);
        this.consumoUranio = consumoUranio;
        this.scorte = 0;
        this.capacitaStoccaggio = consumoUranio * 2;
    }

    @Override
    protected int calcolaProduzioneTeorica(Meteo meteo) {
        if (scorte < consumoUranio) {
            return 0;
        }
        scorte -= consumoUranio;
        // emissioniUltimoTurno resta 0: il nucleare non emette CO2
        return capacitaNominale;
    }

    // ---- metodi dell'interfaccia Rifornibile ----

    @Override
    public TipoRisorsa getTipoRisorsa() {
        return TipoRisorsa.URANIO;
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

    public int getConsumoUranio() {
        return consumoUranio;
    }
}

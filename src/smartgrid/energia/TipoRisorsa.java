package smartgrid.energia;

/**
 * Le materie prime vendute nel MercatoRisorse.
 *
 * Ogni valore dell'enum ha un campo: la CO2 emessa bruciando UNA unita'.
 * Cosi' il coefficiente sta in un solo punto del programma.
 * Per aggiungere una risorsa (es. BIOMASSA) basta una riga qui
 * e una ScortaRisorsa in piu' nel costruttore di MercatoRisorse.
 */
public enum TipoRisorsa {
    CARBONE(1.0),
    GAS(0.5),
    URANIO(0.0);

    private final double emissioniPerUnita;

    // Il costruttore di un enum e' sempre privato: lo chiama Java per ogni valore.
    TipoRisorsa(double emissioniPerUnita) {
        this.emissioniPerUnita = emissioniPerUnita;
    }

    public double getEmissioniPerUnita() {
        return emissioniPerUnita;
    }
}

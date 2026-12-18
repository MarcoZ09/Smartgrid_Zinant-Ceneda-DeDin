package smartgrid.energia;

/**
 * Il risultato della produzione di un giocatore in un turno.
 * Oggetto a sola lettura (campi final, niente setter): passa i dati
 * al Membro A (energia da distribuire) e al Membro C (CO2 per la Carbon Tax).
 */
public class RisultatoProduzione {

    private final int energiaProdotta;
    private final double emissioniCO2;

    public RisultatoProduzione(int energiaProdotta, double emissioniCO2) {
        this.energiaProdotta = energiaProdotta;
        this.emissioniCO2 = emissioniCO2;
    }

    public int getEnergiaProdotta() {
        return energiaProdotta;
    }

    public double getEmissioniCO2() {
        return emissioniCO2;
    }

    @Override
    public String toString() {
        return "energia=" + energiaProdotta + ", CO2=" + emissioniCO2;
    }
}

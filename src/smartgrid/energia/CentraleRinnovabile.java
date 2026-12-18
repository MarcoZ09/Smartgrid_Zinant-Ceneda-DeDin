package smartgrid.energia;

/**
 * Centrale SOLARE o EOLICA: non consuma niente e non inquina,
 * ma la produzione dipende dal meteo del turno.
 */
public class CentraleRinnovabile extends Centrale {

    private FonteRinnovabile fonte;

    public CentraleRinnovabile(String id, String nome, int prezzoBase, int capacitaNominale,
                               int costoFisso, FonteRinnovabile fonte) {
        super(id, nome, prezzoBase, capacitaNominale, costoFisso);
        this.fonte = fonte;
    }

    @Override
    protected int calcolaProduzioneTeorica(Meteo meteo) {
        // Esempio: capacita' 10, eolica, TEMPESTA (fattore 0.0) -> 0
        //          capacita' 10, solare, NUVOLOSO (fattore 0.3) -> 3
        // Math.round evita che 10 * 0.6 = 5.9999... diventi 5
        return (int) Math.round(capacitaNominale * meteo.getFattoreResa(fonte));
    }

    public FonteRinnovabile getFonte() {
        return fonte;
    }
}

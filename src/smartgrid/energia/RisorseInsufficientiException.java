package smartgrid.energia;

/**
 * Lanciata quando si prova a comprare dal mercato piu' unita' di quelle disponibili.
 *
 * Estende RuntimeException (eccezione "non controllata"): il chiamante
 * PUO' gestirla con try/catch, ma il compilatore non lo obbliga.
 * Il controller del Membro C dovrebbe comunque controllare prima
 * con MercatoRisorse.getDisponibile(...).
 */
public class RisorseInsufficientiException extends RuntimeException {

    // Le eccezioni sono "serializzabili": Java consiglia un numero di versione.
    private static final long serialVersionUID = 1L;

    public RisorseInsufficientiException(String messaggio) {
        super(messaggio);
    }
}

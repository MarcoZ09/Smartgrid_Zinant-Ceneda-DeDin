package smartgrid.energia;

import java.util.EnumMap;
import java.util.Map;

/**
 * Il mercato di carbone, gas e uranio, condiviso da tutti i giocatori.
 *
 * Contiene una ScortaRisorsa per ogni TipoRisorsa (COMPOSIZIONE: le scorte
 * vengono create qui dentro e non esistono senza il mercato).
 * Il mercato NON tocca i soldi del giocatore: restituisce il costo
 * e sara' il Membro C a scalarlo dal capitale.
 */
public class MercatoRisorse {

    // EnumMap = una Map ottimizzata per chiavi di tipo enum
    private Map<TipoRisorsa, ScortaRisorsa> scorte;

    public MercatoRisorse() {
        scorte = new EnumMap<TipoRisorsa, ScortaRisorsa>(TipoRisorsa.class);
        //                                         disp  max  pMin pMax rifornimento
        scorte.put(TipoRisorsa.CARBONE, new ScortaRisorsa(TipoRisorsa.CARBONE, 18, 24,  1,  8, 2));
        scorte.put(TipoRisorsa.GAS,     new ScortaRisorsa(TipoRisorsa.GAS,     12, 18,  2, 10, 2));
        scorte.put(TipoRisorsa.URANIO,  new ScortaRisorsa(TipoRisorsa.URANIO,   4, 12,  5, 16, 1));
    }

    /** Prezzo della prossima unita' della risorsa. */
    public int getPrezzoUnitario(TipoRisorsa tipo) {
        return scorte.get(tipo).prezzoUnitario();
    }

    /** Quanto costerebbe comprare q unita' (non compra niente). */
    public int getCostoAcquisto(TipoRisorsa tipo, int q) {
        return scorte.get(tipo).costoPer(q);
    }

    /**
     * Compra q unita': calcola il costo e poi toglie le unita' dal mercato.
     * L'ordine conta: il costo va calcolato PRIMA di prelevare,
     * altrimenti si userebbero i prezzi del mercato gia' svuotato.
     *
     * @return il costo totale, che C dovra' far pagare al giocatore
     * @throws RisorseInsufficientiException se il mercato non ha abbastanza unita'
     */
    public int acquista(TipoRisorsa tipo, int q) {
        ScortaRisorsa scorta = scorte.get(tipo);
        int costo = scorta.costoPer(q);
        scorta.preleva(q);
        return costo;
    }

    /** Rifornimento automatico di inizio round (Fase 1). */
    public void rifornisci(int numGiocatori) {
        for (ScortaRisorsa scorta : scorte.values()) {
            scorta.rifornisci(scorta.getRifornimentoBase() * numGiocatori);
        }
    }

    /** Comando cheat: aggiunge scorte a una risorsa. */
    public void aggiungiScorte(TipoRisorsa tipo, int q) {
        scorte.get(tipo).rifornisci(q);
    }

    public int getDisponibile(TipoRisorsa tipo) {
        return scorte.get(tipo).getDisponibile();
    }
}

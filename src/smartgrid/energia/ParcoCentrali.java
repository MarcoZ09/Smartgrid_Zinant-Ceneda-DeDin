package smartgrid.energia;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Le centrali di un giocatore (al massimo MAX_CENTRALI).
 *
 * AGGREGAZIONE verso Centrale: una centrale esiste anche prima di essere
 * comprata (e' all'asta) e dopo essere stata dismessa.
 *
 * Qui si usa il POLIMORFISMO: la lista e' di tipo Centrale e su ogni
 * elemento si chiama produci(), senza sapere di che sottoclasse e'.
 */
public class ParcoCentrali {

    public static final int MAX_CENTRALI = 3;

    private List<Centrale> centrali;

    public ParcoCentrali() {
        centrali = new ArrayList<Centrale>();
    }

    // ===================== Fase 2: asta =====================

    public boolean isPieno() {
        return centrali.size() >= MAX_CENTRALI;
    }

    /**
     * Aggiunge una centrale vinta all'asta.
     * @throws IllegalStateException se il parco e' pieno: prima va chiamato dismetti()
     */
    public void aggiungi(Centrale c) {
        if (isPieno()) {
            throw new IllegalStateException("Parco pieno: dismetti prima una centrale");
        }
        centrali.add(c);
    }

    /** Rimuove una centrale dal parco. */
    public void dismetti(Centrale c) {
        if (!centrali.remove(c)) {
            throw new IllegalArgumentException("La centrale " + c.getNome() + " non e' nel parco");
        }
    }

    // ===================== Fase 3: risorse =====================

    /** Spazio libero totale per la risorsa, sommando tutte le centrali che la usano. */
    public int getSpazioLibero(TipoRisorsa tipo) {
        int totale = 0;
        for (Centrale c : centrali) {
            if (c instanceof Rifornibile) {
                Rifornibile r = (Rifornibile) c;     // cast: ora posso usare i metodi di Rifornibile
                if (r.getTipoRisorsa() == tipo) {
                    totale += r.getSpazioLibero();
                }
            }
        }
        return totale;
    }

    /**
     * Distribuisce q unita' tra le centrali che usano quella risorsa,
     * riempiendo prima la prima, poi la seconda, ecc.
     * Va chiamato DOPO mercato.acquista(tipo, q).
     */
    public void caricaRisorsa(TipoRisorsa tipo, int q) {
        if (q < 0 || q > getSpazioLibero(tipo)) {
            throw new IllegalArgumentException("Spazio insufficiente per " + q + " unita' di " + tipo);
        }
        int daCaricare = q;
        for (Centrale c : centrali) {
            if (daCaricare == 0) {
                break;
            }
            if (c instanceof Rifornibile) {
                Rifornibile r = (Rifornibile) c;
                if (r.getTipoRisorsa() == tipo) {
                    int quanto = Math.min(daCaricare, r.getSpazioLibero());
                    r.carica(quanto);
                    daCaricare -= quanto;
                }
            }
        }
    }

    // ===================== Fase 5: produzione =====================

    /** Fa produrre tutte le centrali e somma energia e CO2. */
    public RisultatoProduzione produciEnergia(Meteo meteo) {
        int energia = 0;
        double co2 = 0;
        for (Centrale c : centrali) {
            energia += c.produci(meteo);            // polimorfismo
            co2 += c.getEmissioniUltimoTurno();
        }
        return new RisultatoProduzione(energia, co2);
    }

    /**
     * Il Membro A chiama questo metodo se e' avanzata energia.
     * @return quanta energia e' stata immagazzinata dalle batterie
     */
    public int accumulaEccesso(int eccesso) {
        int accumulata = 0;
        for (Centrale c : centrali) {
            if (c instanceof CentraleAccumulo) {
                accumulata += ((CentraleAccumulo) c).accumula(eccesso - accumulata);
            }
        }
        return accumulata;
    }

    /**
     * Il Membro A chiama questo metodo se manca energia.
     * @return quanta energia le batterie sono riuscite a dare
     */
    public int rilasciaAccumulo(int richiesta) {
        int rilasciata = 0;
        for (Centrale c : centrali) {
            if (c instanceof CentraleAccumulo) {
                rilasciata += ((CentraleAccumulo) c).rilascia(richiesta - rilasciata);
            }
        }
        return rilasciata;
    }

    // ===================== Fase 5: bilancio =====================

    /** Somma dei costi fissi di tutte le centrali (li fa pagare il Membro C). */
    public int getCostiFissiTotali() {
        int totale = 0;
        for (Centrale c : centrali) {
            totale += c.getCostoFisso();
        }
        return totale;
    }

    /** Lista in sola lettura: da fuori non si puo' fare add/remove saltando i controlli. */
    public List<Centrale> getCentrali() {
        return Collections.unmodifiableList(centrali);
    }
}

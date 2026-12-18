package smartgrid.energia;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Main di prova SOLO per il Membro B (non fa parte del gioco):
 * qui si puo' stampare, perche' non e' una classe del modello.
 */
public class TestMembroB {

    public static void main(String[] args) {
        testMeteo();
        testMercato();
        testParco();
        testFactory();
    }

    private static void testMeteo() {
        System.out.println("=== 20 turni di Meteo (seed 42, sempre uguali) ===");
        Meteo meteo = new Meteo(new Random(42));
        for (int turno = 1; turno <= 20; turno++) {
            CondizioneMeteo c = meteo.avanzaTurno();
            System.out.println("Turno " + turno + ": " + c
                    + "  solare=" + meteo.getFattoreResa(FonteRinnovabile.SOLARE)
                    + "  eolico=" + meteo.getFattoreResa(FonteRinnovabile.EOLICA));
        }
    }

    private static void testMercato() {
        System.out.println("\n=== Mercato ===");
        MercatoRisorse mercato = new MercatoRisorse();
        System.out.println("Prezzo carbone ora: " + mercato.getPrezzoUnitario(TipoRisorsa.CARBONE));
        System.out.println("Costo per 4 carbone: " + mercato.getCostoAcquisto(TipoRisorsa.CARBONE, 4));
        int pagato = mercato.acquista(TipoRisorsa.CARBONE, 4);
        System.out.println("Comprati 4 carbone per " + pagato + ", ne restano "
                + mercato.getDisponibile(TipoRisorsa.CARBONE)
                + ", nuovo prezzo " + mercato.getPrezzoUnitario(TipoRisorsa.CARBONE));
        mercato.rifornisci(3);
        System.out.println("Dopo rifornisci(3): " + mercato.getDisponibile(TipoRisorsa.CARBONE));
        try {
            mercato.acquista(TipoRisorsa.URANIO, 100);
        } catch (RisorseInsufficientiException e) {
            System.out.println("Eccezione attesa: " + e.getMessage());
        }
    }

    private static void testParco() {
        System.out.println("\n=== Parco centrali, 4 turni ===");
        Meteo meteo = new Meteo(new Random(7));
        MercatoRisorse mercato = new MercatoRisorse();
        ParcoCentrali parco = new ParcoCentrali();

        parco.aggiungi(new CentraleFossile("F01", "Carbonella", 20, 6, 2, TipoRisorsa.CARBONE, 2));
        parco.aggiungi(new CentraleRinnovabile("R01", "Campo Solare", 25, 5, 1, FonteRinnovabile.SOLARE));
        CentraleAccumulo batteria = new CentraleAccumulo("A01", "Mega Batteria", 30, 1, 8);
        parco.aggiungi(batteria);
        System.out.println("Parco pieno? " + parco.isPieno());

        // Fabbisogno finto (in realta' lo calcola il Membro A): basso nei primi
        // turni per caricare la batteria, alto negli ultimi per scaricarla
        int[] fabbisogni = {5, 5, 8, 8};
        for (int turno = 1; turno <= 4; turno++) {
            int fabbisogno = fabbisogni[turno - 1];
            meteo.avanzaTurno();

            // Fase 3: riempio il magazzino di carbone
            int spazio = parco.getSpazioLibero(TipoRisorsa.CARBONE);
            int costo = mercato.acquista(TipoRisorsa.CARBONE, spazio);
            parco.caricaRisorsa(TipoRisorsa.CARBONE, spazio);

            // Fase 5: produzione e batteria
            RisultatoProduzione r = parco.produciEnergia(meteo);
            int energia = r.getEnergiaProdotta();
            String batt;
            if (energia > fabbisogno) {
                batt = "accumulati " + parco.accumulaEccesso(energia - fabbisogno);
            } else {
                batt = "rilasciati " + parco.rilasciaAccumulo(fabbisogno - energia);
            }
            System.out.println("Turno " + turno + " " + meteo.getCondizione()
                    + " (fabbisogno " + fabbisogno + "): comprati " + spazio + " carbone (costo " + costo + "), " + r + ", " + batt
                    + ", " + batteria);
        }
        for (Centrale c : parco.getCentrali()) {
            System.out.println(c + "  manutenzione costa " + c.getCostoManutenzione());
        }
        System.out.println("Costi fissi totali: " + parco.getCostiFissiTotali());

        // Blocco nucleare
        CentraleNucleare nucleare = new CentraleNucleare("N01", "Atomica", 60, 12, 8, 1);
        nucleare.carica(2);
        nucleare.blocca(1);   // costo fisso non pagato
        System.out.println("Nucleare bloccata produce: " + nucleare.produci(meteo));
        System.out.println("Turno dopo produce: " + nucleare.produci(meteo));
    }

    private static void testFactory() {
        System.out.println("\n=== Factory ===");
        Map<String, String> riga = new HashMap<String, String>();
        riga.put("tipo", "rinnovabile");
        riga.put("id", "R02");
        riga.put("nome", "Pale del Carso");
        riga.put("prezzo", "28");
        riga.put("capacita", "7");
        riga.put("costoFisso", "1");
        riga.put("fonte", "EOLICA");
        Centrale c = CentraleFactory.creaDaRecord(riga);
        System.out.println("Creata: " + c + " (classe " + c.getClass().getSimpleName() + ")");
    }
}

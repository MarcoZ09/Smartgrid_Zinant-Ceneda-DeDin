package smartgrid.energia;

import java.util.Map;

/**
 * SIMPLE FACTORY: crea la sottoclasse giusta di Centrale da una riga del
 * file delle centrali. Il Membro A legge il file e passa i campi in una Map
 * (nome colonna -> valore); la Factory, che conosce la gerarchia, costruisce l'oggetto.
 *
 * Esempio di riga CSV (intestazione + dati):
 *   tipo;id;nome;prezzo;capacita;costoFisso;risorsa;consumo;fonte;accumulo
 *   FOSSILE;F01;Carbonella;20;6;2;CARBONE;2;;
 *   RINNOVABILE;R01;Campo Solare;25;5;1;;;SOLARE;
 *   NUCLEARE;N01;Atomica;60;12;8;;1;;
 *   ACCUMULO;A01;Mega Batteria;30;0;1;;;;8
 */
public class CentraleFactory {

    // Costruttore privato: la classe ha solo metodi statici, non serve istanziarla
    private CentraleFactory() {
    }

    public static Centrale creaDaRecord(Map<String, String> campi) {
        String tipo = campi.get("tipo").trim().toUpperCase();
        String id = campi.get("id").trim();
        String nome = campi.get("nome").trim();
        int prezzo = leggiIntero(campi, "prezzo");
        int costoFisso = leggiIntero(campi, "costoFisso");

        switch (tipo) {
            case "FOSSILE":
                return new CentraleFossile(id, nome, prezzo, leggiIntero(campi, "capacita"), costoFisso,
                        TipoRisorsa.valueOf(campi.get("risorsa").trim().toUpperCase()),
                        leggiIntero(campi, "consumo"));
            case "RINNOVABILE":
                return new CentraleRinnovabile(id, nome, prezzo, leggiIntero(campi, "capacita"), costoFisso,
                        FonteRinnovabile.valueOf(campi.get("fonte").trim().toUpperCase()));
            case "NUCLEARE":
                return new CentraleNucleare(id, nome, prezzo, leggiIntero(campi, "capacita"), costoFisso,
                        leggiIntero(campi, "consumo"));
            case "ACCUMULO":
                return new CentraleAccumulo(id, nome, prezzo, costoFisso,
                        leggiIntero(campi, "accumulo"));
            default:
                throw new IllegalArgumentException("Tipo di centrale sconosciuto: " + tipo);
        }
    }

    /** Legge un campo numerico, con un messaggio chiaro se manca o e' scritto male. */
    private static int leggiIntero(Map<String, String> campi, String chiave) {
        String valore = campi.get(chiave);
        if (valore == null || valore.trim().isEmpty()) {
            throw new IllegalArgumentException("Campo mancante: " + chiave);
        }
        try {
            return Integer.parseInt(valore.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Il campo " + chiave + " non e' un numero: " + valore);
        }
    }
}

# SmartGrid – Progetto Membro B: Sottosistema Energetico, Meteo e Mercato Risorse

Dec 18, 2026 · @Marco

## Ruolo del Membro B

Il Membro B costruisce il “motore fisico” di SmartGrid: stabilisce quanta energia producono le centrali, quanto costano le materie prime e quanta CO₂ si emette in ogni turno. Non gestisce i soldi dei giocatori, le aste o la mappa: mette a disposizione dei metodi che il Membro A (motore di gioco e rete) e il Membro C (economia e View) richiamano.

Responsabilità assegnate dalla consegna:

- gerarchia polimorfica delle centrali: consumo di risorse, produzione effettiva, usura, manutenzione, stoccaggio e batteria;
- Meteo probabilistico a stati e suo effetto sulle centrali rinnovabili;
- MercatoRisorse con prezzi che seguono domanda e offerta e rifornimento a ogni round;
- calcolo delle emissioni di CO₂ prodotte nel turno.

Il progetto è scritto in Java: tipi, visibilità e convenzioni dei nomi seguono quel linguaggio. I valori numerici del documento (coefficienti, prezzi, probabilità) sono proposte iniziali da tarare durante i test.

## Diagramma UML delle classi

Per renderlo leggibile, il diagramma è diviso in cinque viste piccole: prima la panoramica con i soli nomi delle classi, poi un dettaglio per ogni zona. In ogni dettaglio compaiono solo gli attributi e i metodi principali; l’elenco completo è nella sezione “Le classi, una per una”.

### 1. Panoramica

Solo i nomi delle classi e come sono collegate, senza linee che si incrociano. Il Giocatore ha un ParcoCentrali, che contiene fino a 3 Centrali, usa il Meteo e produce un RisultatoProduzione. Le quattro sottoclassi di Centrale sono nella vista 2; il Mercato è un blocco a sé, dettagliato nella vista 4.

```mermaid
classDiagram
direction TB
class Giocatore {
  <<Membro C>>
}
Giocatore "1" *-- "1" ParcoCentrali
CentraleFactory ..> Centrale : crea
class Centrale {
  <<abstract>>
}
ParcoCentrali "1" o-- "0..3" Centrale : contiene
ParcoCentrali ..> RisultatoProduzione : crea
ParcoCentrali ..> Meteo : usa
MercatoRisorse "1" *-- "3" ScortaRisorsa
```

### 2. Gerarchia delle centrali

```mermaid
classDiagram
direction TB
class Centrale {
  <<abstract>>
  #int capacitaNominale
  #double efficienza
  #int turniBlocco
  +produci(Meteo meteo) int
  #calcolaProduzioneTeorica(Meteo meteo) int*
  +effettuaManutenzione() void
  +blocca(int turni) void
}
class CentraleFossile {
  -TipoRisorsa combustibile
  -int scorte
  +getEmissioniUltimoTurno() double
}
class CentraleRinnovabile {
  -FonteRinnovabile fonte
}
class CentraleNucleare {
  -int scorte
}
class CentraleAccumulo {
  -int caricaAttuale
  +accumula(int eccesso) int
  +rilascia(int richiesta) int
}
class Rifornibile {
  <<interface>>
  +carica(int quantita) void
  +getSpazioLibero() int
}
Centrale <|-- CentraleFossile
Centrale <|-- CentraleRinnovabile
Centrale <|-- CentraleNucleare
Centrale <|-- CentraleAccumulo
CentraleFossile ..|> Rifornibile
CentraleNucleare ..|> Rifornibile
```

### 3. Meteo

```mermaid
classDiagram
direction LR
class Meteo {
  -CondizioneMeteo corrente
  -double[][] transizioni
  +avanzaTurno() CondizioneMeteo
  +getFattoreResa(FonteRinnovabile f) double
  +forzaCondizione(CondizioneMeteo c) void
}
class CondizioneMeteo {
  <<enumeration>>
  SOLEGGIATO
  VENTOSO
  NUVOLOSO
  TEMPESTA
}
class FonteRinnovabile {
  <<enumeration>>
  SOLARE
  EOLICA
}
Meteo --> CondizioneMeteo : corrente
Meteo ..> FonteRinnovabile : usa
```

### 4. Mercato delle risorse

```mermaid
classDiagram
direction LR
class MercatoRisorse {
  +getCostoAcquisto(TipoRisorsa t, int q) int
  +acquista(TipoRisorsa t, int q) int
  +rifornisci(int numGiocatori) void
}
class ScortaRisorsa {
  -int disponibile
  -int capacitaMassima
  +prezzoUnitario() int
  +costoPer(int q) int
}
class TipoRisorsa {
  <<enumeration>>
  CARBONE
  GAS
  URANIO
}
MercatoRisorse "1" *-- "3" ScortaRisorsa
ScortaRisorsa --> TipoRisorsa : tipo
```

### 5. Parco centrali e produzione

```mermaid
classDiagram
direction TB
class ParcoCentrali {
  +int MAX_CENTRALI$
  +aggiungi(Centrale c) void
  +dismetti(Centrale c) void
  +produciEnergia(Meteo meteo) RisultatoProduzione
  +accumulaEccesso(int eccesso) int
  +rilasciaAccumulo(int richiesta) int
}
class RisultatoProduzione {
  -int energiaProdotta
  -double emissioniCO2
}
ParcoCentrali "1" o-- "0..3" Centrale
ParcoCentrali ..> RisultatoProduzione : crea
```

Come leggere i simboli: `+` pubblico, `-` privato, `#` protetto; il metodo con `*` è astratto, quello con `$` è statico. Per inserire il diagramma come immagine nel documento di progetto, incollate il codice su mermaid.live ed esportatelo in PNG o SVG.

## Le classi, una per una

### Centrale (classe astratta)

Raccoglie ciò che hanno in comune tutte le centrali: nome, prezzo, capacità nominale, efficienza (parte da 1.0, cioè 100%), costo fisso di manutenzione e un contatore dei turni di blocco. È astratta perché una “centrale generica” non esiste: si crea sempre una sottoclasse concreta.

Il metodo `produci(meteo)` è `final` e segue il pattern **Template Method**: fissa i passi uguali per tutti e delega alla sottoclasse solo il calcolo specifico.

```java
public final int produci(Meteo meteo) {
    if (!isOperativa()) return 0;              // bloccata o in manutenzione
    int teorica = calcolaProduzioneTeorica(meteo); // parte polimorfica
    int effettiva = (int) Math.floor(teorica * efficienza);
    if (effettiva > 0) applicaUsura();          // cala l'efficienza
    return effettiva;
}
```

- **Usura**: `applicaUsura()` toglie `usuraPerUtilizzo` all’efficienza (proposta: 0.05, cioè 5% a utilizzo), senza scendere sotto una soglia minima (es. 0.3).
- **Manutenzione**: `getCostoManutenzione()` restituisce un costo proporzionale all’usura, per esempio `prezzoBase × (1 − efficienza) / 2`; `effettuaManutenzione()` riporta l’efficienza a 1.0. Il pagamento lo gestisce il Membro C.
- **Blocco**: `blocca(turni)` imposta `turniBlocco`; `fineTurno()` lo decrementa. `getEmissioniUltimoTurno()` restituisce 0 di default e viene sovrascritto solo dalla centrale fossile.

### Rifornibile (interfaccia)

La implementano solo le centrali che consumano materie prime (fossile e nucleare). Serve alla Fase 3: il gioco può chiedere a qualunque centrale `Rifornibile` quale risorsa usa e quanto spazio libero ha, senza sapere di che tipo è. Rinnovabili e batterie non la implementano, così non si può “caricare carbone in un pannello solare”.

### CentraleFossile

Usa `CARBONE` o `GAS` (campo `combustibile`). Se `scorte ≥ consumoPerTurno` produce `capacitaNominale`, consuma il combustibile e registra le emissioni: `consumoPerTurno × combustibile.getEmissioniPerUnita()`. Se le scorte non bastano produce 0. La `capacitaStoccaggio` proposta è il doppio del consumo per turno.

### CentraleRinnovabile

Non consuma nulla e non emette. La produzione teorica è `capacitaNominale × meteo.getFattoreResa(fonte)`: lo stesso impianto rende di più o di meno a seconda del tempo.

### CentraleNucleare

Consuma `URANIO` come la fossile ma con emissioni zero, e ha un `costoFisso` alto. Se il Membro C non riesce a pagare quel costo a fine turno, chiama `blocca(1)` e nel turno successivo `isOperativa()` restituisce `false`.

### CentraleAccumulo (batteria)

Non produce da sola: `calcolaProduzioneTeorica` restituisce 0. `accumula(eccesso)` immagazzina energia fino a `capacitaMassima` e restituisce quanto ha accettato; `rilascia(richiesta)` restituisce l’energia ceduta, al massimo `caricaAttuale`.

### Enumerazioni: TipoRisorsa, FonteRinnovabile, CondizioneMeteo

Ogni valore di un enum Java può avere dei campi: così i coefficienti stanno in un solo punto e non sono sparsi nel codice.

| TipoRisorsa | CO₂ per unità (proposta) |
| --- | --- |
| CARBONE | 1.0 |
| GAS | 0.5 |
| URANIO | 0.0 |

| CondizioneMeteo | Fattore solare | Fattore eolico |
| --- | --- | --- |
| SOLEGGIATO | 1.0 | 0.3 |
| VENTOSO | 0.6 | 1.0 |
| NUVOLOSO | 0.3 | 0.5 |
| TEMPESTA | 0.1 | 0.0 (pale ferme per sicurezza) |

### Meteo (macchina a stati probabilistica)

Il Meteo è una **catena di Markov**: il tempo del prossimo turno dipende da quello attuale. `transizioni[i][j]` è la probabilità di passare dallo stato i allo stato j; ogni riga somma a 1. `avanzaTurno()` estrae un numero casuale tra 0 e 1 e scorre la riga sommando le probabilità finché non supera il numero estratto.

| Da \\ A | Soleggiato | Ventoso | Nuvoloso | Tempesta |
| --- | --- | --- | --- | --- |
| Soleggiato | 0.50 | 0.20 | 0.20 | 0.10 |
| Ventoso | 0.25 | 0.40 | 0.25 | 0.10 |
| Nuvoloso | 0.25 | 0.25 | 0.35 | 0.15 |
| Tempesta | 0.20 | 0.30 | 0.30 | 0.20 |

`forzaCondizione(c)` serve al comando cheat della modalità debug. Passando un `Random` con seed fisso nel costruttore, le partite di test diventano ripetibili.

### MercatoRisorse e ScortaRisorsa

MercatoRisorse contiene una ScortaRisorsa per ogni `TipoRisorsa` (una `Map`). Ogni scorta calcola il proprio prezzo con la legge della domanda e dell’offerta: più scorte ci sono, più il prezzo è basso.

```latex
prezzo = prezzoMax - (prezzoMax - prezzoMin) \cdot \frac{disponibile}{capacitaMassima}
```

`costoPer(q)` somma il prezzo unità per unità, diminuendo ogni volta `disponibile`: chi compra tanto paga le ultime unità più care. `acquista` lancia un’eccezione (es. `RisorseInsufficientiException`) se il mercato non ha abbastanza unità. `rifornisci(numGiocatori)` aggiunge `rifornimentoBase × numGiocatori` senza superare `capacitaMassima`.

### ParcoCentrali e RisultatoProduzione

ParcoCentrali è l’insieme delle centrali di un giocatore, al massimo `MAX_CENTRALI = 3`. Se `isPieno()` è vero, il controller deve chiamare `dismetti` prima di `aggiungi`; altrimenti `aggiungi` lancia un’eccezione. `produciEnergia(meteo)` chiama `produci` su ogni centrale (polimorfismo), somma energia ed emissioni e restituisce un RisultatoProduzione: un oggetto semplice, a sola lettura, che passa i dati ai Membri A e C.

**Calcolo della CO₂**: `emissioniCO2` è la somma di `getEmissioniUltimoTurno()` di tutte le centrali del parco. Il Membro B calcola le tonnellate; la Carbon Tax in crediti la calcola il Membro C.

### CentraleFactory

Crea la sottoclasse giusta a partire da una riga del file CSV/JSON delle centrali, per esempio in base al campo `tipo`, con uno `switch`. Il Membro A legge il file; la Factory, che conosce la gerarchia, costruisce gli oggetti.

## Relazioni UML e scelte di progetto

Ogni freccia del diagramma ha un significato preciso: è la parte che i docenti controllano di più.

| Relazione UML | Tra | Perché |
| --- | --- | --- |
| Generalizzazione (freccia piena, triangolo vuoto) | Centrale ← 4 sottoclassi | Ogni tipo di centrale “è una” Centrale: eredita usura, manutenzione e blocco |
| Realizzazione (tratteggiata, triangolo vuoto) | Rifornibile ← Fossile, Nucleare | Solo queste due hanno combustibile da caricare |
| Composizione (rombo pieno) | MercatoRisorse ◆ 3 ScortaRisorsa | Le scorte non esistono senza il mercato |
| Composizione | Giocatore ◆ ParcoCentrali | Ogni giocatore ha il suo parco, che muore con lui |
| Aggregazione (rombo vuoto) | ParcoCentrali ◇ 0..3 Centrale | Una centrale esiste anche prima di essere comprata (è sul mercato delle aste) e dopo la dismissione |
| Associazione | Meteo → CondizioneMeteo, Fossile → TipoRisorsa | Attributo che punta a un altro tipo |
| Dipendenza (tratteggiata) | Centrale ⇢ Meteo, Factory ⇢ Centrale | La classe usa l’altra solo come parametro o la crea, senza tenerla come attributo |

Principi OOP usati:

- **Polimorfismo**: ParcoCentrali chiama `produci()` su una `List<Centrale>` senza sapere di che tipo sia ogni elemento.
- **Template Method**: `produci()` è uguale per tutte; cambia solo `calcolaProduzioneTeorica()`.
- **Incapsulamento**: attributi `private`/`protected`; efficienza e scorte si cambiano solo con i metodi, che controllano i limiti.
- **Simple Factory**: la creazione delle centrali da file sta in un solo punto.
- **Separazione dal modello**: nessuna classe del Membro B stampa a video; restituiscono valori che la View del Membro C mostra.

## Collegamento con i Membri A e C, fase per fase

Il sottosistema B entra in gioco nelle fasi 1, 3 e 5; la Fase 2 (asta, Membro C) usa solo il prezzo delle centrali e la Fase 4 (rete, Membro A) non lo usa.

| Fase | Chi chiama | Metodi del Membro B |
| --- | --- | --- |
| 1 – Aggiornamento scenario | A (motore di gioco) | `meteo.avanzaTurno()`, `mercato.rifornisci(numGiocatori)`, `CentraleFactory.creaDaRecord(...)` per le nuove centrali |
| 2 – Asta | C (aste) | `parco.isPieno()`, `parco.dismetti(c)`, `parco.aggiungi(c)` |
| 3 – Risorse e manutenzione | C (controller) | `mercato.getCostoAcquisto(t, q)`, `parco.getSpazioLibero(t)`, `mercato.acquista(t, q)`, `parco.caricaRisorsa(t, q)`, `centrale.getCostoManutenzione()`, `centrale.effettuaManutenzione()` |
| 5 – Produzione | A (distribuzione) | `parco.produciEnergia(meteo)`; poi `parco.accumulaEccesso(e)` se avanza energia oppure `parco.rilasciaAccumulo(r)` se manca |
| 5 – Bilancio | C (economia) | `risultato.getEmissioniCO2()` per la Carbon Tax, `parco.getCostiFissiTotali()`, `centrale.blocca(1)` se il costo fisso nucleare non è pagato, `centrale.fineTurno()` |
| Debug / cheat | C (parser) | `meteo.forzaCondizione(c)`, `mercato.aggiungiScorte(t, q)`, `centrale.effettuaManutenzione()` |

La batteria si carica e scarica **dopo** che il Membro A conosce il fabbisogno delle città: per questo `accumulaEccesso` e `rilasciaAccumulo` sono metodi separati da `produciEnergia`. Conviene concordare subito queste firme con A e C, perché sono il “contratto” tra i moduli.

## Estensioni possibili e preparazione alla verifica

Alla verifica individuale vi chiederanno di modificare il vostro codice: sapere **dove** mettere le mani è la prova che il progetto l’avete capito.

| Modifica probabile | Dove intervenire |
| --- | --- |
| Nuovo tipo di centrale (es. idroelettrica) | Nuova sottoclasse di Centrale con il suo `calcolaProduzioneTeorica`, più un caso nello `switch` di CentraleFactory |
| Nuova condizione meteo (es. NEBBIA) | Un valore in CondizioneMeteo con i suoi fattori, più una riga e una colonna nella matrice `transizioni` |
| Nuova risorsa (es. biomassa) | Un valore in TipoRisorsa e una ScortaRisorsa in più nel costruttore del mercato |
| Prezzi più aggressivi | Solo la formula in `ScortaRisorsa.prezzoUnitario()` |
| La batteria perde energia | Un campo `rendimento` in CentraleAccumulo, usato in `rilascia()` |
| Limite di 4 centrali | Solo la costante `MAX_CENTRALI` |

Estensioni facoltative da proporre nel documento di progetto: eventi casuali (blackout, sciopero dei minatori che dimezza il rifornimento), usura diversa per tipo di centrale, previsione meteo del turno successivo mostrata ai giocatori.

Consiglio pratico: scrivete voi il codice partendo da questo diagramma, una classe alla volta, e provate ogni classe con un piccolo `main` di test (es. 20 turni di Meteo stampati in fila) prima di integrarla.

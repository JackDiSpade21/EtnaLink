# EtnaLink

Progetto universitario di Ingegneria del Software (A.A. 2025/2026 - Università di Catania)  
Sistema software per la gestione di un'azienda di trasporto passeggeri su gomma nel territorio etneo, progettato per Viaggiatori, Autisti, Ispettori e Amministratori.

## Descrizione del Progetto

EtnaLink è un'applicazione Java sviluppata seguendo il processo iterativo UP (Ideazione e 3 iterazioni) per la gestione delle principali attività di un'azienda di trasporto locale. Il sistema copre la configurazione della rete di linee e tratte, la gestione della flotta e degli autisti, la vendita di abbonamenti e prenotazioni, i controlli a bordo, gli indennizzi per ritardo, il servizio on-demand, la documentazione di linea e il calcolo degli stipendi.

All'avvio del sistema viene caricato automaticamente un insieme di dati demo pronti per testare subito tutte le funzionalità, sia tramite interfaccia web locale sia da riga di comando.

## Funzionalità Implementate (Casi d'Uso)

Le funzionalità implementate derivano dall'analisi dei requisiti svolta nelle diverse iterazioni e sono suddivise per area operativa:

### Area Viaggiatore

- **UC1 - Registrazione utente**: registrazione di un nuovo viaggiatore con validazione anagrafica, normalizzazione dei dati e assegnazione delle agevolazioni tariffarie (tra cui Under 12 e Over 65).
- **UC2 - Sottoscrizione e rinnovo abbonamento**: sottoscrizione e rinnovo di abbonamenti su linee attive secondo le politiche tariffarie configurate.
- **UC3 - Prenotazione posto tramite biglietto o abbonamento**: ricerca delle corse disponibili, prenotazione con scelta del posto tramite biglietto singolo o abbonamento, calcolo del prezzo finale e annullamento della prenotazione.
- **UC13 - Richiesta autobus on-demand**: invio di richieste per corse su prenotazione (Standard o VIP) su tratte e orari scelti dall'utente.
- **UC15 - Consultazione documentazione di linea**: navigazione della struttura a cartelle di una linea e consultazione o download di orari, mappe percorso, regolamenti di bordo, avvisi e link informativi.

### Area Autista

- **UC5 - Gestione fine corsa**: chiusura della corsa con registrazione dell'eventuale ritardo ed emissione automatica di voucher di indennizzo ai passeggeri con titolo convalidato in caso di ritardo superiore a 30 minuti.
- **UC12 - Comunicazione variazioni operative di corsa**: segnalazione di ritardi o imprevisti su una corsa, con invio di notifiche ai viaggiatori prenotati.
- **UC17 - Gestione disponibilità straordinari**: inserimento e gestione delle fasce orarie di disponibilità per turni straordinari.

### Area Ispettore

- **UC4 - Convalida titolo a bordo**: verifica a bordo del codice di prenotazione, del posto assegnato e delle eventuali riduzioni, con passaggio dello stato della prenotazione a convalidata.

### Area Amministrativa

- **UC6 - Programmazione e gestione Corse**: programmazione, modifica e soppressione delle corse, con verifica di disponibilità di autobus e autisti e notifica automatica ai passeggeri.
- **UC7 - Gestione della Flotta**: inserimento, aggiornamento e dismissione degli autobus (Standard e VIP) con generazione della relativa configurazione posti.
- **UC8 - Gestione delle politiche di abbonamento**: definizione e gestione delle tipologie di abbonamento e dei relativi costi per linea.
- **UC9 - Gestione tratte e parametri tariffari**: creazione di linee in bozza, inserimento di tratte con fattori territoriali per il calcolo tariffario e attivazione della linea.
- **UC10 - Invio avvisi amministrativi ai passeggeri**: invio di comunicazioni mirate agli utenti iscritti alle notifiche di una linea attiva.
- **UC11 - Gestione autisti e turni ordinari**: inserimento e aggiornamento dei profili autista, dello stipendio base e dei turni ordinari.
- **UC13 - Richiesta autobus on-demand**: approvazione o rifiuto delle richieste on-demand in attesa di conferma manuale.
- **UC14 - Gestione documentazione e mappe di linea**: creazione di cartelle e caricamento/rimozione dei documenti informativi associati alle linee.
- **UC16 - Calcolo stipendio mensile autisti**: calcolo della retribuzione mensile di ciascun autista sommando lo stipendio fisso alle ore di lavoro straordinario effettuate.

## Requisiti di Sistema

Per compilare ed eseguire il progetto sono necessari:

- **Java Development Kit (JDK)**: versione 21 o superiore.
- **Apache Maven**: versione 3.8 o superiore.
- **Browser Web**: qualsiasi browser moderno (Chrome, Firefox, Edge, Safari) per utilizzare l'interfaccia web locale.

## Installazione e Avvio Rapido

### 1. Clonazione del Repository

```bash
git clone https://github.com/JackDiSpade21/EtnaLink.git
cd EtnaLink
```

### 2. Compilazione del Progetto

```bash
mvn clean compile
```

### 3. Esecuzione della Suite di Test

La suite comprende 24 classi di test JUnit 5 (per un totale di 108 test unitari e di integrazione):

```bash
mvn test
```

### 4. Avvio dell'Applicazione

Il progetto può essere avviato sia con l'interfaccia web integrata sia in modalità console (CLI).

**Interfaccia Web (consigliata):**

```bash
java -cp target\classes com.etnalink.web.WebServer
```

*(Su Linux: `java -cp target/classes com.etnalink.web.WebServer`. È possibile passare una porta diversa come argomento, ad esempio `8081`.)*

Una volta avviato il server, l'applicazione è accessibile dal browser all'indirizzo `http://localhost:8080`.

**Interfaccia da riga di comando (CLI):**

```bash
java -cp target\classes com.etnalink.Main
```

*(Su Linux: `java -cp target/classes com.etnalink.Main`.)*

### Account Demo Precaricati

All'avvio vengono inizializzati automaticamente linee (`LIN-01` Catania - Etna Sud, `LIN-02` Catania - Gravina / Canalicchio, `LIN-03` in bozza, `LIN-04` Catania - Paesi Etnei e `LIN-05` Catania - Misterbianco), autobus (`AA123BB` e `ET456LK` Standard, `VIP999ZZ` VIP), corse programmate per il giorno successivo, una richiesta on-demand in attesa, documentazione di esempio sulle linee attive e i seguenti account:

| Ruolo | Email | Password | Note |
| :--- | :--- | :--- | :--- |
| Amministratore | `admin@etnalink.it` | `Admin2026!` | Accesso completo a rete, flotta, corse, autisti, avvisi, on-demand e documenti |
| Ispettore | `ispettore@etnalink.it` | `Isp2026!` | Consultazione prenotazioni e convalida titoli a bordo (`UC4`) |
| Autista | `autista@etnalink.it` | `Aut2026!` | Giuseppe Verdi (CF: `VRDGPP75C12C351Y`) |
| Autista | `carmelo.bianchi@etnalink.it` | `Aut2026!` | Carmelo Bianchi (CF: `BNCCRM82D15C351Z`) |
| Autista | `salvo.russo@etnalink.it` | `Aut2026!` | Salvo Russo (CF: `RSSSLV85M10C351T`) |
| Viaggiatore | `viaggiatore@etnalink.it` | `Viag2026!` | Marco Polo. Abbonamento attivo su `LIN-01` e prenotazione su `CRS-0001` |
| Viaggiatore | `anna@etnalink.it` | `Anna2026!` | Anna Marino (Over 65). Biglietto singolo su `CRS-0002` e richiesta on-demand in attesa |

## Architettura e Design Patterns

La progettazione applica i pattern GRASP e i principali design pattern GoF:

- **Facade & GRASP Controller**: `EtnaLink` (Facade Singleton) coordina gli 11 controller dedicati ai casi d'uso (`RegistrazioneController`, `AbbonamentoController`, `PrenotazioneController`, `ControlloBordoController`, `GestioneCorseController`, `GestioneFlottaController`, `GestioneReteController`, `GestioneAutistiController`, `ComunicazioniController`, `RichiestaOnDemandController`, `DocumentazioneLineaController`), mantenendo separati dominio e interfacce (`view` e `web`).
- **Chain of Responsibility**: validazione modulare delle prenotazioni tramite `PrenotazioneValidator`, `AbstractPrenotazioneValidator`, `ValidationChainBuilder` e i quattro validatori concreti (`TerminePrenotazioneValidator`, `CapienzaEPostoValidator`, `PrenotazioneDuplicataValidator`, `ValiditaAbbonamentoValidator`).
- **State Pattern**: gestione del ciclo di vita di `Prenotazione` (`IStatoPrenotazione`: `PrenotazioneValidaState`, `PrenotazioneConvalidataState`, `PrenotazioneIndennizzataState`, `PrenotazioneAnnullataState`) e di `RichiestaOnDemand` (`IStatoRichiestaOnDemand`: `RichiestaInAttesaState`, `RichiestaApprovataState`, `RichiestaRifiutataState`).
- **Strategy Pattern**: politiche intercambiabili per l'approvazione delle richieste on-demand (`IPoliticaApprovazioneOnDemand` con `ApprovazioneOnDemandAutomaticaStrategy` per servizio Standard e `ApprovazioneOnDemandManualeStrategy` per servizio VIP).
- **Observer Pattern**: meccanismo push per l'invio di notifiche da `SoggettoNotifiche` (estesa da `Corsa` e `Linea`) verso `IOsservatoreNotifiche` (implementata da `Viaggiatore`).
- **Composite Pattern & Polymorphism**: struttura ad albero della documentazione di linea (`ElementoDocumentazione`, `CartellaDocumentazione`, `DocumentoLinea`) con sottoclassi polimorfiche per i diversi formati (`TabellaOrariPdf`, `MappaPercorso`, `RegolamentoBordo`, `AvvisoTestuale`, `LinkInformativo`).
- **Builder Pattern**: costruzione validata dell'entità `Viaggiatore` tramite `ViaggiatoreBuilder`, con normalizzazione dei campi e calcolo automatico delle riduzioni per età.
- **Singleton & Pure Fabrication**: `ClockProvider` per il controllo deterministico del tempo nei test e generatori progressivi di codici univoci nel package `com.etnalink.generator`.

## Testing

La suite di test è scritta in **JUnit 5** e conta **24 classi di test** per un totale di **108 test automatici**, sviluppati in modo incrementale lungo le tre iterazioni (Iterazione 1: 9 classi / 52 test; Iterazione 2: +6 classi / +22 test; Iterazione 3: +9 classi / +34 test).

I test coprono sia i flussi principali sia i casi limite e di errore dei controller, delle regole di dominio (calcolo tariffario, indennizzi per ritardo, stipendi autisti) e dei pattern introdotti (`Chain of Responsibility`, `State`, `Observer`, `Composite`, `Builder` e generatori). L'uso di `ClockProvider` e il reset del catalogo in memoria garantiscono esecuzioni isolate e deterministiche indipendenti dalla data corrente.

## Autori

- Alessandro Arcidiacono
- Emanuele Costanzo
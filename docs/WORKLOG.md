# Diario di progetto - EventLab

**Team:** Leonardo Campana (Booking Service e area operatore) e Nicola (Event Service e area partecipante).

## Attività e avanzamento

| Data | Ore | Attività svolta | Output / commit | Problemi e decisioni |
| --- | --- | --- | --- | --- |
| 10/12/2026 | 09:00 - 13:00 | Configurazione dell'ambiente di sviluppo: Java 21, Maven, Spring Boot e MySQL. Creazione della repository GitHub e organizzazione del lavoro. | README iniziale (`5ff6811`); configurazione delle istanze MySQL locali e dell'IDE. | Risoluzione dei conflitti tra versioni di Java e Maven. Scelta di utilizzare variabili d'ambiente per le credenziali locali, senza condividerle in Git. |
| 10/12/2026 | 14:00 - 18:00 | Inizializzazione dei due microservizi Spring Boot. Definizione delle entità Event e Booking e delle rispettive repository JPA. | Booking Service (`30ef568`), Event Service (`f234a45`), .gitignore comune (`7160ca9`), entità (`0cd07fe`, `0ac46a7`) e repository (`8add3c1`, `7496715`). | Suddivisione del lavoro: Leonardo sulle prenotazioni, Nicola sugli eventi. Utilizzo di due progetti Spring separati e di branch di funzionalità con pull request verso develop. |
| 11/12/2026 | 09:00 - 13:00 | Sviluppo dei DTO di richiesta e risposta, dei mapper, dei service e dei controller REST per entrambi i microservizi. Avvio locale e prime verifiche delle API. | DTO (`cce2cd8`, `d1aad82`), mapper (`e9782ff`, `f9b97ff`), service (`b572867`, `2a329c2`), controller (`ec997c7`, `9aacfe1`). | Risoluzione dei problemi relativi alle variabili d'ambiente e alla configurazione del database. Separazione tra entità persistenti e dati esposti tramite API. Correzione del mapping del parametro utilizzato dalla DELETE delle prenotazioni. |
| 14/12/2026 | 09:00 - 13:00 | Integrazione tra i microservizi mediante RestClient. Introduzione dei Global Exception Handler e della validazione dei DTO con Spring Validation. Controllo degli eventi inesistenti, scaduti e completi, dei duplicati e delle prenotazioni concorrenti. | EventClient e handler centralizzati (`f487867`, `7f2699e`); errori di comunicazione (`92e0d58`); data e capienza (`ebc428a`); validazione richieste (`47800ff`); controllo concorrenza e script Python (`b23ea7b`). | Correzione dei codici HTTP restituiti in caso di evento inesistente o servizio non raggiungibile. Utilizzo di synchronized per serializzare le prenotazioni nella singola istanza. Verifica con 20 richieste concorrenti e 5 posti: 5 prenotazioni accettate e 15 rifiutate. |
| 14/12/2026 | 14:00 - 18:00 | Configurazione di Spring Security e HTTP Basic nei due servizi, definizione delle operazioni pubbliche e riservate all'operatore, esternalizzazione dell'URL dell'Event Service. Sviluppo dei test con JUnit 5, Mockito e MockMvc per Booking Service, mapper e controller. | Configurazione di sicurezza (`085aa9a`, `6f201f6`, `3266c53`), URL configurabile (`207fd71`), test service e mapper (`25bc22b`), test controller (`ea887e1`). Nella stessa giornata, gestione dei duplicati di eventi (`3056e12`). | Scelta di non introdurre utenti partecipanti autenticati, mantenendo pubbliche la consultazione degli eventi, la prenotazione e il conteggio. Le operazioni dell'operatore sono protette. Selezione dei comportamenti principali da verificare nei test. |
| 15/12/2026 | 09:00 - 13:00 | Introduzione di Docker per il Booking Service: Dockerfile, .dockerignore, build dell'immagine e verifica dell'avvio del container. Nicola completa i test unitari dell'Event Service. | Dockerfile Booking Service (`fc28926`); EventServiceTest (`c9d6828`). | Configurazione delle variabili d'ambiente a runtime, senza incorporare le credenziali nell'immagine Docker. Confronto tra l'avvio locale con Spring e quello in container. |
| 15/12/2026 | 14:00 - 18:00 | Completamento della configurazione Docker dell'Event Service e correzione della sicurezza. Definizione del file docker-compose.yml e dello script di inizializzazione MySQL. Avvio e prime verifiche dei servizi tramite Compose. | Aggiornamento security Event Service (`be3eada`); Dockerfile e .dockerignore (`be47387`); Docker Compose e database/init.sql (`fda59c1`). | Scelta di utilizzare un container MySQL con due database separati e un volume persistente. Uso della porta host 3307 per evitare conflitti con MySQL locale e dei nomi dei servizi Docker per la comunicazione interna. |
| 16/12/2026 | 09:00 - 13:00 | Verifica dell'avvio tramite Docker Compose e preparazione della relativa documentazione. Avvio della progettazione del frontend e suddivisione delle attività tra area operatore e area partecipante. | .env.example e docs/DOCKER.md (`2d85a17`); integrazione della configurazione Docker in develop (PR #32). | Verifica della riproducibilità dell'ambiente sui computer del team. Indicazioni comuni per configurare e avviare i container senza condividere credenziali reali. Scelta di utilizzare HTML, CSS e JavaScript senza framework frontend. |
| 16/12/2026 | 14:00 - 18:00 | Creazione della struttura comune del frontend: pagine HTML, foglio di stile condiviso, componenti grafici di riferimento e modulo JavaScript api.js per le chiamate REST. Prima implementazione della tabella degli eventi nell'area operatore. Configurazione CORS nei due servizi. | CORS (`327fcf8`, `5b3cf56`); struttura frontend (`770a7b4`, PR #35); prima pagina admin (`f32ff6c`). | Risoluzione degli errori di accesso del frontend alle API da Live Server. Separazione tra gli stili condivisi e gli stili specifici delle due aree. Suddivisione del lavoro frontend in branch distinti. |
| 17/12/2026 | 09:00 - 13:00 | Leonardo: sviluppo dell'area operatore, modale di creazione evento, inserimento delle credenziali, validazione dei campi, visualizzazione delle prenotazioni e cancellazione con conferma. | Creazione evento e form (`6736156`); vista prenotazioni e CSS (`79bf8fc`); eliminazione prenotazioni (`78a2f89`). | Gestione dei messaggi di errore ricevuti dalle API senza duplicare la logica di business del backend. Aggiornamento dell'interfaccia e dei conteggi dopo le operazioni. Verifiche manuali dei flussi dell'operatore. |
| 17/12/2026 | 14:00 - 18:00 | Nicola: sviluppo dell'area partecipante, visualizzazione degli eventi e dei posti disponibili, pagina di prenotazione e collegamento alle API. | Pagine e script del frontend partecipante (`f62de45`): index.html, booking.html, visitor.css, events.js, booking.js e utils.js. | Allineamento con la struttura condivisa del frontend e gestione delle condizioni di disponibilità degli eventi. |
| 18/12/2026 | 09:00 - 13:00 | Integrazione delle due aree frontend in develop, risoluzione dei conflitti di merge, rimozione dei componenti temporanei e uniformazione dei nomi dei file. Revisione finale dei due backend. | PR #36 e #37 (`d23f5e5`, `8a57e74`); pulizia frontend (`1a5cee3`); correzioni Booking Service (`0896244`); revisione Event Service (`4a27335`); PR #38 e #39 (`4051172`, `f5b4af8`). | Risoluzione del conflitto in admin.html, conservando il lavoro dell'area operatore. Correzione del vincolo composto di unicità su event_id e participant_email e verifica mediante SHOW INDEX e SHOW CREATE TABLE su MySQL. |
| 18/12/2026 | 14:00 - 18:00 | Avvio del collaudo finale di integrazione: verifica delle funzionalità frontend/backend e dei casi limite relativi alla capienza. Preparazione di una guida tecnica per la correzione dell'errore individuato. | Individuazione del caso di un evento con 15 prenotazioni e capienza ridotta a 14 (posti disponibili: -1). Definizione dell'intervento sul ramo fix/event-capacity-validation. | Il Booking Service impedisce ulteriori prenotazioni, ma l'Event Service consente la riduzione non valida. Proposta: interrogare il conteggio del Booking Service prima della modifica e restituire HTTP 409 in caso di conflitto. Correzione assegnata a Nicola per il successivo collaudo. |
| 21/12/2026 | 09:00 - 13:00 | Nicola: completamento della validazione della capienza nell'Event Service, integrazione con Booking Service e aggiornamento dei test JUnit 5 e Mockito. Merge in develop e verifica della correzione.  Leonardo: diagnosi dell'indisponibilità della pagina durante il test concorrente. Containerizzazione del frontend con Nginx, integrazione in Docker Compose e ripetizione del test Python.| BookingClient, gestione delle eccezioni e test (`2215758`); PR #40 (`0e2767a`).Dockerfile frontend e Compose (`0806904`); PR #41 (`069582c`). | La modifica della capienza al di sotto delle prenotazioni attive viene rifiutata. Correzione del test Mockito mediante simulazione del recupero dell'evento dal repository. Con Live Server, il browser restituiva ERR_CONNECTION_REFUSED e la porta 5500 non risultava in ascolto, mentre le API rispondevano. Con Nginx il problema non si è ripresentato: 5 prenotazioni per 5 posti, pagina raggiungibile (HTTP 200) e quattro container attivi. La causa esatta dell'arresto di Live Server non è stata accertata.|
| 21/12/2026 | 14:00-18:00 | Simulazione dell'installazione da parte del valutatore mediante clone in una directory separata, nuovo progetto Docker Compose e ambiente database indipendente. Verifica del flusso applicativo e preparazione della documentazione finale. | Collaudo dell'installazione pulita; aggiornamento del README e della documentazione (DOCKER, ARCHITECTURE, API, AI_REPORT e diario). Ramo docs/final-documentation. | Avvio riuscito con database inizialmente vuoto e funzionalità verificate. I documenti sono in preparazione sul ramo dedicato; il relativo commit non è ancora presente nella cronologia fornita. |
| 22/12/2026 | 09:00-13:00 | Conclusione Documentazione | Modifica Documentazione Worklog e creazione della "Guida alla Documentazione" da mandare assieme alla repo| |

## Registro sintetico dei test

Le prove riportate si basano sui risultati comunicati dal team durante lo sviluppo. I casi per i quali non è stato registrato un esito puntuale restano da confermare nel collaudo finale.

| Caso | Data | Risultato osservato |
| --- | --- | --- |
| Creazione di un evento valido | 21/12/2026 | Flusso di creazione e consultazione funzionante. |
| Evento senza titolo | - | Atteso HTTP 400. Da registrare l'esito puntuale. |
| Dettaglio evento inesistente | - | Atteso HTTP 404. La prenotazione di un evento inesistente è stata verificata con HTTP 404 il 14/12; confermare anche la GET diretta. |
| Prenotazione valida | 11/12/2026 e 21/12/2026 | Prenotazione registrata; POST riuscita. |
| Prenotazione duplicata | - | Vincolo composto verificato in MySQL il 18/12; registrare anche l'esito della seconda POST con la stessa e-mail sul medesimo evento (atteso HTTP 409). |
| Evento completo e prenotazioni concorrenti | 14/12/2026 e 21/12/2026 | Prima prova: 20 richieste, 5 HTTP 201 e 15 HTTP 409. Dopo un ulteriore caso di superamento della capienza, nell'ultimo collaudo sono state registrate soltanto 5 prenotazioni su 5 posti. |
| Annullamento prenotazione | 11/12/2026 e 17/12/2026 | DELETE e cancellazione da area operatore funzionanti. Verificare nel verbale finale anche l'incremento esatto dei posti disponibili. |
| Modifica evento senza autorizzazione | - | Atteso rifiuto HTTP 401 o 403, secondo le credenziali fornite. Da registrare l'esito puntuale. |
| Riduzione capienza sotto le prenotazioni attive | 21/12/2026 | Operazione rifiutata; difetto corretto. |
| Booking Service: Event Service non disponibile | 14/12/2026 | HTTP 503; ripristinando il servizio, le prenotazioni funzionano. |
| Avvio Docker Compose e installazione pulita | 21/12/2026 | Frontend, due servizi e MySQL avviati; database inizialmente vuoto e flussi verificati. |

I test automatici realizzati con JUnit 5, Mockito e MockMvc sono presenti nei rispettivi moduli Spring Boot. Per i risultati del test concorrente, fare riferimento anche a `scripts/concurrency_test.py`.

## Registro dei difetti

| ID | Descrizione | Gravità | Responsabile | Stato |
| --- | --- | --- | --- | --- |
| BUG-001 | Richieste concorrenti possono superare la capienza. Controllo e salvataggio protetti con synchronized; ultimo collaudo con 5 posti riuscito. | Alta | Leonardo | Chiuso per lo scenario a singola istanza testato |
| BUG-002 | Vincolo di unicità delle prenotazioni da correggere. Vincolo composto su evento ed e-mail verificato in MySQL. | Alta | Leonardo | Chiuso (18/12) |
| BUG-003 | Capienza riducibile al di sotto delle prenotazioni attive, con posti disponibili negativi. Introdotta validazione lato Event Service. | Alta | Nicola | Chiuso (21/12) |
| BUG-004 | Frontend non raggiungibile durante il test concorrente con Live Server. Passaggio a Nginx in Docker e nuovo collaudo riuscito. | Media | Leonardo | Non riprodotto nella configurazione finale (21/12) |

## Rischi e azioni

| Rischio | Probabilità | Impatto | Azione preventiva | Responsabile |
| --- | --- | --- | --- | --- |
| Differenze tra ambienti Windows e Linux | Bassa | Medio | Docker Compose, variabili d'ambiente e prova da installazione pulita. | Entrambi |
| Credenziali locali condivise accidentalmente | Bassa | Alto | File .env escluso da Git e distribuzione di .env.example. | Entrambi |
| Incoerenze di capienza in scenari concorrenti non coperti dal collaudo | Bassa nello scenario dimostrativo | Alto | Controlli lato backend, test concorrenti e limiti della sincronizzazione documentati. | Entrambi |

## Attività prima della consegna

- Verificare le validazioni del titolo (massimo 100 caratteri) e della data futura per la creazione degli eventi, previste dal documento iniziale; non risultano complete nel codice esaminato.
- Registrare gli esiti puntuali dei test ancora da confermare e rieseguire la verifica finale.
- Completare gli orari mancanti, integrare la documentazione in develop e preparare presentazione e demo.

## Utilizzo degli strumenti AI

Gli strumenti AI sono stati utilizzati come supporto per chiarire concetti del corso (microservizi, Docker, Spring Security, JUnit e Mockito), individuare errori, ragionare sui casi limite, predisporre esempi di codice e test e organizzare la documentazione. Le soluzioni sono state discusse, adattate al progetto e progressivamente verificate dal team. Per due casi significativi si rimanda a `docs/AI_REPORT.md`. Il diario è stato aggiornato con l'assistenza AI a partire dalla cronologia Git e dalle attività riportate dal team.



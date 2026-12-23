# EventLab — Architettura del sistema

## 1. Obiettivo e scelte progettuali

EventLab è un'applicazione full-stack per la gestione di eventi gratuiti e delle loro prenotazioni. L'architettura è stata progettata per rispettare i requisiti del project work e applicare i concetti di Java 21, Spring Boot, persistenza relazionale, API REST e separazione delle responsabilità.

La soluzione adotta due microservizi con responsabilità distinte, un frontend statico e un unico server MySQL con due schemi logici. Non sono stati introdotti componenti aggiuntivi quali API gateway, service discovery o message broker, non richiesti per questo progetto introduttivo.

## 2. Diagramma generale

```mermaid
flowchart TD
    U["Browser<br/>Operatore / Partecipante"]
    N["Frontend Nginx<br/>HTML, CSS, JS<br/>Host :5500"]
    E["Event Service<br/>Spring Boot<br/>Host :8081"]
    B["Booking Service<br/>Spring Boot<br/>Host :8082"]

    U -->|Caricamento file statici| N
    U -->|API REST eventi| E
    U -->|API REST prenotazioni| B

    B -->|GET dettaglio evento| E
    E -->|GET conteggio prenotazioni| B

    subgraph DB["MySQL 8.0 — host :3307"]
        ED[("event_db")]
        BD[("booking_db")]
    end

    E -->|JPA / Hibernate| ED
    B -->|JPA / Hibernate| BD
```

Le frecce dal browser ai servizi rappresentano le richieste eseguite dal JavaScript del frontend. Nginx serve i file statici e non funziona come reverse proxy.

I quattro componenti vengono eseguiti tramite Docker Compose. I servizi Java comunicano tra loro sulla rete Docker mediante i nomi event-service e booking-service. Il browser accede invece alle porte pubblicate sull'host.

## 3. Responsabilità dei componenti

| Componente | Responsabilità |
| --- | --- |
| Event Service | Creazione, modifica e consultazione degli eventi; controllo dei titoli duplicati e verifica della capienza durante l'aggiornamento. |
| Booking Service | Creazione, consultazione, conteggio e annullamento delle prenotazioni; controllo dell'esistenza dell'evento, della data, dei duplicati e dei posti disponibili. |
| Frontend | Interfaccia per operatore e partecipante, gestione dei form, invio delle richieste alle API, visualizzazione dei risultati e dei messaggi di errore. |
| MySQL | Persistenza dei dati relativi agli eventi e alle prenotazioni, con vincoli di integrità nelle rispettive tabelle. |
| Nginx | Distribuzione dei file statici del frontend. |

### Confini dei microservizi

L'Event Service è responsabile dei dati dell'evento, compresa la capienza massima. Il Booking Service è responsabile delle prenotazioni e del relativo conteggio.

Per conoscere i dati dell'altro dominio, ciascun servizio utilizza un'API REST. Non sono previste query dirette alle tabelle appartenenti all'altro servizio.

Un singolo server MySQL è condiviso per semplicità operativa, ma i servizi usano schemi distinti:

- event_db: dati degli eventi.
- booking_db: dati delle prenotazioni.

L'associazione tra evento e prenotazione è rappresentata dal valore eventId, non da una relazione JPA verso l'entità Event né da una chiave esterna tra schemi. L'esistenza dell'evento è verificata dal Booking Service tramite REST.

### Schema ER e vincoli

Il seguente diagramma rappresenta le due entità JPA, con i nomi degli attributi Java e i rispettivi tipi logici.

```mermaid
erDiagram
    EVENT ||..o{ BOOKING : "riferimento logico"
    EVENT {
        Long idEvent PK
        String title UK
        String description
        LocalDateTime eventDate
        String location
        Long maxSeats
    }
    BOOKING {
        Long id PK
        Long eventId
        String participantName
        String participantEmail
        LocalDateTime createdAt
    }
```

| Tabella | Schema | Vincoli principali |
| --- | --- | --- |
| events | event_db | ID auto-generato; titolo obbligatorio e univoco; data, luogo e capienza obbligatori; capienza almeno 1 tramite validazione. Descrizione facoltativa, massimo 1000 caratteri nella colonna. |
| bookings | booking_db | ID auto-generato; tutti gli attributi obbligatori; nome (100 caratteri) ed e-mail (255 caratteri); createdAt valorizzato tramite @PrePersist e non aggiornabile da JPA; vincolo univoco composto (event_id, participant_email). |

Un evento può avere zero o più prenotazioni. Ogni prenotazione identifica un evento tramite eventId: la linea tratteggiata indica un'associazione logica non identificante, non una chiave esterna fisica. Il vincolo composto consente la stessa e-mail su eventi diversi, ma non due prenotazioni della stessa e-mail per lo stesso evento.


## 4. Organizzazione interna dei microservizi

Entrambi i progetti adottano un'architettura a livelli.

```mermaid
flowchart LR
    HTTP["Richiesta REST"] --> C["Controller"]
    C --> S["Service"]
    S --> R["Repository"]
    R --> D[("MySQL")]
    S --> M["Mapper"]
    M -.-> DTO["Request / Response DTO"]
    M -.-> EN["Entity"]
    R -.-> EN
    S --> CL["Client REST"]
    CL --> REM["Altro microservizio"]
    C -.-> ERR["Global Exception Handler"]
```

| Componente | Funzione |
| --- | --- |
| Controller | Riceve richieste HTTP, valida i DTO in ingresso, invoca il service e restituisce risposte HTTP. |
| Service | Contiene le regole di business e coordina repository, mapper e client REST. |
| Repository | Interfaccia di accesso ai dati attraverso Spring Data JPA. |
| Entity | Rappresenta i dati persistenti associati alle tabelle del database. |
| DTO | Definisce i dati scambiati attraverso le API, separando la richiesta dalla risposta e dalla rappresentazione persistente. |
| Mapper | Converte entità e DTO, evitando di esporre direttamente il modello persistente. |
| Client REST | Incapsula le richieste HTTP verso l'altro microservizio. |
| Exception Handler | Traduce le eccezioni applicative in risposte HTTP e messaggi strutturati. |
| Security | Definisce accesso pubblico, operazioni riservate, autenticazione e configurazione CORS. |

Le dipendenze sono fornite mediante Dependency Injection. BookingService usa un costruttore esplicito, mentre EventService utilizza Lombok con @RequiredArgsConstructor. Le classi di servizio non costruiscono direttamente i repository.

### Struttura dei package

```text
booking-service/src/main/java/com/eventlab/booking/
├── BookingServiceApplication.java
├── client/         # EventClient
├── controller/     # BookingController
├── dto/
├── entity/         # Booking
├── exceptions/     # GlobalExceptionHandler e eccezioni personalizzate
├── mapper/         # BookingMapper
├── repository/     # BookingRepository
├── security/
└── service/        # BookingService

event-service/src/main/java/com/eventlab/event/
├── EventServiceApplication.java
├── client/         # BookingClient
├── controller/     # EventController
├── Dto/
├── entity/         # Event
├── exception/      # GlobalExceptionEvent e eccezioni personalizzate
├── mapper/         # EventMapper
├── repository/     # EventRepository
├── security/
└── service/        # EventService
```

I nomi dei package sono riportati come presenti nella repository, inclusa la diversa convenzione Dto/dto ed exception/exceptions.

## 5. Comunicazione REST tra i servizi

La comunicazione è sincrona e utilizza Spring RestClient. Gli URL dei servizi remoti sono esternalizzati dalla logica Java e forniti tramite configurazione.

| Client | Servizio chiamato | Endpoint | Dato restituito |
| --- | --- | --- | --- |
| EventClient (Booking Service) | Event Service | GET /api/events/{id} | EventResponseDTO |
| BookingClient (Event Service) | Booking Service | GET /api/bookings/event/{eventId}/count | Numero di prenotazioni attive (Long) |

| Variabile nell'ambiente Compose | Valore |
| --- | --- |
| EVENT_SERVICE_URL | http://event-service:8081 |
| BOOKING_SERVICE_URL | http://booking-service:8082 |

La comunicazione è bidirezionale: la GET di dettaglio evento legge soltanto il repository eventi, mentre la GET del conteggio interroga soltanto il repository prenotazioni.


### Gestione degli errori di comunicazione

EventClient intercetta il 404 remoto, gli errori di accesso alla rete e gli errori HTTP 5xx, traducendoli in eccezioni specifiche del Booking Service.

BookingClient utilizza SimpleClientHttpRequestFactory, con timeout di connessione di 3 secondi e timeout di lettura di 5 secondi. Controlla che il conteggio ricevuto non sia nullo o negativo. Un errore di accesso alla rete genera BookingServiceUnavailableException; una risposta non valida o un'altra RestClientException genera BookingServiceException.

Il controllo della capienza non deve interpretare un servizio irraggiungibile come un conteggio pari a zero.

## 6. Flusso di creazione di una prenotazione

Il frontend invia una richiesta POST a /api/bookings con l'identificativo dell'evento, il nome del partecipante e l'e-mail.

BookingController delega la logica a BookingService.bookEvent(). Il metodo esegue, nell'ordine:

1. Recupero dell'evento tramite EventClient.getEventById().
2. Verifica che la data dell'evento sia successiva alla data corrente.
3. Controllo dell'esistenza di una prenotazione con la stessa coppia evento-e-mail.
4. Conteggio delle prenotazioni attive tramite countByEventId().
5. Verifica che il conteggio sia inferiore a maxSeats.
6. Conversione del BookingRequestDTO in entity Booking.
7. Salvataggio della prenotazione e conversione dell'entità salvata in BookingResponseDTO.

```mermaid
sequenceDiagram
    actor P as Partecipante
    participant F as Frontend nel browser
    participant B as Booking Service
    participant E as Event Service
    participant D as booking_db

    P->>F: Compila il form di prenotazione
    F->>B: POST /api/bookings
    B->>E: GET /api/events/{id}
    alt Evento inesistente o servizio non disponibile
        E-->>B: Errore HTTP o di comunicazione
        B-->>F: Risposta di errore
    else Evento recuperato
        E-->>B: Dati evento e capienza
        B->>B: Verifica data futura
        alt Evento scaduto
            B-->>F: 409 Conflict
        else Data valida
            B->>D: Verifica duplicato evento-e-mail
            D-->>B: Esistenza prenotazione
            alt Prenotazione duplicata
                B-->>F: 409 Conflict
            else Nessun duplicato
                B->>D: Conteggio prenotazioni evento
                D-->>B: Numero prenotazioni attive
                alt Evento completo
                    B-->>F: 409 Conflict
                else Posto disponibile
                    B->>D: INSERT prenotazione tramite JPA
                    D-->>B: Prenotazione salvata
                    B-->>F: 201 Created
                end
            end
        end
    end
    F-->>P: Messaggio di esito
```

Il diagramma rappresenta il flusso applicativo; le conversioni DTO/entity, i singoli componenti Spring e la validazione iniziale del controller sono omessi per leggibilità.

## 7. Modifica della capienza

Durante il collaudo è stato rilevato che ridurre la capienza sotto il numero di prenotazioni già registrate produceva un numero negativo di posti disponibili. Per impedire questo comportamento, EventService.updateEvent() è stato integrato con BookingClient.

Prima di modificare i campi dell'entità:

1. EventService recupera l'evento attraverso EventRepository.findById().
2. Verifica che il nuovo titolo non appartenga a un altro evento (existsByTitleAndIdEventNot).
3. Richiama validateCapacity(), che ottiene il conteggio dal Booking Service.
4. Rifiuta l'aggiornamento se la nuova capienza è inferiore al conteggio attivo.
5. Se i controlli hanno esito positivo, aggiorna i campi dell'entità e salva l'evento.

```mermaid
sequenceDiagram
    actor O as Operatore
    participant E as Event Service
    participant D as event_db
    participant B as Booking Service
    participant BD as booking_db

    O->>E: PUT /api/events/{id} (HTTP Basic)
    E->>D: Ricerca evento e verifica titolo
    D-->>E: Esito
    Note over E: Se evento assente o titolo duplicato, interrompe
    E->>B: GET /api/bookings/event/{id}/count
    B->>BD: Conteggio prenotazioni
    BD-->>B: Numero prenotazioni
    B-->>E: Conteggio
    alt Nuova capienza inferiore al conteggio
        E-->>O: 409 Conflict
    else Nuova capienza sufficiente
        E->>D: Aggiornamento evento
        D-->>E: Evento aggiornato
        E-->>O: Risposta di successo
    end
```

Se il conteggio non può essere ottenuto, la modifica viene interrotta prima dell'aggiornamento dei campi. Nell'implementazione attuale il controllo viene eseguito per ogni PUT valida che supera i precedenti controlli, anche se la capienza non cambia.

## 8. Conteggio, annullamento e disponibilità

Il Booking Service espone una GET pubblica per il numero di prenotazioni attive e una GET riservata all'operatore per le prenotazioni di un evento. Il conteggio viene calcolato interrogando il database; non è memorizzato come contatore aggiuntivo.

```text
postiDisponibili = capienzaMassima - numeroPrenotazioniAttive
```

L'annullamento controlla l'esistenza della prenotazione e la elimina mediante BookingRepository.deleteById(). Le prenotazioni attive corrispondono quindi alle righe ancora presenti per l'evento.

Il frontend combina il valore maxSeats ricevuto dal servizio eventi con il conteggio ottenuto dal servizio prenotazioni. L'informazione visualizzata è una fotografia dello stato al momento delle richieste: la decisione definitiva sulla possibilità di prenotare avviene nel backend.

## 9. Concorrenza e consistenza dei dati

BookingService.bookEvent() è dichiarato synchronized. In una singola istanza Spring del servizio, un solo thread alla volta può eseguire il metodo, comprendendo la lettura del conteggio e il successivo salvataggio.

Questo riduce il rischio che due richieste concorrenti osservino lo stesso ultimo posto disponibile e lo prenotino entrambe. Il vincolo di unicità nel database sulla coppia event_id e participant_email integra il controllo dei duplicati effettuato nel service.

I test effettuati sulla concorrenza delle prenotazioni non hanno avuto particolari problemi dopo le ultime correzioni: su un evento da cinque posti sono state registrate soltanto cinque prenotazioni, e il frontend è rimasto raggiungibile.

EventService utilizza @Transactional per le operazioni locali; getEventById() è marcato readOnly. Le transazioni locali e il lock Java non costituiscono una transazione distribuita.

**Limiti:** synchronized non sincronizza più istanze del Booking Service né coordina direttamente la modifica della capienza effettuata da Event Service. La lettura del conteggio e l'aggiornamento della capienza avvengono in servizi distinti: una prenotazione concorrente può intervenire tra le due operazioni. Il controllo REST risolve il difetto riscontrato nella modifica sequenziale, non tutti i possibili scenari concorrenti distribuiti.

## 10. Frontend

L'interfaccia è realizzata con HTML, CSS e JavaScript, senza framework aggiuntivi.

```text
frontend/
├── Dockerfile
├── index.html           # Elenco degli eventi
├── booking.html         # Form partecipante
├── admin.html           # Gestione eventi e prenotazioni
├── assets/icons/
├── css/
│   ├── style.css
│   ├── admin.css
│   ├── visitor.css
│   └── booking.css
└── js/
    ├── api.js           # Funzioni comuni di accesso alle API
    ├── events.js
    ├── booking.js
    ├── admin.js
    └── utils.js
```

Il modulo api.js centralizza l'accesso alle API, usate dalle pagine dedicate ai diversi flussi. Le basi degli URL sono http://localhost:8081/api/events e http://localhost:8082/api/bookings, coerenti con l'avvio locale definito in Docker Compose.

La funzione asincrona request() utilizza fetch e:

- Controlla response.ok per distinguere una risposta di successo da un errore HTTP.
- Predispone messaggi per 401 e 403 e prova a recuperare il campo message del JSON di errore, se presente.
- Lancia un errore JavaScript che può essere gestito dal codice della pagina.
- Interpreta come JSON un body non vuoto e restituisce null per le risposte prive di contenuto (ad esempio dopo una DELETE riuscita).

Le funzioni createEvent(), updateEvent(), getBookings() e deleteBooking() aggiungono l'header Authorization di HTTP Basic utilizzando le credenziali dell'operatore. Le funzioni di consultazione pubblica, conteggio e prenotazione non lo richiedono.

## 11. Sicurezza e gestione delle eccezioni

Spring Security protegge le operazioni riservate all'operatore. La configurazione è stateless e utilizza HTTP Basic nell'ambiente dimostrativo locale.

| Accesso pubblico | Accesso operatore |
| --- | --- |
| Elenco e dettaglio eventi | Creazione e aggiornamento eventi |
| Creazione prenotazione | Elenco delle prenotazioni di un evento |
| Conteggio prenotazioni attive | Annullamento prenotazione |

L'autorizzazione viene verificata nei microservizi, non soltanto nel frontend. Le credenziali non sono incorporate nel codice JavaScript né nella documentazione: l'operatore le inserisce quando necessario e api.js genera l'header della richiesta.

Le configurazioni CORS consentono al frontend locale di inviare richieste alle API pubblicate su porte differenti. Le porte Compose sono associate alla loopback del computer host. L'autenticazione e le impostazioni di rete sono previste per un ambiente locale dimostrativo, non per la pubblicazione su Internet.

I controller e i DTO gestiscono la validazione dei dati in ingresso. GlobalExceptionHandler (Booking Service) e GlobalExceptionEvent (Event Service) centralizzano la conversione delle eccezioni in risposte HTTP. La logica del service lancia eccezioni applicative invece di dover costruire direttamente risposte HTTP.

| Situazione gestita | Codice HTTP previsto |
| --- | --- |
| Dati richiesti non validi | 400 Bad Request |
| Accesso privo di autenticazione valida | 401 Unauthorized |
| Permessi insufficienti | 403 Forbidden |
| Evento o prenotazione non trovati | 404 Not Found |
| Duplicato, evento completo, evento scaduto o capienza non valida | 409 Conflict |
| Errore nella risposta del servizio remoto gestito dal client | 502 Bad Gateway |
| Servizio remoto non raggiungibile | 503 Service Unavailable |

Questi codici descrivono i principali casi applicativi previsti, non ogni possibile eccezione di rete o di deserializzazione.

## 12. Motivazioni e possibili evoluzioni

| Scelta | Motivazione |
| --- | --- |
| Due microservizi | Responsabilità separate, coerenti con le specifiche e con la suddivisione del lavoro. |
| Un server MySQL con due schemi | Semplifica l'avvio mantenendo distinti i dati gestiti dai servizi. |
| REST sincrono | Permette di verificare le informazioni necessarie al momento delle operazioni, senza ulteriori infrastrutture. |
| DTO e mapper | Mantengono separati il contratto delle API e il modello persistente. |
| Conteggio derivato dalle prenotazioni | Evita di memorizzare un secondo contatore da aggiornare a ogni inserimento o annullamento. |
| Global Exception Handler | Rende omogenea la gestione degli errori senza blocchi try-catch ripetuti nei controller. |
| Nginx per il frontend | Elimina la dipendenza da Live Server durante la demo e consente l'avvio coordinato tramite Compose. |
| Synchronized e vincolo di unicità | Soluzione semplice coerente con una singola istanza locale del Booking Service. |

Possibili miglioramenti futuri includono una strategia atomica di gestione della capienza tra servizi, un controllo della concorrenza adatto a più istanze, timeout espliciti e gestione più estesa delle risposte anomale anche in EventClient, e la revisione della sicurezza in caso di distribuzione non locale.

Per le istruzioni di avvio e i dettagli della configurazione consultare il [README](../README.md) e la [guida Docker](DOCKER.md).

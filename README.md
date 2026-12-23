# EventLab

EventLab è una mini piattaforma web per la gestione di eventi gratuiti e delle relative prenotazioni, realizzata come project work del corso Java e Spring Boot.

Il progetto permette a un operatore di creare e modificare eventi, controllare le prenotazioni e gestire la capienza. I partecipanti possono consultare gli eventi disponibili e prenotare un posto senza registrazione. Il sistema verifica l'esistenza dell'evento, impedisce le prenotazioni duplicate e controlla che i posti disponibili non vengano superati.

## Funzionalità

**Area partecipante**

- Consultazione degli eventi con titolo, descrizione, data, luogo e disponibilità.
- Prenotazione mediante nome ed e-mail.
- Visualizzazione dei posti disponibili e dello stato dell'evento.
- Messaggi di conferma e di errore.

**Area operatore**

- Creazione e modifica degli eventi.
- Visualizzazione della capienza e delle prenotazioni attive.
- Consultazione e annullamento delle prenotazioni.
- Protezione delle operazioni riservate tramite HTTP Basic.

**Controlli applicativi**

- Validazione dei dati e gestione centralizzata delle eccezioni.
- Blocco delle prenotazioni duplicate per evento ed e-mail.
- Blocco delle prenotazioni per eventi inesistenti, scaduti o completi.
- Verifica della capienza rispetto alle prenotazioni esistenti prima della modifica di un evento.

## Screenshot dell'applicazione

### Area partecipante - Elenco degli eventi

Consultazione degli eventi con indicazione dei posti disponibili e dello stato della capienza.

![Elenco eventi e disponibilità](docs/screenshots/home.webp)

### Area partecipante - Prenotazione

Modulo per prenotare un posto inserendo nome ed e-mail.

![Modulo di prenotazione](docs/screenshots/bookingPage.webp)

### Area operatore - Creazione di un evento

Modulo per inserire i dati di un nuovo evento.

![Creazione di un evento](docs/screenshots/EventPanel.webp)

### Area operatore - Gestione delle prenotazioni

Riepilogo degli eventi, delle prenotazioni attive e delle operazioni di annullamento.

![Gestione eventi e prenotazioni](docs/screenshots/bookings.webp)

## Tecnologie utilizzate

| Ambito | Tecnologia |
| --- | --- |
| Linguaggio | Java 21 |
| Backend | Spring Boot 3.5.0, Spring Web, REST e JSON |
| Persistenza | Spring Data JPA, Hibernate, MySQL 8.0 |
| Validazione e sicurezza | Jakarta Validation, Spring Security, HTTP Basic |
| Comunicazione tra servizi | Spring RestClient |
| Frontend | HTML, CSS, JavaScript |
| Web server | Nginx |
| Build e test | Maven, JUnit 5, Mockito, MockMvc |
| Container e versionamento | Docker, Docker Compose, Git |
| Test concorrenti | Python |

## Architettura

L'applicazione è composta da due microservizi Spring Boot indipendenti, un frontend statico servito da Nginx e un server MySQL con due schemi logici.

```mermaid
flowchart TD
    Browser[Browser] --> Frontend["Frontend Nginx :5500"]
    Browser --> Event["Event Service :8081"]
    Browser --> Booking["Booking Service :8082"]
    Event -->|Conteggio prenotazioni REST| Booking
    Booking -->|Dettaglio evento REST| Event
    Event --> EventDB[("event_db")]
    Booking --> BookingDB[("booking_db")]
    subgraph MySQL [MySQL 8.0]
        EventDB
        BookingDB
    end
```

Il frontend caricato dal browser effettua richieste HTTP direttamente alle API. Il Booking Service interroga l'Event Service per ottenere i dati dell'evento. L'Event Service consulta il Booking Service per conoscere le prenotazioni attive prima dell'aggiornamento della capienza.

I due database appartengono allo stesso server MySQL, ma le entità sono gestite dai rispettivi servizi senza una relazione SQL diretta tra i due schemi. Il volume Docker `mysql_data` conserva i dati tra un riavvio e l'altro.

### Struttura della repository

```text
EventLab/
├── event-service/        # API e logica di gestione degli eventi
├── booking-service/      # API e logica di gestione delle prenotazioni
├── frontend/             # Pagine HTML, CSS, JS, asset e Dockerfile
├── database/
│   └── init.sql          # Inizializzazione MySQL
├── docs/                 # Documentazione tecnica e di utilizzo
│   └── screenshots/     # Immagini dell’applicazione
├── scripts/
│   └── concurrency_test.py
├── .env.example          # Modello delle variabili d'ambiente
├── docker-compose.yml
└── README.md
```

## Avvio rapido con Docker Compose (consigliato)

### Prerequisiti

- Git.
- Docker Desktop (Windows) oppure Docker Engine con Docker Compose v2 (Linux), avviato.
- Connessione a Internet per il download delle immagini e delle dipendenze durante la prima build.
- Porte host 5500, 8081, 8082 e 3307 disponibili.

Per questa modalità non è necessario installare Java, Maven, MySQL, IntelliJ IDEA o Live Server sul computer host.

### 1. Clonare il progetto

Clonare l'URL GitHub fornito per la consegna e accedere alla cartella del progetto:

```bash
git clone <URL_DELLA_REPOSITORY>
cd EventLab
```


### 2. Configurare le variabili d'ambiente

Dalla radice di EventLab, creare il file `.env` a partire dal modello già presente.

Linux / Git Bash:

```bash
cp .env.example .env
```

Windows PowerShell:

```powershell
Copy-Item .env.example .env
```

Se il file `.env` esiste già, mantenerlo invece di sovrascriverlo. Aprire il file e inizializzare i campi richiesti inizializzati con "change_me_*":

| Variabile | Descrizione |
| --- | --- |
| `MYSQL_ROOT_PASSWORD` | Password dell'amministratore MySQL |
| `MYSQL_USER` | Utente applicativo MySQL: mantenere `eventlab`, coerentemente con lo script di inizializzazione |
| `MYSQL_PASSWORD` | Password dell'utente applicativo |
| `ADMIN_USERNAME` | Username dimostrativo dell'operatore |
| `ADMIN_PASSWORD` | Password dimostrativa dell'operatore |

Scegliere credenziali locali per il collaudo, senza riutilizzare password personali. Conservare il file `.env` soltanto in locale e non pubblicarlo su Git.

### 3. Avviare l'intero ambiente

```bash
docker compose up -d --build
docker compose ps
```

Docker Compose avvia i seguenti servizi:

| Servizio | Indirizzo interno | Indirizzo host |
| --- | --- | --- |
| Frontend (Nginx) | frontend:80 | http://127.0.0.1:5500 |
| Event Service | event-service:8081 | http://127.0.0.1:8081 |
| Booking Service | booking-service:8082 | http://127.0.0.1:8082 |
| MySQL 8.0 | mysql:3306 | 127.0.0.1:3307 |

Attendere che MySQL risulti `healthy` e che entrambi i servizi Spring Boot abbiano completato l'avvio. Se necessario, consultare i log:

```bash
docker compose logs -f event-service booking-service
```

Premere Ctrl+C per uscire dalla visualizzazione dei log senza arrestare i container.

### 4. Accedere all'applicazione

- [Area partecipante](http://127.0.0.1:5500/)
- [Area operatore](http://127.0.0.1:5500/admin.html)

Utilizzare le credenziali `ADMIN_USERNAME` e `ADMIN_PASSWORD` definite nel proprio file `.env` quando il frontend richiede l'autenticazione. I partecipanti non necessitano di credenziali.

Al primo avvio, il database non contiene necessariamente eventi: crearne uno dall'area operatore per iniziare la dimostrazione.

## Dati dimostrativi e prova del flusso completo

Dall'area operatore, creare un evento con questi dati di esempio (scegliere sempre una data futura):

| Campo | Valore dimostrativo |
| --- | --- |
| Titolo | Workshop Java |
| Descrizione | Introduzione allo sviluppo di applicazioni Java |
| Data | Una data futura alle 18:00 |
| Luogo | Napoli |
| Capienza massima | 2 |

Dall'area partecipante, effettuare le seguenti operazioni:

1. Consultare l'evento creato e verificare che mostri due posti disponibili.
2. Prenotare un posto con il nome Mario Rossi e l'e-mail mario.rossi@example.com.
3. Verificare che rimanga un posto disponibile.
4. Tentare nuovamente la prenotazione con la stessa e-mail: la richiesta deve essere rifiutata.
5. Prenotare il secondo posto con il nome Anna Verdi e l'e-mail anna.verdi@example.com: l'evento deve risultare completo.
6. Accedere all'area operatore e consultare le due prenotazioni.
7. Tentare di ridurre la capienza a 1: la modifica deve essere rifiutata.
8. Annullare una prenotazione: il posto torna disponibile e può essere prenotato da un altro partecipante.

Il flusso dimostra la creazione, la persistenza e l'integrazione dei dati nei due servizi, i controlli sulla disponibilità e le operazioni riservate all'operatore.

## API REST principali

Tutte le API utilizzano JSON per lo scambio dei dati. Le basi degli URL sono `http://localhost:8081` per Event Service e `http://localhost:8082` per Booking Service.

| Servizio | Metodo | Endpoint | Accesso |
| --- | --- | --- | --- |
| Event | GET | `/api/events` | Pubblico |
| Event | GET | `/api/events/{id}` | Pubblico |
| Event | POST | `/api/events` | Operatore |
| Event | PUT | `/api/events/{id}` | Operatore |
| Booking | POST | `/api/bookings` | Pubblico |
| Booking | GET | `/api/bookings/event/{eventId}` | Operatore |
| Booking | GET | `/api/bookings/event/{eventId}/count` | Pubblico |
| Booking | DELETE | `/api/bookings/{id}` | Operatore |

Esempio di richiesta di creazione evento (POST sulla porta 8081, con HTTP Basic e Content-Type application/json):

```json
{
  "title": "Workshop Java",
  "description": "Introduzione a Java",
  "eventDate": "2027-03-20T18:00:00",
  "location": "Napoli",
  "maxSeats": 2
}
```

Sostituire la data con una data futura, se necessario.

Esempio di prenotazione (POST sulla porta 8082, Content-Type application/json):

```json
{
  "eventId": 1,
  "participantName": "Mario Rossi",
  "participantEmail": "mario.rossi@example.com"
}
```

Sostituire `eventId` con l'identificativo dell'evento effettivamente creato.

Le risposte utilizzano codici HTTP coerenti con le operazioni: 200 per consultazione e aggiornamento, 201 per creazione, 204 per annullamento. I principali errori applicativi sono 400 (dati non validi), 401/403 (accesso non autorizzato), 404 (risorsa inesistente), 409 (conflitto, ad esempio capienza o duplicati), 502 e 503 (problemi di comunicazione tra servizi).

## Avvio locale dei microservizi senza Docker

Questa modalità è destinata principalmente allo sviluppo. Richiede Java 21 (JDK), Maven o Maven Wrapper e un server MySQL 8.0 raggiungibile. Verificare le versioni con:

```bash
java --version
mvn --version
```

Predisporre i database `event_db` e `booking_db` e un utente MySQL con i permessi necessari per entrambi. Nel caso di un'installazione locale, utilizzare il nome e la password dell'utente configurato sul proprio computer.

Aprire ciascun progetto Spring Boot separatamente. Configurare le variabili d'ambiente nelle configurazioni di esecuzione dell'IDE oppure nei rispettivi terminali:

| Variabile | Event Service | Booking Service |
| --- | --- | --- |
| `DB_URL` | jdbc:mysql://localhost:3306/event_db | jdbc:mysql://localhost:3306/booking_db |
| `DB_USERNAME` | Utente MySQL locale | Utente MySQL locale |
| `DB_PASSWORD` | Password MySQL locale | Password MySQL locale |
| `ADMIN_USERNAME` | Username operatore | Stesso username |
| `ADMIN_PASSWORD` | Password operatore | Stessa password |
| `BOOKING_SERVICE_URL` | http://localhost:8082 | Non necessaria |
| `EVENT_SERVICE_URL` | Non necessaria | http://localhost:8081 |

Se MySQL viene eseguito tramite Docker sulla porta host 3307, sostituire 3306 con 3307 negli URL JDBC locali. Il file `.env` della radice è letto da Docker Compose: non viene automaticamente caricato da un processo Maven avviato in un terminale.

Avviare i microservizi da due terminali distinti, uno nella cartella `event-service` e uno nella cartella `booking-service`:

```bash
./mvnw spring-boot:run
```

Su Windows PowerShell, utilizzare `.\mvnw.cmd spring-boot:run`. In alternativa, utilizzare `mvn spring-boot:run` con Maven installato e la JDK 21 configurata.

Il frontend può essere servito sulla porta 5500, ad esempio con Live Server in sviluppo oppure avviando soltanto Nginx tramite Compose dalla radice:

```bash
docker compose up -d --build --no-deps frontend
```

Non avviare simultaneamente i microservizi locali e quelli in Docker sulle stesse porte.

## Test e verifiche

I due servizi includono test JUnit 5. Mockito permette di isolare le dipendenze e MockMvc supporta i test dei controller del Booking Service.

Per eseguire i test di un microservizio, posizionarsi nella sua cartella e avviare:

```bash
./mvnw test
```

Su Windows PowerShell, utilizzare `.\mvnw.cmd test`. In alternativa, utilizzare `mvn test`. I test che caricano l'intero contesto Spring possono richiedere un database raggiungibile e le variabili d'ambiente configurate.

Sono stati svolti collaudi manuali delle API e del frontend, verifica della sicurezza, test di concorrenza per la creazione delle prenotazioni e test di avvio da una nuova copia della repository con volumi Docker separati.

Per il test concorrente, creare un evento futuro con 5 posti e nessuna prenotazione; configurare il suo ID e 20 richieste nello script `scripts/concurrency_test.py` e avviarlo dalla radice della repository:

```bash
python3 scripts/concurrency_test.py
```

Su Windows è possibile utilizzare `python` al posto di `python3`, se questo è il comando disponibile. Il test eseguito dal team ha accettato soltanto 5 prenotazioni, nel rispetto della capienza, e il frontend Nginx è rimasto raggiungibile.

## Arresto e persistenza

Per arrestare l'applicazione senza perdere i dati:

```bash
docker compose down
```

Per avviarla nuovamente:

```bash
docker compose up -d
```

Il volume MySQL viene conservato. Per ricostruire le immagini dopo modifiche al codice, utilizzare `docker compose up -d --build`.

> Attenzione: `docker compose down -v` rimuove anche il volume MySQL e cancella i dati dell'installazione Docker. Utilizzarlo soltanto se si desidera intenzionalmente azzerare il database di questo progetto.

## Limitazioni e possibili sviluppi futuri

EventLab è un'applicazione dimostrativa per uso locale. Non prevede registrazione dei partecipanti, gestione di pagamenti o autenticazione avanzata, funzionalità non richieste dalle specifiche.

Il controllo della concorrenza delle prenotazioni utilizza la sincronizzazione a livello della singola istanza del Booking Service. Il vincolo di unicità nel database tutela inoltre la coppia evento-e-mail. La verifica della capienza durante una modifica dell'evento consulta il conteggio tramite REST: non costituisce una transazione atomica tra i due microservizi e non garantisce la coerenza in tutti i casi di aggiornamenti della capienza e prenotazioni simultanei.

L'architettura attuale è destinata al collaudo locale con una singola istanza per servizio; autenticazione HTTP Basic, configurazione di rete e gestione delle credenziali sono scelte dimostrative, non una configurazione per la pubblicazione su Internet.

## Documentazione

La documentazione del progetto è disponibile nella cartella `docs/`.

| Documento | Contenuto |
| --- | --- |
| [ARCHITECTURE.md](docs/ARCHITECTURE.md) | Architettura dei microservizi, modello dati e comunicazione tra i servizi. |
| [API.md](docs/API.md) | Endpoint REST, esempi JSON, permessi di accesso e codici HTTP. |
| [DOCKER.md](docs/DOCKER.md) | Configurazione, avvio e gestione dell'ambiente Docker. |
| [AI_REPORT.md](docs/AI_REPORT.md) | Utilizzo degli strumenti AI, verifica dei suggerimenti e valutazione critica. |
| [WORKLOG.md](docs/WORKLOG.md) | Diario di progetto, attività svolte, test, difetti e rischi. |

## Autori

- **Leonardo Campana** — Booking Service, area operatore, integrazione e test.
- **Nicola** — Event Service, area partecipante, integrazione e test.

Project work finale del corso Java 21 e Spring Boot.

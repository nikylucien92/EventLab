# EventLab — Guida Docker

La configurazione Docker di EventLab consente di avviare l'intera applicazione (frontend, due microservizi e database) con Docker Compose, senza configurare separatamente Java, Maven, MySQL o un web server sul computer di chi esegue il progetto.

## 1. Prerequisiti

- Git.
- Docker Desktop su Windows oppure Docker Engine con Docker Compose v2 su Linux.
- Connessione a Internet per scaricare immagini e dipendenze durante la prima build.
- Porte host 5500, 8081, 8082 e 3307 disponibili.

Verificare che il motore Docker sia avviato:

```bash
docker --version
docker compose version
docker info
```

Eseguire i comandi Compose dalla directory principale di EventLab, dove è presente `docker-compose.yml`.

## 2. Componenti e rete

Docker Compose gestisce quattro servizi sulla rete del progetto.

| Servizio Compose | Immagine | Indirizzo interno | Indirizzo host |
| --- | --- | --- | --- |
| mysql | mysql:8.0 (ufficiale) | mysql:3306 | 127.0.0.1:3307 |
| event-service | Build da event-service/Dockerfile | event-service:8081 | 127.0.0.1:8081 |
| booking-service | Build da booking-service/Dockerfile | booking-service:8082 | 127.0.0.1:8082 |
| frontend | Build da frontend/Dockerfile (Nginx) | frontend:80 | 127.0.0.1:5500 |

```mermaid
flowchart TD
    A["Browser"] -->|HTTP 5500| N["Nginx · frontend"]
    A -->|HTTP 8081| E["Event Service"]
    A -->|HTTP 8082| B["Booking Service"]
    E -->|REST: conteggio| B
    B -->|REST: dettaglio evento| E
    E --> D1[("event_db")]
    B --> D2[("booking_db")]
    subgraph MySQL [mysql:3306]
        D1
        D2
    end
    MySQL --- V[("Volume mysql_data")]
```

I servizi comunicano sulla rete interna di Compose tramite i nomi dei servizi, senza utilizzare gli indirizzi IP dei container. Le porte pubblicate sono vincolate all'interfaccia di loopback del computer host. Nginx distribuisce i file statici: è il JavaScript eseguito dal browser a chiamare direttamente le API Spring Boot, non Nginx a inoltrare le richieste come reverse proxy.

### Connessioni tra i servizi

| Variabile passata da Compose | Valore interno |
| --- | --- |
| DB_URL (Event Service) | jdbc:mysql://mysql:3306/event_db |
| DB_URL (Booking Service) | jdbc:mysql://mysql:3306/booking_db |
| EVENT_SERVICE_URL (Booking Service) | http://event-service:8081 |
| BOOKING_SERVICE_URL (Event Service) | http://booking-service:8082 |

Dentro un container, localhost indica il container stesso. La porta 3307 è utilizzata per collegarsi a MySQL dall'host; i servizi Java utilizzano la porta 3306 del container.

Il frontend mantiene la porta host 5500 già utilizzata in sviluppo, evitando di cambiare gli indirizzi delle API e le origini CORS previste per localhost e 127.0.0.1.

## 3. Immagini e Dockerfile

I Dockerfile dei due microservizi adottano una build multi-stage:

1. Una fase di compilazione con Maven e Java 21 produce il JAR Spring Boot.
2. Una fase di esecuzione con un runtime Java 21 avvia il JAR.

Le immagini dei microservizi vengono costruite a partire dal sorgente della repository. I relativi .dockerignore escludono file non necessari alla build, compresi quelli di configurazione locale riservati.

Il Dockerfile del frontend usa Nginx e copia le pagine HTML e le directory CSS, JavaScript e asset nella directory /usr/share/nginx/html. Non è prevista una fase di compilazione del frontend.

MySQL usa direttamente l'immagine ufficiale mysql:8.0; non necessita di un Dockerfile personalizzato. Per questo motivo docker compose build costruisce tre immagini, mentre docker compose up avvia quattro servizi.

## 4. Configurazione dell'ambiente

Creare il file .env nella radice di EventLab a partire da .env.example.

Linux / Git Bash:

```bash
cp .env.example .env
```

Windows PowerShell:

```powershell
Copy-Item .env.example .env
```

Se .env esiste già, non sovrascriverlo. Aprire il file e impostare le variabili richieste.

| Variabile | Funzione |
| --- | --- |
| MYSQL_ROOT_PASSWORD | Password dell'utente amministratore MySQL |
| MYSQL_USER | Utente applicativo: mantenere eventlab per coerenza con init.sql |
| MYSQL_PASSWORD | Password dell'utente applicativo |
| ADMIN_USERNAME | Username dimostrativo dell'operatore |
| ADMIN_PASSWORD | Password dimostrativa dell'operatore |

Le credenziali dell'operatore sono condivise dai due servizi tramite Compose, così da permettere l'accesso alle operazioni protette dell'applicazione.

Il file .env è una configurazione locale e non deve essere pubblicato su Git. Non è necessario creare file .env separati nei due microservizi. Compose passa ai container le variabili richieste e imposta gli URL interni indicati sopra.

Verificare che il file Compose sia valido senza stampare la configurazione risolta contenente le credenziali:

```bash
docker compose config --quiet
```

## 5. Avvio dell'applicazione

Dalla radice del progetto:

```bash
docker compose up -d --build
docker compose ps
```

- L'opzione --build costruisce/aggiorna le immagini dei servizi.
- L'opzione -d esegue i container in background.

MySQL viene avviato con un healthcheck che prova una query SELECT 1 sullo schema booking_db usando l'utente applicativo. Entrambi i microservizi attendono che MySQL risulti healthy. Il Booking Service attende anche l'avvio del container Event Service, ma service_started non garantisce che l'API Java sia già pronta a rispondere.

Attendere la conclusione effettiva dell'avvio dei microservizi. Consultare i log se necessario:

```bash
docker compose logs -f event-service booking-service
```

Ctrl+C chiude la visualizzazione dei log, senza fermare i container.

### Accesso

- Area partecipante: http://127.0.0.1:5500/
- Area operatore: http://127.0.0.1:5500/admin.html

Usare le credenziali dell'operatore definite nel proprio .env per le funzionalità riservate. Non avviare Live Server sulla porta 5500 quando il frontend Docker è già in esecuzione.

## 6. Verifica delle API e del frontend

Eseguire da Linux o Git Bash:

```bash
curl -I http://127.0.0.1:5500/
curl -i http://127.0.0.1:8081/api/events
curl -i http://127.0.0.1:8082/api/bookings/event/1/count
```

Su Windows PowerShell, utilizzare curl.exe per richiamare l'eseguibile curl direttamente.

I tre endpoint devono rispondere con HTTP 200 quando i servizi sono pronti. In un ambiente appena inizializzato, la GET degli eventi restituisce un array vuoto e il conteggio può restituire zero. Un conteggio zero non dimostra l'esistenza dell'evento.

Per verificare la comunicazione tra i microservizi, creare un evento futuro con capienza positiva dall'area operatore, inserire una prenotazione dall'area partecipante e controllare il numero di posti disponibili. Verificare anche la modifica della capienza e l'annullamento della prenotazione. Il README descrive il flusso di collaudo completo.

## 7. Database, inizializzazione e persistenza

Il container MySQL monta:

| Risorsa | Destinazione interna |
| --- | --- |
| Volume nominato mysql_data | /var/lib/mysql |
| database/init.sql (sola lettura) | /docker-entrypoint-initdb.d/init.sql |

Alla prima inizializzazione di un volume vuoto, l'immagine MySQL crea il database event_db e l'utente applicativo a partire dalle variabili di configurazione. Lo script init.sql predispone gli schemi e i permessi necessari per il funzionamento dei due servizi. Hibernate crea o aggiorna le tabelle applicative.

Il volume mysql_data conserva i dati indipendentemente dal ciclo di vita dei container: l'arresto e la ricreazione dei servizi non comportano la cancellazione delle tabelle.

Gli script di inizializzazione e le credenziali iniziali di MySQL non vengono riapplicati automaticamente a un volume già popolato. Se si cambia la password nel file .env, occorre aggiornare coerentemente l'account MySQL esistente oppure inizializzare un nuovo ambiente di test, senza eliminare dati che si vogliono conservare.

Un server MySQL locale sulla porta 3306 può rimanere attivo, perché EventLab pubblica la porta host 3307.

### Ispezione del database

Con un client grafico come DBeaver, collegarsi a 127.0.0.1, porta 3307, con l'utente applicativo e la password configurati nel proprio .env.

In alternativa, accedere alla console MySQL del container:

```bash
docker compose exec mysql mysql -u root -p
```

Inserire la password di root quando richiesta, poi verificare:

```sql
SHOW DATABASES;
USE event_db;
SHOW TABLES;
USE booking_db;
SHOW TABLES;
SHOW CREATE TABLE bookings;
```

La tabella bookings deve includere il vincolo composto di unicità su event_id e participant_email.

## 8. Ciclo di vita e manutenzione

| Comando | Funzione |
| --- | --- |
| docker compose up -d | Avvia o ricrea l'ambiente |
| docker compose up -d --build | Ricostruisce le immagini e avvia i servizi |
| docker compose ps -a | Mostra container attivi e arrestati |
| docker compose logs -f | Visualizza i log in tempo reale |
| docker compose logs --tail=80 frontend | Mostra i log recenti del web server |
| docker stats | Monitora il consumo di risorse |
| docker compose stop | Arresta i container senza rimuoverli |
| docker compose down | Rimuove i container e la rete, preservando il volume |
| docker compose down -v | Rimuove anche i volumi del progetto |

**Attenzione:** docker compose down -v elimina i dati MySQL persistenti del progetto. Utilizzarlo esclusivamente per azzerare intenzionalmente un ambiente di test sacrificabile. Non utilizzare comandi di pulizia globale di Docker per azzerare EventLab: potrebbero interessare altri progetti.

Quando si modifica un file HTML, CSS o JavaScript, ricostruire l'immagine frontend (i file statici sono copiati nell'immagine, non montati come volume):

```bash
docker compose up -d --build frontend
```

## 9. Collaudo da installazione pulita

Per verificare la riproducibilità senza utilizzare il database dell'ambiente di sviluppo:

1. Arrestare l'installazione originale con docker compose down, senza l'opzione -v.
2. Clonare la repository in una directory distinta e selezionare il branch da collaudare.
3. Creare un nuovo .env partendo dal file .env.example, con credenziali locali di prova.
4. Dalla nuova directory, costruire e avviare un progetto Compose isolato con un nome differente.

```bash
docker compose -p eventlab-clean-test config --quiet
docker compose -p eventlab-clean-test pull mysql
docker compose -p eventlab-clean-test build --no-cache --pull
docker compose -p eventlab-clean-test up -d
docker compose -p eventlab-clean-test ps
```

Nella configurazione attuale mysql_data è un volume gestito da Compose, senza nome globale esplicito e senza dichiarazione external. Il nome di progetto separato genera quindi un volume distinto. Utilizzare un nome di progetto non già utilizzato per garantire un ambiente vuoto. Le porte host sono invece condivise dal computer: l'installazione originale deve essere arrestata prima di avviare quella di test.

L'opzione --no-cache evita il riutilizzo della cache delle build, mentre --pull aggiorna le basi delle immagini. Non viene eliminata la cache Docker globale.

Controllare che MySQL sia healthy, i quattro container siano attivi, l'elenco iniziale degli eventi sia vuoto e il percorso evento → prenotazione → conteggio → annullamento funzioni. Arrestare e riavviare l'ambiente di test per verificare la persistenza.

```bash
docker compose -p eventlab-clean-test down
docker compose -p eventlab-clean-test up -d
```

Una volta terminato il collaudo, arrestare l'ambiente di test usando lo stesso nome di progetto:

```bash
docker compose -p eventlab-clean-test down
```

Il team ha verificato il 21/12/2026 l'avvio da una nuova copia della repository e il funzionamento del flusso applicativo con database separato. Non è stato necessario installare Java, Maven o MySQL nell'ambiente host per avviare i container.

## 10. Risoluzione dei problemi

| Problema | Controllo |
| --- | --- |
| Porta già in uso | Arrestare Live Server, eventuali esecuzioni Spring Boot dall'IDE o altri container sulle porte pubblicate. |
| MySQL unhealthy | Controllare docker compose logs mysql, verificare credenziali, utente applicativo e inizializzazione. |
| Servizio Java non pronto | Attendere il completamento dell'avvio e verificare docker compose logs event-service booking-service. |
| Frontend non raggiungibile | Controllare docker compose ps -a e docker compose logs frontend; usare http://127.0.0.1:5500/. |
| Frontend mostra errore API | Controllare che entrambi i servizi Java siano attivi, che gli endpoint rispondano e che l'origine del browser sia quella configurata in CORS. |
| HTTP 401 o 403 | Controllare le credenziali dell'operatore e i permessi associati all'endpoint. |
| HTTP 502 o 503 | Controllare la comunicazione tra i microservizi e lo stato del servizio remoto. |
| Modifiche frontend non visibili | Ricostruire l'immagine frontend e ricaricare la pagina. |
| Docker permission denied su Linux | Controllare l'accesso dell'utente al daemon Docker; se previsto dalla configurazione locale, usare sudo. |

## 11. Ambito della configurazione

Questa configurazione è destinata al project work e alla dimostrazione in locale, con una singola istanza per microservizio. Non è un ambiente di produzione: le API utilizzano HTTP Basic, le porte sono pubblicate solo sulla loopback e i due servizi condividono l'utente applicativo MySQL. Un'eventuale pubblicazione su Internet richiederebbe una revisione delle misure di sicurezza e della configurazione operativa.

Per i requisiti, il flusso dimostrativo e le istruzioni generali di avvio consultare il [README principale](../README.md).

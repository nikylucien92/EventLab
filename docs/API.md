# EventLab — API REST

Le API scambiano dati JSON. I servizi sono raggiungibili localmente sulle seguenti porte:

- Event Service: http://localhost:8081
- Booking Service: http://localhost:8082

Le operazioni riservate richiedono HTTP Basic, utilizzando le credenziali dell'operatore definite nel file .env (ADMIN_USERNAME e ADMIN_PASSWORD). In Postman selezionare Authorization → Basic Auth. Per POST e PUT impostare Content-Type: application/json.

## 1. Event Service

| Metodo | Endpoint | Accesso | Successo | Principali errori applicativi |
| --- | --- | --- | --- | --- |
| GET | /api/events | Pubblico | 200 — elenco eventi | — |
| GET | /api/events/{id} | Pubblico | 200 — dettaglio evento | 404 |
| POST | /api/events | Operatore | 201 — evento creato | 400, 409 |
| PUT | /api/events/{id} | Operatore | 200 — evento aggiornato | 400, 404, 409, 502, 503 |

### Creazione e aggiornamento

Body JSON per POST http://localhost:8081/api/events oppure PUT http://localhost:8081/api/events/1:

```json
{
  "title": "Workshop Java",
  "description": "Introduzione a Spring Boot",
  "eventDate": "2027-03-20T18:00:00",
  "location": "Napoli",
  "maxSeats": 5
}
```

Utilizzare una data futura e sostituire l'ID nell'URL con quello dell'evento effettivo. Il DTO verifica che titolo e luogo non siano vuoti, che la data sia presente e che la capienza sia un numero intero positivo. La descrizione è facoltativa. Il service rifiuta i titoli duplicati e, durante la modifica, una capienza inferiore alle prenotazioni attive.

Esempio di risposta per GET /api/events/1, POST o PUT:

```json
{
  "idEvent": 1,
  "title": "Workshop Java",
  "description": "Introduzione a Spring Boot",
  "eventDate": "2027-03-20T18:00:00",
  "location": "Napoli",
  "maxSeats": 5
}
```

GET /api/events restituisce un array di questi oggetti oppure [] se non sono presenti eventi.

## 2. Booking Service

| Metodo | Endpoint | Accesso | Successo | Principali errori applicativi |
| --- | --- | --- | --- | --- |
| POST | /api/bookings | Pubblico | 201 — prenotazione creata | 400, 404, 409, 502, 503 |
| GET | /api/bookings/event/{eventId} | Operatore | 200 — elenco prenotazioni | — |
| GET | /api/bookings/event/{eventId}/count | Pubblico | 200 — conteggio | — |
| DELETE | /api/bookings/{bookingId} | Operatore | 204 — prenotazione annullata | 404 |

### Creazione della prenotazione

POST http://localhost:8082/api/bookings

```json
{
  "eventId": 1,
  "participantName": "Mario Rossi",
  "participantEmail": "mario.rossi@example.com"
}
```

L'ID dell'evento deve essere positivo; nome ed e-mail sono obbligatori, con lunghezze massime rispettivamente di 100 e 255 caratteri. L'e-mail deve avere un formato valido. Il servizio verifica inoltre esistenza e data dell'evento, duplicati e disponibilità.

Esempio di risposta HTTP 201:

```json
{
  "id": 10,
  "eventId": 1,
  "participantName": "Mario Rossi",
  "participantEmail": "mario.rossi@example.com",
  "createdAt": "2026-12-21T11:30:00"
}
```

### Consultazione, conteggio e annullamento

- GET http://localhost:8082/api/bookings/event/1 restituisce un array di prenotazioni con la struttura sopra indicata oppure [].
- GET http://localhost:8082/api/bookings/event/1/count restituisce un numero JSON, ad esempio:

```json
1
```

- DELETE http://localhost:8082/api/bookings/10 elimina la prenotazione con ID 10 e restituisce HTTP 204 senza body.

Gli endpoint di elenco e conteggio interrogano direttamente le prenotazioni associate all'ID ricevuto: possono restituire rispettivamente [] e 0 anche se non esiste un evento con quell'ID. Il controllo dell'esistenza dell'evento avviene invece durante la POST.

## 3. Codici di errore

| HTTP | Significato nel progetto |
| --- | --- |
| 400 Bad Request | Validazione del DTO non superata. |
| 401 Unauthorized | Autenticazione richiesta o credenziali non valide. |
| 403 Forbidden | Accesso non consentito per mancanza di permessi. |
| 404 Not Found | Evento o prenotazione inesistenti nelle operazioni che ne verificano l'esistenza. |
| 409 Conflict | Titolo evento duplicato, prenotazione duplicata, evento già iniziato o scaduto, evento completo, riduzione non valida della capienza. |
| 502 Bad Gateway | Errore di comunicazione o risposta remota gestita come errore dal client REST. |
| 503 Service Unavailable | Servizio remoto non raggiungibile. |
| 500 Internal Server Error | Errore interno non riconducibile a uno dei casi applicativi previsti. |

Gli errori gestiti dai Global Exception Handler utilizzano una risposta JSON strutturata. Esempio di prenotazione rifiutata per evento completo:

```json
{
  "timestamp": "2026-12-21T11:35:00",
  "status": 409,
  "error": "Conflict",
  "message": "No available seats for this event",
  "path": "/api/bookings"
}
```

Gli errori di autenticazione e autorizzazione sono gestiti da Spring Security e non necessariamente presentano lo stesso formato JSON.

Gli ID, le date e i valori degli esempi sono dimostrativi.

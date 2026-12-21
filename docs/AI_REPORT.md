# EventLab — Relazione sull'uso degli strumenti AI

**Strumento utilizzato:** ChatGPT (OpenAI).

Durante lo sviluppo abbiamo utilizzato l'intelligenza artificiale come supporto per comprendere tecnologie non approfondite durante il corso, analizzare errori, progettare test e migliorare la documentazione. Le soluzioni sono state discusse, adattate alla struttura del progetto e verificate mediante prove concrete.

Di seguito riportiamo due utilizzi significativi, secondo le indicazioni del project work. I prompt sono sintetizzati a partire dalle richieste effettuate durante lo sviluppo.

## 1. Gestione delle prenotazioni concorrenti

- **Obiettivo:** impedire che richieste simultanee di prenotazione superino la capienza di un evento.
- **Prompt:** «Come possiamo impedire che più richieste simultanee superino i posti disponibili? Fornisci uno script Python per verificare il comportamento.»
- **Suggerimento AI:** utilizzare la mutua esclusione per proteggere il controllo della disponibilità e il salvataggio della prenotazione; simulare richieste simultanee con uno script Python.
- **Modifiche e adattamenti:** nel Booking Service è stato utilizzato `synchronized` sul metodo `bookEvent`, mantenendo i controlli esistenti. Lo script è stato adattato agli endpoint del progetto e dotato di messaggi di debug per monitorare le richieste e il conteggio finale.
- **Verifica:** durante una prova con 20 richieste e 5 posti disponibili sono state accettate 5 prenotazioni (HTTP 201) e respinte le altre 15 (HTTP 409). Il conteggio finale restituito dall'API era 5. In un'altra prova era stato rilevato un superamento della capienza; il collaudo è stato ripetuto e nell'ultima prova, dopo l'integrazione del frontend in Docker Compose, sono state accettate soltanto 5 prenotazioni e la pagina è rimasta accessibile.
- **Valutazione critica:** il suggerimento ha permesso di comprendere l'importanza della sezione critica e di verificare un caso che i test sequenziali non coprono. La soluzione è adatta alla singola istanza del Booking Service utilizzata nel progetto, ma non garantisce la sincronizzazione tra più istanze o con modifiche concorrenti della capienza effettuate dall'altro servizio.

## 2. Progettazione e integrazione dell'architettura a microservizi

- **Obiettivo:** comprendere come organizzare e far comunicare due applicazioni Spring Boot indipendenti, non avendo approfondito l'architettura a microservizi durante il corso.
- **Prompt:** «Dobbiamo creare due progetti Spring separati oppure inserire entrambi i servizi nello stesso progetto? Come gestiamo i rispettivi database e come facciamo comunicare il Booking Service con l'Event Service?»
- **Suggerimento AI:** separare le responsabilità in due applicazioni autonome, utilizzare API REST per lo scambio di dati e mantenere distinti gli schemi del database. Utilizzare RestClient per recuperare le informazioni necessarie da un servizio all'altro.
- **Modifiche e adattamenti:** abbiamo organizzato i due progetti Maven in un'unica repository Git, assegnando loro porte differenti (8081 e 8082) e configurando gli indirizzi dei servizi tramite variabili d'ambiente. Nel Booking Service abbiamo introdotto un `EventClient` per recuperare i dati dell'evento prima della prenotazione, mantenendo ciascun servizio responsabile delle proprie entità e della propria logica. Abbiamo poi adattato la gestione degli errori di comunicazione al progetto.
- **Verifica:** abbiamo avviato entrambi i microservizi e verificato tramite chiamate REST che una prenotazione valida venisse registrata. Abbiamo inoltre verificato il rifiuto della prenotazione per un evento inesistente (HTTP 404) e il comportamento con l'Event Service spento (HTTP 503). L'avvio coordinato è stato successivamente verificato anche tramite Docker Compose.
- **Valutazione critica:** il supporto dell'AI è stato particolarmente utile per comprendere la differenza tra un'applicazione monolitica e un'architettura a microservizi, la separazione delle responsabilità e la comunicazione HTTP. I suggerimenti sono stati applicati gradualmente, senza introdurre componenti avanzati non richiesti dal corso. La separazione dei servizi comporta comunque una maggiore complessità di configurazione e la necessità di gestire le indisponibilità e la coerenza dei dati tra applicazioni indipendenti.

## Considerazioni finali

L'AI è stata utilizzata come strumento di supporto, non come sostituto della comprensione del codice. Il team ha verificato i suggerimenti, corretto quelli non compatibili con il progetto e mantenuto un'architettura proporzionata ai requisiti del corso. La responsabilità delle scelte tecniche e del codice consegnato rimane dei componenti del team.

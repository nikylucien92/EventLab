// Avvio automatico quando viene caricato index.html
document.addEventListener("DOMContentLoaded", function () {
  loadEvents();
});

// Recupero eventi dal backend
async function loadEvents() {
  const eventsContainer = document.getElementById("events-list");
  const loadingMessage = document.getElementById("loading-message");
  const errorMessage = document.getElementById("error-message");

  try {
    // 1. CHIAMATA HTTP PRESENTE IN api.js
    const events = await getEvents();

    loadingMessage.style.display = "none";

    if (!events || events.length === 0) {
      eventsContainer.textContent = "Nessun evento disponibile.";
      return;
    }

    // 2. CICLO GLI EVENTI RICEVUTI DAL BACKEND
    for (const event of events) {
      // 3. CHIAMATA HTTP PRESENTE IN api.js
      const bookingCount = await getBookingCount(event.idEvent);

      // 4. CALCOLO POSTI DISPONIBILI
      const availableSeats = event.maxSeats - bookingCount;

      const isAvailable = availableSeats > 0;

      const percentage =
        event.maxSeats > 0 ? (bookingCount / event.maxSeats) * 100 : 0;

      // 5. CREAZIONE ELEMENTO HTML
      const card = document.createElement("article");

      card.classList.add("event-card");

      card.innerHTML = `
    <div style="display:flex; align-items:center; gap:20px; width:100%;">

        <div style="flex:1.4;">
            <h2 style="margin:0 0 6px;">${escapeHTML(event.title)}</h2>
            <div class="event-meta" style="display:flex; gap:20px;">
                <p style="margin:0;">📅 ${formatDate(event.eventDate)}</p>
                <p style="margin:0;">📍 ${escapeHTML(event.location)}</p>
            </div>
        </div>

        <span class="status ${isAvailable ? "available" : "complete"}">
            ${isAvailable ? "Disponibile" : "Completo"}
        </span>

        <div class="capacity" style="flex:1;">
        
            <div class="capacity-info">
                <span>Posti disponibili</span>
                <strong>${availableSeats} / ${event.maxSeats}</strong>
            </div>
            <div class="progress">
                <span style="width: ${percentage}%"></span>
            </div>
        </div>
        ${
          isAvailable
            ? `<a href="booking.html?id=${encodeURIComponent(event.idEvent)}" class="btn-book">Prenota</a>`
            : `<button class="btn-book" disabled>Prenota</button>`
        }
    </div>
`;

      // 6. AGGIUNTA DELLA SCHEDA ALLA LISTA
      eventsContainer.appendChild(card);
    }
  } catch (error) {
    loadingMessage.style.display = "none";

    errorMessage.textContent = error.message;

    console.error("Errore caricamento eventi:", error);
  }
}

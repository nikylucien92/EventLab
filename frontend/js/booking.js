const eventId = Number(new URLSearchParams(window.location.search).get("id"));
const form = document.getElementById("booking-form");
const confirmButton = document.getElementById("confirm");
const message = document.getElementById("message");
const participantName = document.getElementById("participant-name");
const email = document.getElementById("email");

function setText(id, text) {
  document.getElementById(id).textContent = text;
}
let seatsAvailable = false;

function validateForm() {
  const nameValue = participantName.value.trim();
  const emailValue = email.value.trim();

  const fieldsValid =
    nameValue !== "" && emailValue !== "" && email.checkValidity();

  confirmButton.disabled = !(fieldsValid && seatsAvailable);
}

// EVENT LISTENER
participantName.addEventListener("input", validateForm);
email.addEventListener("input", validateForm);

// Stato iniziale
validateForm();

async function loadEvent() {
  try {
    const events = await getEvents();
    const event = events.find((e) => e.idEvent === eventId);
    if (!event) throw new Error("Evento non trovato.");

    const seats = event.maxSeats - (await getBookingCount(eventId));

    setText("summary-title", event.title);
    setText(
      "summary-date",
      new Date(event.eventDate).toLocaleDateString("it-IT", {
        day: "numeric",
        month: "long",
        year: "numeric",
      }),
    );
    setText("summary-location", event.location);
    setText("summary-seats", `${Math.max(seats, 0)} posti disponibili`);

    seatsAvailable = seats > 0;
    validateForm();
  } catch (error) {
    setText("summary-title", "Evento non disponibile");
    message.textContent = error.message;
  }
}
form.addEventListener("submit", async (e) => {
  e.preventDefault();
  confirmButton.disabled = true;
  message.textContent = "";

  try {
    await createBooking({
      eventId: eventId,
      participantName: participantName.value.trim(),
      participantEmail: email.value.trim(),
    });

    form.reset();
    await loadEvent();
    message.textContent = "Prenotazione confermata!";
    alert("Prenotazione confermata!");
  } catch (error) {
    message.textContent = error.message;
    validateForm();
  }
});

loadEvent();

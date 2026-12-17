document.addEventListener("DOMContentLoaded", async () => {
    await loadEvents();
});

async function loadEvents() {
    const tbody = document.querySelector("#eventsTable tbody");
    const events = await getEvents();

    tbody.innerHTML = "";

    for (const event of events) {
        const tableRow = await createTableRow(event);
        tbody.appendChild(tableRow);
    }
}

// TABELLA GESTIONE EVENTI

async function createTableRow(event) {
    const tableRow = document.createElement("tr");
    const bookedSeats = await getBookingCount(event.idEvent);

    tableRow.innerHTML = `
        <td></td>
        <td>${bookedSeats}/${event.maxSeats}</td>
        <td>
            <button class="btn-icon"
                    title="Modifica evento"
                    aria-label="Modifica evento">
                <img src="assets/icons/pencil-fill.svg" alt="">
            </button>

            <button class="btn-icon"
                    title="Visualizza prenotazioni"
                    aria-label="Visualizza prenotazioni">
                <img src="assets/icons/people-fill.svg" alt="">
            </button>
        </td>
    `;

    tableRow.cells[0].textContent = event.title;

    return tableRow;
}

/*
=======================================

FORM PER NUOVO EVENTO

=======================================
*/

// ELEMENTI DEL FORM

const titleInput = document.getElementById("title");
const descriptionInput = document.getElementById("description");
const dateInput = document.getElementById("date");
const locationInput = document.getElementById("location");
const maxSeatsInput = document.getElementById("maxSeats");

const newEventBtn = document.getElementById("newEventBtn");
const closeModalBtn = document.getElementById("closeModal");

const eventModal = document.getElementById("eventModal");
const eventForm = document.getElementById("eventForm");
const eventFormMessage = document.getElementById("eventFormMessage");


// DATA MINIMA EVENTO

function updateMinDate() {
    const now = new Date();
    now.setMinutes(now.getMinutes() + 1);

    const year = now.getFullYear();
    const month = String(now.getMonth() + 1).padStart(2, "0");
    const day = String(now.getDate()).padStart(2, "0");
    const hours = String(now.getHours()).padStart(2, "0");
    const minutes = String(now.getMinutes()).padStart(2, "0");

    dateInput.min = `${year}-${month}-${day}T${hours}:${minutes}`;
}


// LOGICA FORM

newEventBtn.addEventListener("click", () => {
    updateMinDate();

    eventFormMessage.className = "alert hidden";
    eventFormMessage.textContent = "";

    eventModal.showModal();
});


closeModalBtn.addEventListener("click", () => {
    eventModal.close();
    eventForm.reset();
});


eventForm.addEventListener("submit", (e) => {
    e.preventDefault();

    eventFormMessage.className = "alert hidden";
    eventFormMessage.textContent = "";

    const event = {
        title: titleInput.value.trim(),
        description: descriptionInput.value.trim(),
        eventDate: dateInput.value,
        location: locationInput.value.trim(),
        maxSeats: Number(maxSeatsInput.value)
    };

    openCredentialsModal(
        "Inserisci le credenziali per creare l'evento.",

        async (username, password) => {

            await createEvent(event, username, password);

            eventForm.reset();
            eventModal.close();

            try {
                await loadEvents();

                alert("Evento creato con successo!");

            } catch (error) {

                console.error(
                    "Errore durante l'aggiornamento della tabella:",
                    error
                );

                alert(
                    "Evento creato, ma impossibile aggiornare la tabella."
                );
            }
        }
    );
});


/*
=======================================

DIALOG CREDENZIALI OPERATORE

=======================================
*/

// ELEMENTI DEL DIALOG

const credentialsModal =
    document.getElementById("credentialsModal");

const credentialsForm =
    document.getElementById("credentialsForm");

const credentialsMessage =
    document.getElementById("credentialsMessage");

const credentialsDescription =
    document.getElementById("credentialsDescription");

const closeCredentialsModalBtn =
    document.getElementById("closeCredentialsModal");

const confirmCredentialsBtn =
    document.getElementById("confirmCredentialsBtn");

const usernameInput = document.getElementById("username");
const passwordInput = document.getElementById("password");


// OPERAZIONE IN ATTESA DI AUTENTICAZIONE

let pendingOperation = null;


// APERTURA DIALOG CREDENZIALI

function openCredentialsModal(description, operation) {

    pendingOperation = operation;

    credentialsDescription.textContent = description;

    credentialsForm.reset();

    credentialsMessage.textContent = "";
    credentialsMessage.className = "alert hidden";

    credentialsModal.showModal();
}


// CONFERMA DELLE CREDENZIALI

credentialsForm.addEventListener("submit", async (e) => {

    e.preventDefault();

    if (!pendingOperation || confirmCredentialsBtn.disabled) {
        return;
    }

    credentialsMessage.textContent = "";
    credentialsMessage.className = "alert hidden";

    const username = usernameInput.value;
    const password = passwordInput.value;

    // Impedisce invii multipli durante la richiesta

    confirmCredentialsBtn.disabled = true;
    closeCredentialsModalBtn.disabled = true;

    try {

        await pendingOperation(username, password);

        credentialsModal.close();

    } catch (error) {

        credentialsMessage.textContent = error.message;
        credentialsMessage.className = "alert alert-danger";

        passwordInput.value = "";
        passwordInput.focus();

    } finally {

        confirmCredentialsBtn.disabled = false;
        closeCredentialsModalBtn.disabled = false;
    }
});


// ANNULLAMENTO OPERAZIONE

closeCredentialsModalBtn.addEventListener("click", () => {
    credentialsModal.close();
});


// PULIZIA DEL DIALOG ALLA CHIUSURA

credentialsModal.addEventListener("close", () => {
    credentialsForm.reset();
    pendingOperation = null;
});


// IMPEDISCE LA CHIUSURA CON ESC DURANTE UNA RICHIESTA

credentialsModal.addEventListener("cancel", (e) => {
    if (confirmCredentialsBtn.disabled) {
        e.preventDefault();
    }
});
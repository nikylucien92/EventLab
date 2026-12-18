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

async function loadBookings(eventId, username, password) {
    const tbody = document.querySelector("#bookingsTable tbody");
    const bookings = await getBookings(eventId, username, password);

    tbody.innerHTML = "";

    for (const booking of bookings) {
        const tableRow = createBookingTableRow(booking);
        tbody.appendChild(tableRow);
    }

    return bookings;
}
// TABELLA GESTIONE EVENTI e PRENOTAZIONI

async function createTableRow(event) {
    const tableRow = document.createElement("tr");
    const bookedSeats = await getBookingCount(event.idEvent);

    tableRow.innerHTML = `
        <td></td>
        <td>${bookedSeats}/${event.maxSeats}</td>
        <td>
            <button class="btn-icon edit-event-btn"
                    title="Modifica evento"
                    aria-label="Modifica evento">
                <img src="assets/icons/pencil-fill.svg" alt="">
            </button>

            <button class="btn-icon view-bookings-btn"
                    title="Visualizza prenotazioni"
                    aria-label="Visualizza prenotazioni">
                <img src="assets/icons/people-fill.svg" alt="">
            </button>
        </td>
    `;

    tableRow.cells[0].textContent = event.title;

    const editBtn = tableRow.querySelector(".edit-event-btn");
    const bookingsBtn = tableRow.querySelector(".view-bookings-btn");

    editBtn.addEventListener("click", () => editEvent(event));
    bookingsBtn.addEventListener("click", () => showBookings(event));

    return tableRow;
}

function createBookingTableRow(booking){
    console.log(booking);

    const tableRow = document.createElement("tr");

    tableRow.innerHTML = `
        <td></td>
        <td></td>
        <td>
            <button class="btn-icon delete-booking-btn"
                title="Elimina Prenotazione"
                aria-label="Elimina Prenotazione">
                <img src="assets/icons/trash.svg" alt="">
            </button>
        </td>
    `;

    tableRow.cells[0].textContent = booking.participantName;
    tableRow.cells[1].textContent = booking.participantEmail;

    const deleteBookingBtn = tableRow.querySelector(".delete-booking-btn");

    deleteBookingBtn.addEventListener("click", () => openDeleteBookingModal(booking));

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
const confirmBtn = document.getElementById("confirmCreationBtn");
let editingEventId = null; //per gestire logica bottone inserimento evento/modifica

const eventModal = document.getElementById("eventModal");
const eventForm = document.getElementById("eventForm");
const eventFormMessage = document.getElementById("eventFormMessage");


let bookingCredentials = null; // per conservare credenziali per eliminazione
let selectedBookingsEvent = null;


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
    editingEventId = null;
    eventForm.reset();

    updateMinDate();

    eventFormMessage.className = "alert hidden";
    eventFormMessage.textContent = "";

    confirmBtn.innerText = "Inserisci";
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

    if(editingEventId === null){
        //Crea evento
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
    }else{
        //Modifica Evento
        openCredentialsModal(
        "Inserisci le credenziali per modificare l'evento.",

            async (username, password) => {

                await updateEvent(editingEventId, event, username, password);
                editingEventId = null;   

                eventForm.reset();
                eventModal.close();

                try {
                    await loadEvents();

                    alert("Evento Modificato con successo!");

                } catch (error) {

                    console.error(
                        "Errore durante l'aggiornamento della tabella:",
                        error
                    );

                    alert(
                        "Evento modificato, ma impossibile aggiornare la tabella."
                    );
                }
            }
        );
     
    }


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

/*
==========================

MODIFICA EVENTO

========================
*/


function editEvent(event){

    eventModal.showModal();
    confirmBtn.innerText="Modifica"

    editingEventId = event.idEvent;

    titleInput.value=event.title;
    descriptionInput.value=event.description;
    dateInput.value=event.eventDate;
    locationInput.value=event.location;
    maxSeatsInput.value=event.maxSeats;

}


/*
========================

MOSTRA PARTECIPANTI

========================
*/  

function showBookings(event) {
    const bookingsSection = document.getElementById("bookingsSection");
    const selectedEventTitle = document.getElementById("selectedEventTitle");
    const selectedEventSeats = document.getElementById("selectedEventSeats");

    openCredentialsModal(
        "Inserisci le credenziali per visualizzare le prenotazioni.",

        async (username, password) => {

            bookingCredentials = null;

            const bookings = await loadBookings(
                event.idEvent,
                username,
                password
            );

            bookingCredentials = {
                username: username,
                password: password
            };
            selectedBookingsEvent = event;

            selectedEventTitle.textContent = event.title;

            const bookedSeats = bookings.length;
            const availableSeats = event.maxSeats - bookedSeats;

            selectedEventSeats.textContent =
                `${bookedSeats} posti prenotati · ${availableSeats} disponibili`;

            bookingsSection.classList.remove("hidden");
        }
    );
}

const deleteModal = document.getElementById("deleteBookingModal");
const bookingNameField = document.getElementById("deleteBookingName");
const bookingEmailField = document.getElementById("deleteBookingEmail");

const finalDeleteBtn = document.getElementById("confirmDeleteBookingBtn");
const deleteBookingMessage = document.getElementById("deleteBookingMessage");
const closeDeleteBookingModal = document.getElementById("closeDeleteBookingModal");

let selectedBooking = null;


function openDeleteBookingModal(booking) {

    selectedBooking = booking;

    bookingNameField.textContent = booking.participantName;
    bookingEmailField.textContent = booking.participantEmail;

    deleteBookingMessage.textContent = "";
    deleteBookingMessage.classList.add("hidden");

    deleteModal.showModal();
}

closeDeleteBookingModal.addEventListener("click", () => {
    deleteModal.close();
});

deleteModal.addEventListener("close", () => {
    selectedBooking = null;
});


finalDeleteBtn.addEventListener("click", async () => {

    if (!selectedBooking || !bookingCredentials ||
        !selectedBookingsEvent || finalDeleteBtn.disabled) {
        return;
    }

    deleteBookingMessage.classList.add("hidden");

    finalDeleteBtn.disabled = true;
    closeDeleteBookingModal.disabled = true;

    const username = bookingCredentials.username;
    const password = bookingCredentials.password;

    try {

        await deleteBooking(
            selectedBooking.id,
            username,
            password
        );

        try {

            const bookings = await loadBookings(
                selectedBookingsEvent.idEvent,
                username,
                password
            );

            const bookedSeats = bookings.length;
            const availableSeats =
                selectedBookingsEvent.maxSeats - bookedSeats;

            document.getElementById("selectedEventSeats").textContent =
                `${bookedSeats} posti prenotati · ${availableSeats} disponibili`;

            await loadEvents();

            deleteModal.close();

            alert("Prenotazione eliminata con successo!");

        } catch (error) {

            console.error(error);

            deleteModal.close();

            document.getElementById("bookingsSection")
                .classList.add("hidden");

            bookingCredentials = null;
            selectedBookingsEvent = null;

            alert("Prenotazione eliminata, ma impossibile aggiornare la pagina.");

        }

    } catch (error) {

        deleteBookingMessage.textContent = error.message;
        deleteBookingMessage.className = "alert alert-danger";

    } finally {

        finalDeleteBtn.disabled = false;
        closeDeleteBookingModal.disabled = false;

    }
});

deleteModal.addEventListener("cancel", (e) => {
    if (finalDeleteBtn.disabled) {
        e.preventDefault();
    }
});
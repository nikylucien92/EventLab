document.addEventListener("DOMContentLoaded", async () => {
    const tbody = document.querySelector("#eventsTable tbody");
    const events = await getEvents();
    tbody.innerHTML = "";

    for (const event of events) {
        const tableRow = await createTableRow(event);
        tbody.appendChild(tableRow);
    }
});

//Tabella Gestione Eventi
async function createTableRow(event){
    const tableRow = document.createElement("tr");
    const bookedSeats = await getBookingCount(event.idEvent);

    tableRow.innerHTML = `
        <td>${event.title}</td>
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

    return tableRow;
}




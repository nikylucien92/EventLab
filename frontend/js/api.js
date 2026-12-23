const EVENT_API_URL = "http://localhost:8081/api/events";
const BOOKING_API_URL = "http://localhost:8082/api/bookings";

/*=========================
Funzione HTTP condivisa
========================= */

async function request(url, options = {}) {
    const response = await fetch(url, options);

    if (!response.ok) {

        let message = `Errore HTTP: ${response.status}`;

        if (response.status === 401) {
            message = "Credenziali non valide.";
        } else if (response.status === 403) {
            message = "Operazione non autorizzata.";
        }

        try {
            const error = await response.json();

            if (error.message) {
                message = error.message;
            }

        } catch {
            // Possibile assenza di Json, preserviamo il messaggio
        }

        throw new Error(message);
    }

    const body = await response.text();

    return body ? JSON.parse(body) : null;
}


/* =========================
   Autenticazione
   ========================= */

function getAuthHeader(username, password) {
    return "Basic " + btoa(`${username}:${password}`);
}


/* =========================
   Event API
   ========================= */

async function getEvents() {
    return await request(EVENT_API_URL);
}

async function getEvent(id) {
    return await request(`${EVENT_API_URL}/${id}`);
}

async function createEvent(event,username,password){

    return await request(EVENT_API_URL,{
        method: "POST",
        headers: {
            "Content-Type":"application/json",
            "Authorization": getAuthHeader(username,password)
        },
        body: JSON.stringify(event)
    });

}

async function updateEvent(id,event,username,password){
    return await request(`${EVENT_API_URL}/${id}`,{
        method: "PUT",
        headers:{
            "Content-Type":"application/json",
            "Authorization": getAuthHeader(username,password)
        },
        body: JSON.stringify(event)
    });
}


/* =========================
   Booking API
   ========================= */

async function getBookingCount(eventId) {
    return await request(
        `${BOOKING_API_URL}/event/${eventId}/count`
    );
}

//prenotarsi
async function createBooking(booking){
    return await request(
        BOOKING_API_URL,
        {
            method: "POST",
            headers: { "Content-type": "application/json" },
            body: JSON.stringify(booking)
        }
    )
}

async function getBookings(eventId,username,password){
    return await request(
        `${BOOKING_API_URL}/event/${eventId}`,
        {
            headers: { "Authorization": getAuthHeader(username,password) }
        }
    );
}

async function deleteBooking(id,username,password){
    return await request(
        `${BOOKING_API_URL}/${id}`,
        {
            method: "DELETE",
            headers: {
                "Authorization": getAuthHeader(username,password)
            }
        }
    );
}
/**
 * Protegge i dati testuali prima di inserirli nell'HTML.
 */
function escapeHTML(value) {
  return String(value ?? "").replace(/[&<>"']/g, (char) => {
    const entities = {
      "&": "&amp;",
      "<": "&lt;",
      ">": "&gt;",
      '"': "&quot;",
      "'": "&#39;",
    };

    return entities[char];
  });
}

/**
 * Converte una data ISO ricevuta dal backend
 * in formato italiano.
 */
function formatDate(date) {
  if (!date) {
    return "Data non disponibile";
  }

  const parsedDate = new Date(date);

  if (isNaN(parsedDate.getTime())) {
    return "Data non valida";
  }

  return parsedDate.toLocaleString("it-IT", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  });
}

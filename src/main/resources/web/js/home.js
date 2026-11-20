"use strict";

document.addEventListener("DOMContentLoaded", async function () {
    try {
        var stato = await caricaStato("VIAGGIATORE");
        if (!stato) return;
        var u = stato.currentUser;

        document.getElementById("saluto").textContent = "Ciao " + u.nome + " " + u.cognome + "!";
        document.getElementById("prof-email").textContent = u.email;
        document.getElementById("prof-cf").textContent = u.codiceFiscale;
        document.getElementById("prof-nascita").textContent = formatData(u.dataNascita);

        var sconto = Math.round((u.scontoMassimoOggi || 0) * 100);
        var agevNomi = (u.agevolazioni || []).map(function (a) { return a.descrizione || a.nome; });
        document.getElementById("prof-agev").textContent =
            (agevNomi.length > 0 ? agevNomi.join(", ") : "Nessuna permanente") + " (sconto oggi: " + sconto + "%)";

        var abbEl = document.getElementById("riepilogo-abbonamento");
        if (u.abbonamentoAttivo) {
            var a = u.abbonamentoAttivo;
            abbEl.textContent = "Abbonamento " + a.codice + " (" + a.codiceLinea + " - " + etichetta(a.durata) + "), scadenza " + formatData(a.dataScadenza);
        }
        document.getElementById("riepilogo-titoli").textContent =
            "Prenotazioni: " + (u.prenotazioni || []).length + " | Notifiche: " + (u.notifiche || []).length;
        document.getElementById("riepilogo-voucher").textContent =
            "Credito voucher indennizzi: " + formatEuro(u.creditoTotaleVoucher) + " (" + (u.vouchers || []).length + " voucher)";
    } catch (err) {
        mostraMessaggio(err.message, "err");
    }
});

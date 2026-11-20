"use strict";

var statoBiglietti = null;
var filtroCorrente = "ATTIVI";

function aggiornaBottoniFiltro() {
    document.querySelectorAll("#filtri-biglietti button").forEach(function (b) {
        b.className = b.dataset.filtro === filtroCorrente
            ? "btn btn-piccolo"
            : "btn btn-chiaro btn-piccolo";
    });
}

function popolaBiglietti() {
    var u = statoBiglietti.currentUser;
    var tbody = document.getElementById("tbody-biglietti");
    var lista = (u.prenotazioni || []).filter(function (p) {
        if (filtroCorrente === "ATTIVI") return p.stato === "VALIDA" || p.stato === "CONVALIDATA";
        if (filtroCorrente === "ANNULLATI") return p.stato === "ANNULLATA";
        if (filtroCorrente === "INDENNIZZATI") return p.stato === "INDENNIZZATA";
        return true;
    });

    if (lista.length === 0) {
        var trVuota = document.createElement("tr");
        var td = creaCella("Nessuna prenotazione trovata.");
        td.colSpan = 8;
        trVuota.appendChild(td);
        tbody.replaceChildren(trVuota);
        return;
    }

    var righe = lista.map(function (p) {
        var tr = document.createElement("tr");
        tr.appendChild(creaCella(p.codice));
        tr.appendChild(creaCella(formatDataOra(p.dataOraPartenza)));
        tr.appendChild(creaCella(p.partenza + " -> " + p.destinazione));
        tr.appendChild(creaCella(p.numeroPosto + " (" + etichetta(p.tipologiaPosto) + ")"));
        tr.appendChild(creaCella(etichetta(p.modalita)));
        tr.appendChild(creaCella(formatEuro(p.importoPagato)));
        tr.appendChild(creaCella(etichetta(p.stato)));

        var tdAz = document.createElement("td");
        if (p.stato === "VALIDA") {
            tdAz.appendChild(creaBottone("Annulla", "btn btn-rosso btn-piccolo", async function () {
                try {
                    var res = await api("POST", "/api/prenotazioni/annulla", { codicePrenotazione: p.codice });
                    statoBiglietti = res.state;
                    mostraMessaggio(res.message, "ok");
                    aggiornaTutto();
                } catch (err) {
                    mostraMessaggio(err.message, "err");
                }
            }));
        } else {
            tdAz.textContent = "-";
        }
        tr.appendChild(tdAz);
        return tr;
    });
    tbody.replaceChildren.apply(tbody, righe);
}

function popolaNotificheEVoucher() {
    var u = statoBiglietti.currentUser;
    var tbNot = document.getElementById("tbody-notifiche");
    var rNot = (u.notifiche || []).map(function (n) {
        var tr = document.createElement("tr");
        tr.appendChild(creaCella(formatDataOra(n.dataOra)));
        tr.appendChild(creaCella(n.oggetto));
        tr.appendChild(creaCella(n.messaggio));
        return tr;
    });
    if (rNot.length === 0) {
        var tr = document.createElement("tr");
        var td = creaCella("Nessuna notifica ricevuta.");
        td.colSpan = 3;
        tr.appendChild(td);
        rNot.push(tr);
    }
    tbNot.replaceChildren.apply(tbNot, rNot);

    document.getElementById("credito-voucher").textContent = formatEuro(u.creditoTotaleVoucher);
    var tbVch = document.getElementById("tbody-voucher");
    var rVch = (u.vouchers || []).map(function (v) {
        var tr = document.createElement("tr");
        tr.appendChild(creaCella(v.codice));
        tr.appendChild(creaCella(formatEuro(v.importo)));
        tr.appendChild(creaCella(v.minutiRitardo + " min"));
        tr.appendChild(creaCella(v.codicePrenotazione));
        return tr;
    });
    if (rVch.length === 0) {
        var tr2 = document.createElement("tr");
        var td2 = creaCella("Nessun voucher maturato.");
        td2.colSpan = 4;
        tr2.appendChild(td2);
        rVch.push(tr2);
    }
    tbVch.replaceChildren.apply(tbVch, rVch);
}

function aggiornaTutto() {
    aggiornaBottoniFiltro();
    popolaBiglietti();
    popolaNotificheEVoucher();
}

document.addEventListener("DOMContentLoaded", async function () {
    try {
        statoBiglietti = await caricaStato("VIAGGIATORE");
        if (!statoBiglietti) return;
        aggiornaTutto();
    } catch (err) {
        mostraMessaggio(err.message, "err");
    }

    document.querySelectorAll("#filtri-biglietti button").forEach(function (b) {
        b.addEventListener("click", function () {
            filtroCorrente = b.dataset.filtro;
            aggiornaTutto();
        });
    });
});

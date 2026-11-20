"use strict";

var statoOspite = null;
var postoScelto = null;

function raccogliFermate(linee) {
    var set = new Set();
    linee.forEach(function (l) {
        if (l.stato !== "ATTIVA") return;
        l.tratte.forEach(function (t) {
            set.add(t.partenza);
            set.add(t.destinazione);
        });
    });
    return Array.from(set);
}

function corseFiltrate() {
    var part = document.getElementById("filtro-partenza").value;
    var arr = document.getElementById("filtro-arrivo").value;
    var data = document.getElementById("filtro-data").value;

    return statoOspite.corse.filter(function (c) {
        if (c.stato !== "PROGRAMMATA") return false;
        if (data && String(c.dataOraPartenza || "").slice(0, 10) !== data) return false;
        if (part || arr) {
            var linea = statoOspite.linee.find(function (l) { return l.codice === c.codiceLinea; });
            var ok = linea && linea.tratte.some(function (t) {
                return (!part || t.partenza === part) && (!arr || t.destinazione === arr);
            });
            if (!ok) return false;
        }
        return true;
    });
}

function disegnaPosti(corsa) {
    var griglia = document.getElementById("griglia-posti");
    var nodi = [];
    if (!corsa) {
        griglia.replaceChildren();
        return;
    }
    corsa.mappaPostiStato.forEach(function (p) {
        var btn = document.createElement("button");
        btn.type = "button";
        btn.className = "posto ";
        if (!p.libero) {
            btn.className += "posto-occupato";
            btn.disabled = true;
            btn.textContent = "Posto " + p.numero + " (Occ.)";
        } else if (postoScelto === p.numero) {
            btn.className += "posto-selezionato";
            btn.textContent = "Posto " + p.numero + " (Scelto)";
        } else if (p.tipologia === "PREMIUM") {
            btn.className += "posto-premium";
            btn.textContent = "Posto " + p.numero + " (Prem)";
        } else {
            btn.className += "posto-libero";
            btn.textContent = "Posto " + p.numero + " (" + etichetta(p.caratteristica) + ")";
        }
        btn.addEventListener("click", function () {
            postoScelto = p.numero;
            document.getElementById("numero-posto").value = p.numero;
            disegnaPosti(corsa);
            aggiornaImporto();
        });
        nodi.push(btn);
    });
    griglia.replaceChildren.apply(griglia, nodi);
}

function aggiornaTratte() {
    var codCorsa = document.getElementById("corsa-select").value;
    var corsa = statoOspite.corse.find(function (c) { return c.codice === codCorsa; });
    var trattaSel = document.getElementById("tratta-select");
    if (!corsa) {
        popolaSelect(trattaSel, []);
        disegnaPosti(null);
        return;
    }
    var linea = statoOspite.linee.find(function (l) { return l.codice === corsa.codiceLinea; });
    var opz = (linea ? linea.tratte : []).map(function (t) {
        return { valore: t.partenza + "||" + t.destinazione, testo: t.partenza + " -> " + t.destinazione + " (" + t.chilometri + " km)" };
    });
    popolaSelect(trattaSel, opz);
    disegnaPosti(corsa);
    aggiornaImporto();
}

function aggiornaCorse() {
    var lista = corseFiltrate();
    var corsaSel = document.getElementById("corsa-select");
    var prev = corsaSel.value;
    var opz = lista.map(function (c) {
        return {
            valore: c.codice,
            testo: c.codice + " - " + (c.nomeLinea || c.codiceLinea) + " (" + formatDataOra(c.dataOraPartenza) + ", " + c.postiLiberiCount + " liberi)"
        };
    });
    popolaSelect(corsaSel, opz, lista.some(function (c) { return c.codice === prev; }) ? prev : undefined);
    postoScelto = null;
    document.getElementById("numero-posto").value = "";
    aggiornaTratte();
}

async function aggiornaImporto() {
    var el = document.getElementById("importo-valore");
    var codCorsa = document.getElementById("corsa-select").value;
    var trattaVal = document.getElementById("tratta-select").value;
    if (!codCorsa || !trattaVal) {
        el.textContent = "-";
        return;
    }
    var parti = trattaVal.split("||");
    var numPosto = document.getElementById("numero-posto").value || "0";
    try {
        var qs = new URLSearchParams({
            guest: "true",
            codiceCorsa: codCorsa,
            partenza: parti[0],
            destinazione: parti[1],
            numeroPosto: numPosto,
            modalita: "BIGLIETTO_SINGOLO"
        });
        var res = await api("GET", "/api/prenotazioni/stima?" + qs.toString());
        el.textContent = formatEuro(res.importo);
    } catch (e) {
        el.textContent = "-";
    }
}

document.addEventListener("DOMContentLoaded", async function () {
    try {
        statoOspite = (await api("GET", "/api/state")).state;
        var fermate = raccogliFermate(statoOspite.linee);
        var opzFermate = [{ valore: "", testo: "Tutte" }].concat(fermate.map(function (f) { return { valore: f, testo: f }; }));
        popolaSelect(document.getElementById("filtro-partenza"), opzFermate);
        popolaSelect(document.getElementById("filtro-arrivo"), opzFermate);
        aggiornaCorse();
    } catch (err) {
        mostraMessaggio(err.message, "err");
    }

    ["filtro-partenza", "filtro-arrivo", "filtro-data"].forEach(function (id) {
        document.getElementById(id).addEventListener("change", aggiornaCorse);
    });
    document.getElementById("corsa-select").addEventListener("change", function () {
        postoScelto = null;
        document.getElementById("numero-posto").value = "";
        aggiornaTratte();
    });
    document.getElementById("tratta-select").addEventListener("change", aggiornaImporto);
    document.getElementById("numero-posto").addEventListener("change", function () {
        postoScelto = Number(this.value) || null;
        var c = statoOspite.corse.find(function (x) { return x.codice === document.getElementById("corsa-select").value; });
        disegnaPosti(c);
        aggiornaImporto();
    });

    document.getElementById("form-ospite").addEventListener("submit", async function (e) {
        e.preventDefault();
        var trattaVal = document.getElementById("tratta-select").value;
        if (!trattaVal) return;
        var parti = trattaVal.split("||");
        try {
            var res = await api("POST", "/api/prenotazioni", {
                guest: true,
                codiceCorsa: document.getElementById("corsa-select").value,
                partenza: parti[0],
                destinazione: parti[1],
                numeroPosto: Number(document.getElementById("numero-posto").value),
                modalita: "BIGLIETTO_SINGOLO"
            });
            statoOspite = res.state;
            postoScelto = null;
            mostraMessaggio(res.message, "ok");
            var p = res.prenotazione;
            var ric = document.getElementById("ricevuta");
            ric.className = "msg msg-ok";
            ric.textContent = "Biglietto emesso: " + p.codice + " | Corsa " + p.codiceCorsa + " | Posto " + p.numeroPosto + " | " + p.partenza + " -> " + p.destinazione + " | " + formatEuro(p.importoPagato);
            aggiornaCorse();
        } catch (err) {
            mostraMessaggio(err.message, "err");
        }
    });

    document.getElementById("form-annulla").addEventListener("submit", async function (e) {
        e.preventDefault();
        try {
            var res = await api("POST", "/api/prenotazioni/annulla", {
                codicePrenotazione: document.getElementById("codice-annulla").value
            });
            statoOspite = res.state;
            mostraMessaggio(res.message, "ok");
            aggiornaCorse();
        } catch (err) {
            mostraMessaggio(err.message, "err");
        }
    });
});

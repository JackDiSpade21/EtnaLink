"use strict";

var statoAut = null;

function autistaCorrente() {
    var cf = document.getElementById("aut-select").value;
    return statoAut.autisti.find(function (a) { return a.codiceFiscale === cf; }) || null;
}

function aggiornaOrarioFineCorsa() {
    var codCorsa = document.getElementById("fc-corsa").value;
    var c = statoAut.corse.find(function (x) { return x.codice === codCorsa; });
    if (c && c.dataOraArrivoPrevisto) {
        document.getElementById("fc-arrivo").value = c.dataOraArrivoPrevisto.slice(0, 16);
    } else {
        document.getElementById("fc-arrivo").value = domaniAlle("11:10", statoAut.today);
    }
}

function aggiornaPaginaAutista() {
    var aut = autistaCorrente();
    var tbCorse = document.getElementById("tbody-corse");
    var tbStr = document.getElementById("tbody-straordinari");
    var tbOrd = document.getElementById("tbody-ordinari");

    if (!aut) {
        tbCorse.replaceChildren();
        tbStr.replaceChildren();
        tbOrd.replaceChildren();
        return;
    }
    sessionStorage.setItem("etnalink_driver_cf", aut.codiceFiscale);

    var corse = statoAut.corse.filter(function (c) { return c.cfAutista === aut.codiceFiscale; });
    var opzCorse = corse.map(function (c) {
        return { valore: c.codice, testo: c.codice + " (" + c.codiceLinea + " - " + etichetta(c.stato) + ")" };
    });
    popolaSelect(document.getElementById("fc-corsa"), opzCorse);
    popolaSelect(document.getElementById("var-corsa"), opzCorse);
    aggiornaOrarioFineCorsa();

    if (corse.length === 0) {
        var trV = document.createElement("tr");
        var td = creaCella("Nessuna corsa assegnata.");
        td.colSpan = 8;
        trV.appendChild(td);
        tbCorse.replaceChildren(trV);
    } else {
        tbCorse.replaceChildren.apply(tbCorse, corse.map(function (c) {
            var tr = document.createElement("tr");
            tr.appendChild(creaCella(c.codice));
            tr.appendChild(creaCella(c.codiceLinea));
            tr.appendChild(creaCella(etichetta(c.tipologia)));
            tr.appendChild(creaCella(formatDataOra(c.dataOraPartenza)));
            tr.appendChild(creaCella(formatDataOra(c.dataOraArrivoPrevisto)));
            tr.appendChild(creaCella(c.targaAutobus));
            tr.appendChild(creaCella(etichetta(c.stato)));
            tr.appendChild(creaCella(c.minutiRitardo + " min"));
            return tr;
        }));
    }

    var straord = aut.fasceDisponibilita.filter(function (f) { return f.tipo === "STRAORDINARIO"; });
    if (straord.length === 0) {
        var trS = document.createElement("tr");
        var tdS = creaCella("Nessuna fascia straordinaria.");
        tdS.colSpan = 4;
        trS.appendChild(tdS);
        tbStr.replaceChildren(trS);
    } else {
        tbStr.replaceChildren.apply(tbStr, straord.map(function (f) {
            var tr = document.createElement("tr");
            tr.appendChild(creaCella(formatData(f.data)));
            tr.appendChild(creaCella(f.oraInizio));
            tr.appendChild(creaCella(f.oraFine));
            var tdAz = document.createElement("td");
            tdAz.appendChild(creaBottone("Rimuovi", "btn btn-rosso btn-piccolo", async function () {
                try {
                    var res = await api("POST", "/api/autista/straordinario/rimuovi", {
                        cfAutista: aut.codiceFiscale,
                        data: f.data,
                        oraInizio: f.oraInizio,
                        oraFine: f.oraFine
                    });
                    statoAut = res.state;
                    mostraMessaggio(res.message, "ok");
                    aggiornaPaginaAutista();
                } catch (err) {
                    mostraMessaggio(err.message, "err");
                }
            }));
            tr.appendChild(tdAz);
            return tr;
        }));
    }

    var ordinari = aut.fasceDisponibilita.filter(function (f) { return f.tipo === "TURNO_ORDINARIO"; });
    tbOrd.replaceChildren.apply(tbOrd, ordinari.map(function (f) {
        var tr = document.createElement("tr");
        tr.appendChild(creaCella(formatData(f.data)));
        tr.appendChild(creaCella(f.oraInizio));
        tr.appendChild(creaCella(f.oraFine));
        return tr;
    }));
}

document.addEventListener("DOMContentLoaded", async function () {
    try {
        statoAut = (await api("GET", "/api/state")).state;
        var salvato = sessionStorage.getItem("etnalink_driver_cf");
        popolaSelect(document.getElementById("aut-select"), statoAut.autisti.map(function (a) {
            return { valore: a.codiceFiscale, testo: a.nome + " " + a.cognome + " (" + a.codiceFiscale + ")" };
        }), salvato);
        document.getElementById("str-data").value = giornoPiu(3, statoAut.today);
        aggiornaPaginaAutista();
    } catch (err) {
        mostraMessaggio(err.message, "err");
    }

    document.getElementById("aut-select").addEventListener("change", aggiornaPaginaAutista);
    document.getElementById("fc-corsa").addEventListener("change", aggiornaOrarioFineCorsa);

    document.getElementById("btn-carica-cf").addEventListener("click", function () {
        var cf = document.getElementById("aut-cf-manuale").value.trim().toUpperCase();
        var esiste = statoAut.autisti.some(function (a) { return a.codiceFiscale === cf; });
        if (!esiste) {
            mostraMessaggio("Autista non trovato: " + cf, "err");
            return;
        }
        document.getElementById("aut-select").value = cf;
        mostraMessaggio("Autista selezionato: " + cf, "ok");
        aggiornaPaginaAutista();
    });

    document.getElementById("form-fine-corsa").addEventListener("submit", async function (e) {
        e.preventDefault();
        var aut = autistaCorrente();
        if (!aut) return;
        try {
            var res = await api("POST", "/api/bordo/fine-corsa", {
                codiceCorsa: document.getElementById("fc-corsa").value,
                cfAutista: aut.codiceFiscale,
                orarioArrivoEffettivo: document.getElementById("fc-arrivo").value
            });
            statoAut = res.state;
            mostraMessaggio(res.message, "ok");
            aggiornaPaginaAutista();
        } catch (err) {
            mostraMessaggio(err.message, "err");
        }
    });

    document.getElementById("form-variazione").addEventListener("submit", async function (e) {
        e.preventDefault();
        var aut = autistaCorrente();
        if (!aut) return;
        try {
            var res = await api("POST", "/api/bordo/variazione", {
                codiceCorsa: document.getElementById("var-corsa").value,
                cfAutista: aut.codiceFiscale,
                tipoVariazione: document.getElementById("var-tipo").value,
                descrizione: document.getElementById("var-desc").value
            });
            statoAut = res.state;
            mostraMessaggio(res.message, "ok");
            aggiornaPaginaAutista();
        } catch (err) {
            mostraMessaggio(err.message, "err");
        }
    });

    document.getElementById("form-straordinario").addEventListener("submit", async function (e) {
        e.preventDefault();
        var aut = autistaCorrente();
        if (!aut) return;
        try {
            var res = await api("POST", "/api/autista/straordinario", {
                cfAutista: aut.codiceFiscale,
                data: document.getElementById("str-data").value,
                oraInizio: document.getElementById("str-inizio").value,
                oraFine: document.getElementById("str-fine").value
            });
            statoAut = res.state;
            mostraMessaggio(res.message, "ok");
            aggiornaPaginaAutista();
        } catch (err) {
            mostraMessaggio(err.message, "err");
        }
    });
});

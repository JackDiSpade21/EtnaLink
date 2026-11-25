"use strict";

var statoCorse = null;
var codiceCorsaModifica = null;
var codicePolModifica = null;

function resetFormCorsa() {
    codiceCorsaModifica = null;
    document.getElementById("titolo-corsa").textContent = "Programma Nuova Corsa";
    document.getElementById("crs-linea").disabled = false;
    document.getElementById("crs-tipo").disabled = false;
    document.getElementById("crs-cadenza").disabled = false;
    document.getElementById("crs-termine").disabled = false;
    document.getElementById("crs-partenza").value = domaniAlle("11:30", statoCorse.today);
    document.getElementById("crs-arrivo").value = domaniAlle("12:45", statoCorse.today);
    document.getElementById("crs-termine").value = domaniAlle("11:00", statoCorse.today);
    document.getElementById("btn-salva-corsa").textContent = "PROGRAMMA CORSA";
    document.getElementById("btn-annulla-corsa").hidden = true;
}

function resetFormPolitica() {
    codicePolModifica = null;
    document.getElementById("titolo-politica").textContent = "Nuova Politica di Abbonamento";
    document.getElementById("pol-linea").disabled = false;
    document.getElementById("btn-salva-pol").textContent = "CREA POLITICA";
    document.getElementById("btn-annulla-pol").hidden = true;
}

function aggiornaTabelle() {
    var lineeAttive = statoCorse.linee.filter(function (l) { return l.stato === "ATTIVA"; });
    popolaSelect(document.getElementById("crs-linea"), lineeAttive.map(function (l) {
        return { valore: l.codice, testo: l.codice + " - " + l.nome };
    }));
    popolaSelect(document.getElementById("pol-linea"), statoCorse.linee.map(function (l) {
        return { valore: l.codice, testo: l.codice + " - " + l.nome };
    }));
    popolaSelect(document.getElementById("crs-bus"), statoCorse.autobus.map(function (b) {
        return { valore: b.targa, testo: b.targa + " (" + etichetta(b.tipologia) + ", " + b.capienza + " posti)" };
    }));
    popolaSelect(document.getElementById("crs-autista"), statoCorse.autisti.map(function (a) {
        return { valore: a.codiceFiscale, testo: a.nome + " " + a.cognome + " (" + a.codiceFiscale + ")" };
    }));

    var tbCorse = document.getElementById("tbody-corse");
    tbCorse.replaceChildren.apply(tbCorse, statoCorse.corse.map(function (c) {
        var tr = document.createElement("tr");
        tr.appendChild(creaCella(c.codice));
        tr.appendChild(creaCella(c.codiceLinea));
        tr.appendChild(creaCella(etichetta(c.tipologia)));
        tr.appendChild(creaCella(formatDataOra(c.dataOraPartenza)));
        tr.appendChild(creaCella(formatDataOra(c.dataOraArrivoPrevisto)));
        tr.appendChild(creaCella(c.targaAutobus));
        tr.appendChild(creaCella(c.nomeAutista));
        tr.appendChild(creaCella(etichetta(c.stato)));

        var tdAz = document.createElement("td");
        var wrap = document.createElement("div");
        wrap.className = "azioni";
        wrap.style.marginTop = "0";
        if (c.stato === "PROGRAMMATA") {
            wrap.appendChild(creaBottone("Modifica", "btn btn-chiaro btn-piccolo", function () {
                codiceCorsaModifica = c.codice;
                document.getElementById("titolo-corsa").textContent = "Modifica Corsa " + c.codice;
                document.getElementById("crs-linea").value = c.codiceLinea;
                document.getElementById("crs-linea").disabled = true;
                document.getElementById("crs-tipo").value = c.tipologia;
                document.getElementById("crs-tipo").disabled = true;
                document.getElementById("crs-cadenza").value = c.cadenza;
                document.getElementById("crs-cadenza").disabled = true;
                document.getElementById("crs-partenza").value = (c.dataOraPartenza || "").slice(0, 16);
                document.getElementById("crs-arrivo").value = (c.dataOraArrivoPrevisto || "").slice(0, 16);
                document.getElementById("crs-termine").value = (c.terminePrenotazione || "").slice(0, 16);
                document.getElementById("crs-termine").disabled = true;
                document.getElementById("crs-bus").value = c.targaAutobus;
                document.getElementById("crs-autista").value = c.cfAutista;
                document.getElementById("btn-salva-corsa").textContent = "SALVA MODIFICA";
                document.getElementById("btn-annulla-corsa").hidden = false;
            }));
        }
        if (c.stato === "PROGRAMMATA" || c.stato === "MODIFICATA") {
            wrap.appendChild(creaBottone("Sopprimi", "btn btn-rosso btn-piccolo", async function () {
                var mot = window.prompt("Motivazione soppressione per " + c.codice + ":", "Soppressione operativa");
                if (mot === null) return;
                try {
                    var res = await api("POST", "/api/admin/corse/sopprimi", { codiceCorsa: c.codice, motivazione: mot });
                    statoCorse = res.state;
                    mostraMessaggio(res.message, "ok");
                    aggiornaTabelle();
                } catch (err) {
                    mostraMessaggio(err.message, "err");
                }
            }));
        }
        tdAz.appendChild(wrap);
        tr.appendChild(tdAz);
        return tr;
    }));

    var tbPol = document.getElementById("tbody-politiche");
    tbPol.replaceChildren.apply(tbPol, statoCorse.politiche.map(function (p) {
        var tr = document.createElement("tr");
        tr.appendChild(creaCella(p.codice));
        tr.appendChild(creaCella(p.codiceLinea));
        tr.appendChild(creaCella(etichetta(p.durata)));
        tr.appendChild(creaCella(formatEuro(p.prezzoListino)));
        tr.appendChild(creaCella(p.includePostiPremium ? "Sì" : "No"));
        tr.appendChild(creaCella(p.maxCorseGiornaliere > 0 ? p.maxCorseGiornaliere : "Illimitate"));
        tr.appendChild(creaCella(p.minutiAttesa > 0 ? p.minutiAttesa + " min" : "-"));

        var tdAz = document.createElement("td");
        var wrap = document.createElement("div");
        wrap.className = "azioni";
        wrap.style.marginTop = "0";
        wrap.appendChild(creaBottone("Modifica", "btn btn-chiaro btn-piccolo", function () {
            codicePolModifica = p.codice;
            document.getElementById("titolo-politica").textContent = "Modifica Politica " + p.codice;
            document.getElementById("pol-linea").value = p.codiceLinea;
            document.getElementById("pol-linea").disabled = true;
            document.getElementById("pol-durata").value = p.durata;
            document.getElementById("pol-prezzo").value = p.prezzoListino;
            document.getElementById("pol-max").value = p.maxCorseGiornaliere;
            document.getElementById("pol-attesa").value = p.minutiAttesa;
            document.getElementById("pol-premium").checked = Boolean(p.includePostiPremium);
            document.getElementById("btn-salva-pol").textContent = "SALVA POLITICA";
            document.getElementById("btn-annulla-pol").hidden = false;
        }));
        wrap.appendChild(creaBottone("Elimina", "btn btn-rosso btn-piccolo", async function () {
            try {
                var res = await api("POST", "/api/admin/politiche/elimina", { codicePolitica: p.codice });
                statoCorse = res.state;
                mostraMessaggio(res.message, "ok");
                aggiornaTabelle();
            } catch (err) {
                mostraMessaggio(err.message, "err");
            }
        }));
        tdAz.appendChild(wrap);
        tr.appendChild(tdAz);
        return tr;
    }));
}

document.addEventListener("DOMContentLoaded", async function () {
    try {
        statoCorse = await caricaStato("AMMINISTRATORE");
        if (!statoCorse) return;
        aggiornaTabelle();
        resetFormCorsa();
        resetFormPolitica();
    } catch (err) {
        mostraMessaggio(err.message, "err");
    }

    document.getElementById("btn-annulla-corsa").addEventListener("click", resetFormCorsa);
    document.getElementById("btn-annulla-pol").addEventListener("click", resetFormPolitica);

    document.getElementById("form-corsa").addEventListener("submit", async function (e) {
        e.preventDefault();
        try {
            var res;
            if (codiceCorsaModifica) {
                res = await api("POST", "/api/admin/corse/modifica", {
                    codiceCorsa: codiceCorsaModifica,
                    dataOraPartenza: document.getElementById("crs-partenza").value,
                    dataOraArrivoPrevisto: document.getElementById("crs-arrivo").value,
                    targaAutobus: document.getElementById("crs-bus").value,
                    cfAutista: document.getElementById("crs-autista").value
                });
            } else {
                res = await api("POST", "/api/admin/corse", {
                    codiceLinea: document.getElementById("crs-linea").value,
                    tipologia: document.getElementById("crs-tipo").value,
                    cadenza: document.getElementById("crs-cadenza").value,
                    dataOraPartenza: document.getElementById("crs-partenza").value,
                    dataOraArrivoPrevisto: document.getElementById("crs-arrivo").value,
                    terminePrenotazione: document.getElementById("crs-termine").value,
                    targaAutobus: document.getElementById("crs-bus").value,
                    cfAutista: document.getElementById("crs-autista").value
                });
            }
            statoCorse = res.state;
            mostraMessaggio(res.message, "ok");
            aggiornaTabelle();
            resetFormCorsa();
        } catch (err) {
            mostraMessaggio(err.message, "err");
        }
    });

    document.getElementById("form-politica").addEventListener("submit", async function (e) {
        e.preventDefault();
        var dati = {
            codiceLinea: document.getElementById("pol-linea").value,
            durata: document.getElementById("pol-durata").value,
            prezzoListino: Number(document.getElementById("pol-prezzo").value),
            maxCorseGiornaliere: Number(document.getElementById("pol-max").value),
            minutiAttesa: Number(document.getElementById("pol-attesa").value),
            includePostiPremium: document.getElementById("pol-premium").checked
        };
        try {
            var res;
            if (codicePolModifica) {
                dati.codicePolitica = codicePolModifica;
                res = await api("POST", "/api/admin/politiche/modifica", dati);
            } else {
                res = await api("POST", "/api/admin/politiche", dati);
            }
            statoCorse = res.state;
            mostraMessaggio(res.message, "ok");
            aggiornaTabelle();
            resetFormPolitica();
        } catch (err) {
            mostraMessaggio(err.message, "err");
        }
    });
});

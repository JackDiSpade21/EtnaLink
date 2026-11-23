"use strict";

var statoPrenota = null;
var postoScelto = null;

function raccogliFermate(linee, tipo) {
    var set = new Set();
    linee.forEach(function (l) {
        if (l.stato !== "ATTIVA") return;
        if (tipo && l.tipologia !== tipo) return;
        l.tratte.forEach(function (t) {
            set.add(t.partenza);
            set.add(t.destinazione);
        });
    });
    return Array.from(set);
}

function aggiornaFermate() {
    var tipo = document.getElementById("filtro-tipo").value;
    var fermate = raccogliFermate(statoPrenota.linee, tipo);
    var opz = [{ valore: "", testo: "Tutte" }].concat(fermate.map(function (f) { return { valore: f, testo: f }; }));
    popolaSelect(document.getElementById("filtro-partenza"), opz);
    popolaSelect(document.getElementById("filtro-arrivo"), opz);

    var titolo = document.getElementById("titolo-acquisto");
    if (tipo === "URBANA") titolo.textContent = "Acquista Urbano";
    else if (tipo === "EXTRAURBANA") titolo.textContent = "Acquista Extraurbano";
    else titolo.textContent = "Acquista Biglietto o Prenota Corsa";
}

function corseFiltrate() {
    var tipo = document.getElementById("filtro-tipo").value;
    var part = document.getElementById("filtro-partenza").value;
    var arr = document.getElementById("filtro-arrivo").value;
    var data = document.getElementById("filtro-data").value;

    return statoPrenota.corse.filter(function (c) {
        if (c.stato !== "PROGRAMMATA") return false;
        if (tipo && c.tipologiaLinea !== tipo) return false;
        if (data && String(c.dataOraPartenza || "").slice(0, 10) !== data) return false;
        if (part || arr) {
            var linea = statoPrenota.linee.find(function (l) { return l.codice === c.codiceLinea; });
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
    var corsa = statoPrenota.corse.find(function (c) { return c.codice === codCorsa; });
    var trattaSel = document.getElementById("tratta-select");
    if (!corsa) {
        popolaSelect(trattaSel, []);
        disegnaPosti(null);
        return;
    }
    var linea = statoPrenota.linee.find(function (l) { return l.codice === corsa.codiceLinea; });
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

function modalitaScelta() {
    var r = document.querySelector("input[name='modalita']:checked");
    return r ? r.value : "BIGLIETTO_SINGOLO";
}

async function aggiornaImporto() {
    var valEl = document.getElementById("importo-valore");
    var noteEl = document.getElementById("nota-sconto");
    var codCorsa = document.getElementById("corsa-select").value;
    var trattaVal = document.getElementById("tratta-select").value;
    if (!codCorsa || !trattaVal) {
        valEl.textContent = "-";
        noteEl.textContent = "";
        return;
    }
    var parti = trattaVal.split("||");
    try {
        var qs = new URLSearchParams({
            guest: "false",
            codiceCorsa: codCorsa,
            partenza: parti[0],
            destinazione: parti[1],
            numeroPosto: document.getElementById("numero-posto").value || "0",
            modalita: modalitaScelta(),
            codiceAbbonamento: document.getElementById("codice-abbonamento").value
        });
        var res = await api("GET", "/api/prenotazioni/stima?" + qs.toString());
        valEl.textContent = formatEuro(res.importo);
        noteEl.textContent = res.scontoPercentuale > 0 ? ("Agevolazione applicata: -" + res.scontoPercentuale + "%") : "";
    } catch (e) {
        valEl.textContent = "-";
        noteEl.textContent = "";
    }
}

document.addEventListener("DOMContentLoaded", async function () {
    try {
        statoPrenota = await caricaStato("VIAGGIATORE");
        if (!statoPrenota) return;

        var params = new URLSearchParams(window.location.search);
        var tipoParam = params.get("tipo");
        if (tipoParam === "URBANA" || tipoParam === "EXTRAURBANA") {
            document.getElementById("filtro-tipo").value = tipoParam;
        }

        if (statoPrenota.currentUser.abbonamentoAttivo) {
            document.getElementById("codice-abbonamento").value = statoPrenota.currentUser.abbonamentoAttivo.codice;
        }

        aggiornaFermate();
        aggiornaCorse();
    } catch (err) {
        mostraMessaggio(err.message, "err");
    }

    document.getElementById("filtro-tipo").addEventListener("change", function () {
        aggiornaFermate();
        aggiornaCorse();
    });
    ["filtro-partenza", "filtro-arrivo", "filtro-data"].forEach(function (id) {
        document.getElementById(id).addEventListener("change", aggiornaCorse);
    });

    document.querySelectorAll("input[name='modalita']").forEach(function (radio) {
        radio.addEventListener("change", function () {
            var isAbb = modalitaScelta() === "ABBONAMENTO";
            document.getElementById("box-codice-abb").hidden = !isAbb;
            document.getElementById("btn-conferma").textContent = isAbb ? "Conferma prenotazione" : "Acquista biglietto";
            aggiornaImporto();
        });
    });

    document.getElementById("corsa-select").addEventListener("change", function () {
        postoScelto = null;
        document.getElementById("numero-posto").value = "";
        aggiornaTratte();
    });
    document.getElementById("tratta-select").addEventListener("change", aggiornaImporto);
    document.getElementById("codice-abbonamento").addEventListener("change", aggiornaImporto);
    document.getElementById("numero-posto").addEventListener("change", function () {
        postoScelto = Number(this.value) || null;
        var c = statoPrenota.corse.find(function (x) { return x.codice === document.getElementById("corsa-select").value; });
        disegnaPosti(c);
        aggiornaImporto();
    });

    document.getElementById("form-prenota").addEventListener("submit", async function (e) {
        e.preventDefault();
        var trattaVal = document.getElementById("tratta-select").value;
        if (!trattaVal) return;
        var parti = trattaVal.split("||");
        try {
            var res = await api("POST", "/api/prenotazioni", {
                guest: false,
                codiceCorsa: document.getElementById("corsa-select").value,
                partenza: parti[0],
                destinazione: parti[1],
                numeroPosto: Number(document.getElementById("numero-posto").value),
                modalita: modalitaScelta(),
                codiceAbbonamento: document.getElementById("codice-abbonamento").value
            });
            statoPrenota = res.state;
            postoScelto = null;
            mostraMessaggio(res.message, "ok");
            aggiornaCorse();
        } catch (err) {
            mostraMessaggio(err.message, "err");
        }
    });
});

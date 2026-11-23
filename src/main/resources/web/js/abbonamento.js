"use strict";

var statoAbb = null;

function aggiornaAbbonamentoAttivo() {
    var u = statoAbb.currentUser;
    var info = document.getElementById("info-abb");
    var btn = document.getElementById("btn-rinnova");
    if (u.abbonamentoAttivo) {
        var a = u.abbonamentoAttivo;
        info.textContent = a.codice + " — " + (a.nomeLinea || a.codiceLinea) + " (" + etichetta(a.durata) + "), valido fino al " + formatData(a.dataScadenza) + " (pagato " + formatEuro(a.prezzoPagato) + ")";
        btn.hidden = false;
    } else {
        info.textContent = "Nessun abbonamento attivo sul profilo.";
        btn.hidden = true;
    }
}

async function aggiornaStimaPolitica() {
    var codPol = document.getElementById("abb-politica").value;
    var detEl = document.getElementById("dettagli-politica");
    var impEl = document.getElementById("abb-importo");
    var scEl = document.getElementById("abb-sconto");
    var p = statoAbb.politiche.find(function (x) { return x.codice === codPol; });
    if (!p) {
        detEl.textContent = "Nessuna politica configurata per questa linea.";
        impEl.textContent = "-";
        scEl.textContent = "";
        return;
    }
    detEl.textContent = "Posti Premium: " + (p.includePostiPremium ? "Inclusi" : "Esclusi (con supplemento)") +
        " | Max corse/giorno: " + (p.maxCorseGiornaliere > 0 ? p.maxCorseGiornaliere : "Illimitate") +
        (p.minutiAttesa > 0 ? " | Attesa tra corse: " + p.minutiAttesa + " min" : "");

    try {
        var stima = await api("GET", "/api/abbonamenti/stima?codicePolitica=" + encodeURIComponent(codPol));
        impEl.textContent = formatEuro(stima.prezzoFinale);
        scEl.textContent = stima.scontoPercentuale > 0
            ? ("Listino " + formatEuro(stima.prezzoListino) + " · Sconto applicato: -" + stima.scontoPercentuale + "%")
            : "";
    } catch (e) {
        impEl.textContent = formatEuro(p.prezzoListino);
        scEl.textContent = "";
    }
}

function aggiornaPolitichePerLinea() {
    var codLinea = document.getElementById("abb-linea").value;
    var filtrate = statoAbb.politiche.filter(function (p) { return p.codiceLinea === codLinea; });
    popolaSelect(document.getElementById("abb-politica"), filtrate.map(function (p) {
        return { valore: p.codice, testo: etichetta(p.durata) + " — Listino " + formatEuro(p.prezzoListino) };
    }));
    aggiornaStimaPolitica();
}

document.addEventListener("DOMContentLoaded", async function () {
    try {
        statoAbb = await caricaStato("VIAGGIATORE");
        if (!statoAbb) return;
        aggiornaAbbonamentoAttivo();

        var lineeAttive = statoAbb.linee.filter(function (l) { return l.stato === "ATTIVA"; });
        popolaSelect(document.getElementById("abb-linea"), lineeAttive.map(function (l) {
            return { valore: l.codice, testo: l.nome + " (" + etichetta(l.tipologia) + ")" };
        }));
        aggiornaPolitichePerLinea();
    } catch (err) {
        mostraMessaggio(err.message, "err");
    }

    document.getElementById("abb-linea").addEventListener("change", aggiornaPolitichePerLinea);
    document.getElementById("abb-politica").addEventListener("change", aggiornaStimaPolitica);

    document.getElementById("btn-rinnova").addEventListener("click", async function () {
        var abb = statoAbb.currentUser.abbonamentoAttivo;
        if (!abb) return;
        try {
            var res = await api("POST", "/api/abbonamenti/rinnova", { codiceAbbonamento: abb.codice });
            statoAbb = res.state;
            mostraMessaggio(res.message, "ok");
            aggiornaAbbonamentoAttivo();
        } catch (err) {
            mostraMessaggio(err.message, "err");
        }
    });

    document.getElementById("form-abbonamento").addEventListener("submit", async function (e) {
        e.preventDefault();
        try {
            var res = await api("POST", "/api/abbonamenti/sottoscrivi", {
                codiceLinea: document.getElementById("abb-linea").value,
                codicePolitica: document.getElementById("abb-politica").value
            });
            statoAbb = res.state;
            mostraMessaggio(res.message, "ok");
            aggiornaAbbonamentoAttivo();
        } catch (err) {
            mostraMessaggio(err.message, "err");
        }
    });
});

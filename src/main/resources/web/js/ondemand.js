"use strict";

var statoOnd = null;

function aggiornaTratteCheckbox() {
    var codLinea = document.getElementById("ond-linea").value;
    var linea = statoOnd.linee.find(function (l) { return l.codice === codLinea; });
    var box = document.getElementById("lista-tratte");
    var nodi = [];
    if (linea) {
        linea.tratte.forEach(function (t) {
            var lbl = document.createElement("label");
            var chk = document.createElement("input");
            chk.type = "checkbox";
            chk.className = "chk-tratta";
            chk.value = t.partenza + "->" + t.destinazione;
            chk.checked = true;
            lbl.appendChild(chk);
            lbl.appendChild(document.createTextNode(t.partenza + " -> " + t.destinazione));
            nodi.push(lbl);
        });
    }
    box.replaceChildren.apply(box, nodi);
}

function aggiornaTabella() {
    var email = statoOnd.currentUser.email;
    var mie = (statoOnd.richiesteOnDemand || []).filter(function (r) { return r.viaggiatoreEmail === email; });
    var tbody = document.getElementById("tbody-ondemand");
    if (mie.length === 0) {
        var trV = document.createElement("tr");
        var td = creaCella("Nessuna richiesta inviata.");
        td.colSpan = 8;
        trV.appendChild(td);
        tbody.replaceChildren(trV);
        return;
    }
    var righe = mie.map(function (r) {
        var tr = document.createElement("tr");
        tr.appendChild(creaCella(r.codice));
        tr.appendChild(creaCella(r.codiceLinea + " (" + (r.tratte || []).join(", ") + ")"));
        tr.appendChild(creaCella(etichetta(r.tipologiaMezzo)));
        tr.appendChild(creaCella(r.numeroPartecipanti));
        tr.appendChild(creaCella(formatDataOra(r.dataOraPartenza) + " - " + formatDataOra(r.dataOraArrivo)));
        tr.appendChild(creaCella(r.nomeAutistaAssegnato || "-"));
        tr.appendChild(creaCella(etichetta(r.stato)));
        tr.appendChild(creaCella(r.motivazioneRifiuto || "-"));
        return tr;
    });
    tbody.replaceChildren.apply(tbody, righe);
}

document.addEventListener("DOMContentLoaded", async function () {
    try {
        statoOnd = await caricaStato("VIAGGIATORE");
        if (!statoOnd) return;

        var lineeAttive = statoOnd.linee.filter(function (l) { return l.stato === "ATTIVA"; });
        popolaSelect(document.getElementById("ond-linea"), lineeAttive.map(function (l) {
            return { valore: l.codice, testo: l.codice + " - " + l.nome };
        }));

        document.getElementById("ond-partenza").value = domaniAlle("15:00", statoOnd.today);
        document.getElementById("ond-arrivo").value = domaniAlle("17:00", statoOnd.today);
        aggiornaTratteCheckbox();
        aggiornaTabella();
    } catch (err) {
        mostraMessaggio(err.message, "err");
    }

    document.getElementById("ond-linea").addEventListener("change", aggiornaTratteCheckbox);
    document.getElementById("ond-tipo").addEventListener("change", function () {
        var ord = this.value === "true";
        document.getElementById("box-tratte-ord").hidden = !ord;
        document.getElementById("box-tratte-spec").hidden = ord;
    });

    document.getElementById("form-ondemand").addEventListener("submit", async function (e) {
        e.preventDefault();
        var tratteOrdinarie = document.getElementById("ond-tipo").value === "true";
        var tratteSelezionate = Array.from(document.querySelectorAll(".chk-tratta:checked")).map(function (c) { return c.value; });
        try {
            var res = await api("POST", "/api/ondemand", {
                codiceLinea: document.getElementById("ond-linea").value,
                tipologiaMezzo: document.getElementById("ond-mezzo").value,
                numeroPartecipanti: Number(document.getElementById("ond-partecipanti").value),
                dataOraPartenza: document.getElementById("ond-partenza").value,
                dataOraArrivo: document.getElementById("ond-arrivo").value,
                tratteOrdinarie: tratteOrdinarie,
                tratteSelezionate: tratteSelezionate,
                partenzaSpeciale: document.getElementById("spec-partenza").value,
                destinazioneSpeciale: document.getElementById("spec-destinazione").value,
                chilometriSpeciali: Number(document.getElementById("spec-km").value || 25)
            });
            statoOnd = res.state;
            mostraMessaggio(res.message, "ok");
            aggiornaTabella();
        } catch (err) {
            mostraMessaggio(err.message, "err");
        }
    });
});

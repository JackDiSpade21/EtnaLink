"use strict";

var statoIsp = null;
var postoSelezionato = null;

function classeStatoPosto(statoPosto) {
    if (statoPosto === "VALIDA") return "posto-valido";
    if (statoPosto === "CONVALIDATA") return "posto-convalidato";
    if (statoPosto === "INDENNIZZATA") return "posto-indennizzato";
    if (statoPosto === "ANNULLATA") return "posto-annullato";
    return "posto-libero";
}

function selezionaTitolo(codicePrenotazione, numeroPosto) {
    postoSelezionato = numeroPosto;
    document.getElementById("val-pren").value = codicePrenotazione || "";
    document.getElementById("val-posto").value = numeroPosto || "";
    aggiornaVistaCorsa();
}

function aggiornaVistaCorsa() {
    var codCorsa = document.getElementById("isp-corsa").value;
    var corsa = statoIsp.corse.find(function (c) { return c.codice === codCorsa; });
    document.getElementById("val-corsa").value = corsa ? corsa.codice : "";

    var griglia = document.getElementById("griglia-posti");
    var tbody = document.getElementById("tbody-prenotazioni");
    if (!corsa) {
        griglia.replaceChildren();
        tbody.replaceChildren();
        return;
    }

    var nodi = corsa.mappaPostiStato.map(function (p) {
        var btn = document.createElement("button");
        btn.type = "button";
        btn.className = "posto " + classeStatoPosto(p.statoPosto);
        if (postoSelezionato === p.numero) {
            btn.classList.add("posto-focus");
        }
        var riga1 = document.createElement("div");
        var strong = document.createElement("strong");
        strong.textContent = "Posto " + p.numero;
        riga1.appendChild(strong);

        var riga2 = document.createElement("div");
        riga2.textContent = etichetta(p.statoPosto);

        var riga3 = document.createElement("div");
        riga3.textContent = p.codicePrenotazione ? (p.codicePrenotazione + " - " + (p.viaggiatoreNome || "Ospite")) : "-";

        btn.appendChild(riga1);
        btn.appendChild(riga2);
        btn.appendChild(riga3);

        if (p.codicePrenotazione) {
            btn.addEventListener("click", function () {
                selezionaTitolo(p.codicePrenotazione, p.numero);
            });
        } else {
            btn.disabled = true;
        }
        return btn;
    });
    griglia.replaceChildren.apply(griglia, nodi);

    if (!corsa.prenotazioni || corsa.prenotazioni.length === 0) {
        var trV = document.createElement("tr");
        var td = creaCella("Nessuna prenotazione per questa corsa.");
        td.colSpan = 8;
        trV.appendChild(td);
        tbody.replaceChildren(trV);
        return;
    }

    var righe = corsa.prenotazioni.map(function (pr) {
        var tr = document.createElement("tr");
        tr.appendChild(creaCella(pr.codice));
        tr.appendChild(creaCella(pr.viaggiatore));
        tr.appendChild(creaCella(pr.numeroPosto + " (" + etichetta(pr.tipologiaPosto) + ")"));
        tr.appendChild(creaCella(pr.partenza + " -> " + pr.destinazione));
        tr.appendChild(creaCella(etichetta(pr.modalita)));
        tr.appendChild(creaCella((pr.agevolazioni || []).length > 0 ? pr.agevolazioni.join(", ") : "-"));
        tr.appendChild(creaCella(etichetta(pr.stato)));

        var tdAz = document.createElement("td");
        tdAz.appendChild(creaBottone("Seleziona", "btn btn-chiaro btn-piccolo", function () {
            selezionaTitolo(pr.codice, pr.numeroPosto);
        }));
        tr.appendChild(tdAz);
        return tr;
    });
    tbody.replaceChildren.apply(tbody, righe);
}

document.addEventListener("DOMContentLoaded", async function () {
    try {
        statoIsp = await caricaStato("ISPETTORE");
        if (!statoIsp) return;

        popolaSelect(document.getElementById("isp-corsa"), statoIsp.corse.map(function (c) {
            return {
                valore: c.codice,
                testo: c.codice + " | " + c.codiceLinea + " | Bus " + c.targaAutobus + " (" + etichetta(c.stato) + ")"
            };
        }));
        aggiornaVistaCorsa();
    } catch (err) {
        mostraMessaggio(err.message, "err");
    }

    document.getElementById("isp-corsa").addEventListener("change", function () {
        postoSelezionato = null;
        document.getElementById("val-pren").value = "";
        document.getElementById("val-posto").value = "";
        aggiornaVistaCorsa();
    });

    document.getElementById("form-convalida").addEventListener("submit", async function (e) {
        e.preventDefault();
        try {
            var res = await api("POST", "/api/bordo/convalida", {
                codiceCorsa: document.getElementById("val-corsa").value,
                codicePrenotazione: document.getElementById("val-pren").value,
                postoOccupato: Number(document.getElementById("val-posto").value),
                requisitiVerificati: document.getElementById("val-requisiti").checked
            });
            statoIsp = res.state;
            mostraMessaggio(res.message, "ok");
            aggiornaVistaCorsa();
        } catch (err) {
            mostraMessaggio(err.message, "err");
        }
    });
});

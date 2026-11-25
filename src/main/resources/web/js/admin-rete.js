"use strict";

var statoRete = null;

function aggiornaVista() {
    var linee = statoRete.linee || [];

    var tbody = document.getElementById("tbody-linee");
    tbody.replaceChildren.apply(tbody, linee.map(function (l) {
        var tr = document.createElement("tr");
        tr.appendChild(creaCella(l.codice));
        tr.appendChild(creaCella(l.nome));
        tr.appendChild(creaCella(etichetta(l.tipologia)));
        tr.appendChild(creaCella(etichetta(l.stato)));

        var tratteDesc = (l.tratte || []).length === 0
            ? "Nessuna tratta"
            : l.tratte.map(function (t) {
                return t.partenza + " -> " + t.destinazione + " (" + t.chilometri + " km, base " + formatEuro(t.prezzoBase) + ")";
            }).join(" | ");
        tr.appendChild(creaCella(tratteDesc));

        var tdAz = document.createElement("td");
        if (l.stato === "BOZZA") {
            tdAz.appendChild(creaBottone("Attiva", "btn btn-piccolo", async function () {
                try {
                    var res = await api("POST", "/api/admin/linee/attiva", { codiceLinea: l.codice });
                    statoRete = res.state;
                    mostraMessaggio(res.message, "ok");
                    aggiornaVista();
                } catch (err) {
                    mostraMessaggio(err.message, "err");
                }
            }));
        } else {
            tdAz.textContent = "Immutabile";
        }
        tr.appendChild(tdAz);
        return tr;
    }));

    popolaSelect(document.getElementById("tr-linea"), linee.map(function (l) {
        return { valore: l.codice, testo: l.codice + " - " + l.nome + " (" + etichetta(l.stato) + ")" };
    }));
    popolaSelect(document.getElementById("avv-linea"), linee.map(function (l) {
        return { valore: l.codice, testo: l.codice + " - " + l.nome + " (" + etichetta(l.stato) + ")" };
    }));

    var righeAvv = [];
    linee.forEach(function (l) {
        (l.avvisiAmministrativi || []).forEach(function (a) {
            var tr = document.createElement("tr");
            tr.appendChild(creaCella(l.codice));
            tr.appendChild(creaCella(formatDataOra(a.dataOra)));
            tr.appendChild(creaCella(a.oggetto));
            tr.appendChild(creaCella(a.messaggio));
            righeAvv.push(tr);
        });
    });
    if (righeAvv.length === 0) {
        var trV = document.createElement("tr");
        var td = creaCella("Nessun avviso pubblicato.");
        td.colSpan = 4;
        trV.appendChild(td);
        righeAvv.push(trV);
    }
    document.getElementById("tbody-avvisi").replaceChildren.apply(document.getElementById("tbody-avvisi"), righeAvv);
}

document.addEventListener("DOMContentLoaded", async function () {
    try {
        statoRete = await caricaStato("AMMINISTRATORE");
        if (!statoRete) return;
        aggiornaVista();
    } catch (err) {
        mostraMessaggio(err.message, "err");
    }

    document.getElementById("form-linea").addEventListener("submit", async function (e) {
        e.preventDefault();
        try {
            var res = await api("POST", "/api/admin/linee", {
                nome: document.getElementById("lin-nome").value,
                tipologia: document.getElementById("lin-tipo").value
            });
            statoRete = res.state;
            mostraMessaggio(res.message, "ok");
            document.getElementById("lin-nome").value = "";
            aggiornaVista();
        } catch (err) {
            mostraMessaggio(err.message, "err");
        }
    });

    document.getElementById("form-tratta").addEventListener("submit", async function (e) {
        e.preventDefault();
        try {
            var res = await api("POST", "/api/admin/linee/tratte", {
                codiceLinea: document.getElementById("tr-linea").value,
                partenza: document.getElementById("tr-partenza").value,
                destinazione: document.getElementById("tr-destinazione").value,
                chilometri: Number(document.getElementById("tr-km").value),
                prezzoEuroKm: Number(document.getElementById("tr-eurkm").value),
                fattoreNome: document.getElementById("tr-fatnome").value,
                fattoreCoeff: Number(document.getElementById("tr-fatcoeff").value || 0)
            });
            statoRete = res.state;
            mostraMessaggio(res.message, "ok");
            aggiornaVista();
        } catch (err) {
            mostraMessaggio(err.message, "err");
        }
    });

    document.getElementById("form-avviso").addEventListener("submit", async function (e) {
        e.preventDefault();
        try {
            var res = await api("POST", "/api/admin/avvisi", {
                codiceLinea: document.getElementById("avv-linea").value,
                titolo: document.getElementById("avv-titolo").value,
                messaggio: document.getElementById("avv-msg").value
            });
            statoRete = res.state;
            mostraMessaggio(res.message, "ok");
            document.getElementById("avv-titolo").value = "";
            document.getElementById("avv-msg").value = "";
            aggiornaVista();
        } catch (err) {
            mostraMessaggio(err.message, "err");
        }
    });
});

"use strict";

var statoAutisti = null;
var modificaCf = null;

function resetFormAutista() {
    modificaCf = null;
    document.getElementById("titolo-autista").textContent = "Inserisci Autista";
    document.getElementById("aut-nome").value = "";
    document.getElementById("aut-cognome").value = "";
    document.getElementById("aut-cf").value = "";
    document.getElementById("aut-cf").readOnly = false;
    document.getElementById("aut-stip").value = "1800";
    document.getElementById("btn-salva-aut").textContent = "INSERISCI AUTISTA";
    document.getElementById("btn-annulla-aut").hidden = true;
}

function aggiornaVista() {
    var lista = statoAutisti.autisti || [];
    var tb = document.getElementById("tbody-autisti");
    tb.replaceChildren.apply(tb, lista.map(function (a) {
        var tr = document.createElement("tr");
        tr.appendChild(creaCella(a.codiceFiscale));
        tr.appendChild(creaCella(a.nome + " " + a.cognome));
        tr.appendChild(creaCella(formatEuro(a.stipendioFisso)));
        var extra = (a.fasceDisponibilita || []).filter(function (f) { return f.tipo === "STRAORDINARIO"; }).length;
        tr.appendChild(creaCella((a.fasceDisponibilita || []).length + " (" + extra + " extra)"));

        var tdAz = document.createElement("td");
        var wrap = document.createElement("div");
        wrap.className = "azioni";
        wrap.style.marginTop = "0";
        wrap.appendChild(creaBottone("Modifica", "btn btn-chiaro btn-piccolo", function () {
            modificaCf = a.codiceFiscale;
            document.getElementById("titolo-autista").textContent = "Modifica Autista " + a.codiceFiscale;
            document.getElementById("aut-nome").value = a.nome;
            document.getElementById("aut-cognome").value = a.cognome;
            document.getElementById("aut-cf").value = a.codiceFiscale;
            document.getElementById("aut-cf").readOnly = true;
            document.getElementById("aut-stip").value = a.stipendioFisso;
            document.getElementById("btn-salva-aut").textContent = "SALVA MODIFICA";
            document.getElementById("btn-annulla-aut").hidden = false;
        }));
        wrap.appendChild(creaBottone("Rimuovi", "btn btn-rosso btn-piccolo", async function () {
            try {
                var res = await api("POST", "/api/admin/autisti/rimuovi", { codiceFiscale: a.codiceFiscale });
                statoAutisti = res.state;
                mostraMessaggio(res.message, "ok");
                aggiornaVista();
            } catch (err) {
                mostraMessaggio(err.message, "err");
            }
        }));
        tdAz.appendChild(wrap);
        tr.appendChild(tdAz);
        return tr;
    }));

    var opz = lista.map(function (a) {
        return { valore: a.codiceFiscale, testo: a.nome + " " + a.cognome + " (" + a.codiceFiscale + ")" };
    });
    popolaSelect(document.getElementById("trn-cf"), opz);
    popolaSelect(document.getElementById("stp-cf"), opz);
}

document.addEventListener("DOMContentLoaded", async function () {
    try {
        statoAutisti = await caricaStato("AMMINISTRATORE");
        if (!statoAutisti) return;

        var parti = (statoAutisti.today || "2026-11-19").split("-");
        document.getElementById("stp-anno").value = parti[0];
        document.getElementById("stp-mese").value = Number(parti[1]);
        document.getElementById("trn-data").value = giornoPiu(32, statoAutisti.today);
        aggiornaVista();
    } catch (err) {
        mostraMessaggio(err.message, "err");
    }

    document.getElementById("btn-annulla-aut").addEventListener("click", resetFormAutista);

    document.getElementById("form-autista").addEventListener("submit", async function (e) {
        e.preventDefault();
        var url = modificaCf ? "/api/admin/autisti/modifica" : "/api/admin/autisti";
        try {
            var res = await api("POST", url, {
                nome: document.getElementById("aut-nome").value,
                cognome: document.getElementById("aut-cognome").value,
                codiceFiscale: document.getElementById("aut-cf").value,
                stipendioFisso: Number(document.getElementById("aut-stip").value)
            });
            statoAutisti = res.state;
            mostraMessaggio(res.message, "ok");
            resetFormAutista();
            aggiornaVista();
        } catch (err) {
            mostraMessaggio(err.message, "err");
        }
    });

    document.getElementById("form-turno").addEventListener("submit", async function (e) {
        e.preventDefault();
        try {
            var res = await api("POST", "/api/admin/autisti/turno-ordinario", {
                cfAutista: document.getElementById("trn-cf").value,
                data: document.getElementById("trn-data").value,
                oraInizio: document.getElementById("trn-inizio").value,
                oraFine: document.getElementById("trn-fine").value
            });
            statoAutisti = res.state;
            mostraMessaggio(res.message, "ok");
            aggiornaVista();
        } catch (err) {
            mostraMessaggio(err.message, "err");
        }
    });

    document.getElementById("form-stipendio").addEventListener("submit", async function (e) {
        e.preventDefault();
        var cf = document.getElementById("stp-cf").value;
        var mese = document.getElementById("stp-mese").value;
        var anno = document.getElementById("stp-anno").value;
        try {
            var r = await api("GET", "/api/admin/autisti/stipendio?cfAutista=" + encodeURIComponent(cf) + "&mese=" + mese + "&anno=" + anno);
            var box = document.getElementById("risultato-stipendio");
            box.className = "msg msg-info";
            box.textContent = r.nominativo + " (" + r.mese + "/" + r.anno + ") — Fisso: " + formatEuro(r.stipendioFisso) +
                " | Ore straordinario: " + r.oreStraordinario + " | Totale: " + formatEuro(r.stipendioTotale);
        } catch (err) {
            mostraMessaggio(err.message, "err");
        }
    });
});

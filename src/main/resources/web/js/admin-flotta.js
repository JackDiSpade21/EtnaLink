"use strict";

var statoFlotta = null;
var modoModifica = false;
var postiBozza = [];
var indiceSelezionato = 0;

function creaPostiDefault(cap, tipoBus) {
    var n = Math.max(1, Math.min(40, Number(cap) || 4));
    var out = [];
    for (var i = 1; i <= n; i++) {
        out.push({
            numero: i,
            tipologia: (tipoBus === "VIP" && i <= Math.ceil(n / 2)) ? "PREMIUM" : "SEMPLICE",
            caratteristica: i % 2 === 1 ? "FINESTRINO" : "STANDARD"
        });
    }
    return out;
}

function ridimensionaPosti(nuovaCap) {
    var n = Math.max(1, Math.min(40, Number(nuovaCap) || 4));
    var tipoBus = document.getElementById("bus-tipo").value;
    var next = [];
    for (var i = 1; i <= n; i++) {
        if (postiBozza[i - 1]) {
            next.push({
                numero: i,
                tipologia: postiBozza[i - 1].tipologia,
                caratteristica: postiBozza[i - 1].caratteristica
            });
        } else {
            next.push({
                numero: i,
                tipologia: tipoBus === "VIP" ? "PREMIUM" : "SEMPLICE",
                caratteristica: i % 2 === 1 ? "FINESTRINO" : "STANDARD"
            });
        }
    }
    postiBozza = next;
    if (indiceSelezionato >= postiBozza.length) {
        indiceSelezionato = 0;
    }
}

function aggiornaControlliPosto() {
    var p = postiBozza[indiceSelezionato];
    if (!p) return;
    document.getElementById("posto-sel-titolo").textContent = "Posto " + p.numero + " — Tipologia";
    document.getElementById("posto-sel-tipo").value = p.tipologia;
    document.getElementById("posto-sel-feat").value = p.caratteristica;
}

function disegnaEditor() {
    var griglia = document.getElementById("griglia-editor");
    var rapido = document.getElementById("chk-click-rapido").checked;
    var nodi = postiBozza.map(function (p, idx) {
        var btn = document.createElement("button");
        btn.type = "button";
        btn.className = "posto " + (p.tipologia === "PREMIUM" ? "posto-premium" : "posto-semplice");
        if (idx === indiceSelezionato) btn.classList.add("posto-focus");
        btn.textContent = "Posto " + p.numero + " (" + (p.tipologia === "PREMIUM" ? "Prem" : "Semp") + " - " + etichetta(p.caratteristica) + ")";
        btn.addEventListener("click", function () {
            indiceSelezionato = idx;
            if (rapido) {
                p.tipologia = p.tipologia === "PREMIUM" ? "SEMPLICE" : "PREMIUM";
            }
            disegnaEditor();
            aggiornaControlliPosto();
        });
        return btn;
    });
    griglia.replaceChildren.apply(griglia, nodi);
    aggiornaControlliPosto();
}

function disegnaFlotta() {
    var contenitore = document.getElementById("lista-flotta");
    var nodi = (statoFlotta.autobus || []).map(function (b) {
        var card = document.createElement("div");
        card.className = "box";

        var intestazione = document.createElement("div");
        intestazione.className = "azioni";
        intestazione.style.justifyContent = "space-between";
        intestazione.style.marginTop = "0";

        var info = document.createElement("strong");
        info.textContent = b.targa + " — " + etichetta(b.tipologia) + " (" + b.capienza + " posti)";
        intestazione.appendChild(info);

        var bottoni = document.createElement("div");
        bottoni.className = "azioni";
        bottoni.style.marginTop = "0";
        bottoni.appendChild(creaBottone("Modifica", "btn btn-chiaro btn-piccolo", function () {
            modoModifica = true;
            document.getElementById("titolo-bus").textContent = "Modifica Autobus " + b.targa;
            document.getElementById("bus-targa").value = b.targa;
            document.getElementById("bus-targa").readOnly = true;
            document.getElementById("bus-tipo").value = b.tipologia;
            document.getElementById("bus-capienza").value = b.capienza;
            document.getElementById("btn-salva-bus").textContent = "SALVA MODIFICHE";
            document.getElementById("btn-annulla-bus").hidden = false;
            postiBozza = b.mappaPosti.map(function (p) { return { numero: p.numero, tipologia: p.tipologia, caratteristica: p.caratteristica }; });
            indiceSelezionato = 0;
            disegnaEditor();
        }));
        bottoni.appendChild(creaBottone("Rimuovi", "btn btn-rosso btn-piccolo", async function () {
            try {
                var res = await api("POST", "/api/admin/flotta/rimuovi", { targa: b.targa });
                statoFlotta = res.state;
                mostraMessaggio(res.message, "ok");
                disegnaFlotta();
            } catch (err) {
                mostraMessaggio(err.message, "err");
            }
        }));
        intestazione.appendChild(bottoni);
        card.appendChild(intestazione);

        var griglia = document.createElement("div");
        griglia.className = "griglia-posti";
        b.mappaPosti.forEach(function (p) {
            var cella = document.createElement("div");
            cella.className = "posto " + (p.tipologia === "PREMIUM" ? "posto-premium" : "posto-semplice");
            cella.style.cursor = "default";
            cella.textContent = "#" + p.numero + " " + (p.tipologia === "PREMIUM" ? "Prem" : "Semp") + " (" + etichetta(p.caratteristica) + ")";
            griglia.appendChild(cella);
        });
        card.appendChild(griglia);
        return card;
    });
    contenitore.replaceChildren.apply(contenitore, nodi);
}

function resetBozza() {
    modoModifica = false;
    document.getElementById("titolo-bus").textContent = "Configura Nuovo Autobus";
    document.getElementById("bus-targa").value = "";
    document.getElementById("bus-targa").readOnly = false;
    document.getElementById("bus-tipo").value = "STANDARD";
    document.getElementById("bus-capienza").value = "4";
    document.getElementById("btn-salva-bus").textContent = "AGGIUNGI AUTOBUS";
    document.getElementById("btn-annulla-bus").hidden = true;
    postiBozza = creaPostiDefault(4, "STANDARD");
    indiceSelezionato = 0;
    disegnaEditor();
}

document.addEventListener("DOMContentLoaded", async function () {
    postiBozza = creaPostiDefault(4, "STANDARD");
    try {
        statoFlotta = await caricaStato("AMMINISTRATORE");
        if (!statoFlotta) return;
        disegnaEditor();
        disegnaFlotta();
    } catch (err) {
        mostraMessaggio(err.message, "err");
    }

    document.getElementById("bus-capienza").addEventListener("change", function () {
        ridimensionaPosti(this.value);
        disegnaEditor();
    });
    document.getElementById("chk-click-rapido").addEventListener("change", disegnaEditor);

    document.getElementById("btn-tutti-semplici").addEventListener("click", function () {
        postiBozza.forEach(function (p) { p.tipologia = "SEMPLICE"; });
        disegnaEditor();
    });
    document.getElementById("btn-meta-premium").addEventListener("click", function () {
        var meta = Math.ceil(postiBozza.length / 2);
        postiBozza.forEach(function (p, i) { p.tipologia = i < meta ? "PREMIUM" : "SEMPLICE"; });
        disegnaEditor();
    });

    document.getElementById("posto-sel-tipo").addEventListener("change", function () {
        if (postiBozza[indiceSelezionato]) {
            postiBozza[indiceSelezionato].tipologia = this.value;
            disegnaEditor();
        }
    });
    document.getElementById("posto-sel-feat").addEventListener("change", function () {
        if (postiBozza[indiceSelezionato]) {
            postiBozza[indiceSelezionato].caratteristica = this.value;
            disegnaEditor();
        }
    });
    document.getElementById("btn-annulla-bus").addEventListener("click", resetBozza);

    document.getElementById("form-bus").addEventListener("submit", async function (e) {
        e.preventDefault();
        var url = modoModifica ? "/api/admin/flotta/modifica" : "/api/admin/flotta";
        try {
            var res = await api("POST", url, {
                targa: document.getElementById("bus-targa").value,
                tipologia: document.getElementById("bus-tipo").value,
                capienza: Number(document.getElementById("bus-capienza").value),
                posto: postiBozza.map(function (p) {
                    return p.numero + ":" + p.tipologia + ":" + p.caratteristica;
                })
            });
            statoFlotta = res.state;
            mostraMessaggio(res.message, "ok");
            resetBozza();
            disegnaFlotta();
        } catch (err) {
            mostraMessaggio(err.message, "err");
        }
    });
});

"use strict";

function creaNodoAlbero(nodo) {
    var li = document.createElement("li");
    var riga = document.createElement("div");
    riga.className = "azioni";
    riga.style.marginTop = "4px";

    var titolo = document.createElement("strong");
    titolo.textContent = "[" + etichetta(nodo.tipo) + "] " + nodo.nome;
    riga.appendChild(titolo);

    var info = document.createElement("span");
    info.className = "nota";
    info.textContent = "— " + (nodo.descrizione || "-") + " (" + nodo.dimensioneBytes + " byte)";
    riga.appendChild(info);

    riga.appendChild(creaBottone("Anteprima", "btn btn-chiaro btn-piccolo", function () {
        caricaAnteprima(nodo.id);
    }));

    if (!nodo.isCartella) {
        riga.appendChild(creaBottone("Scarica", "btn btn-piccolo", function () {
            window.location.href = "/api/documentazione/download?id=" + encodeURIComponent(nodo.id);
        }));
    }

    li.appendChild(riga);

    if (nodo.isCartella && nodo.elementi && nodo.elementi.length > 0) {
        var ul = document.createElement("ul");
        ul.className = "albero";
        nodo.elementi.forEach(function (figlio) {
            ul.appendChild(creaNodoAlbero(figlio));
        });
        li.appendChild(ul);
    }
    return li;
}

async function caricaAlbero(codiceLinea) {
    try {
        var res = await api("GET", "/api/documentazione/albero?codiceLinea=" + encodeURIComponent(codiceLinea));
        var ul = document.createElement("ul");
        ul.className = "albero";
        ul.appendChild(creaNodoAlbero(res.albero));
        document.getElementById("albero-doc").replaceChildren(ul);
    } catch (err) {
        mostraMessaggio(err.message, "err");
    }
}

async function caricaAnteprima(id) {
    try {
        var res = await api("GET", "/api/documentazione/anteprima?id=" + encodeURIComponent(id));
        var a = res.anteprima;
        document.getElementById("ant-titolo").textContent = "Anteprima: " + a.nome;
        document.getElementById("ant-meta").textContent = etichetta(a.tipo) + " | " + a.mimeType + " | " + a.dimensioneBytes + " byte";
        document.getElementById("ant-testo").textContent = a.testoAnteprima || "-";

        var linkWrap = document.getElementById("ant-link-wrap");
        var linkEl = document.getElementById("ant-link");
        var m = String(a.testoAnteprima || "").match(/https?:\/\/[^\s]+/);
        if (m) {
            linkEl.href = m[0];
            linkWrap.hidden = false;
        } else {
            linkWrap.hidden = true;
        }
        document.getElementById("box-anteprima").hidden = false;
    } catch (err) {
        mostraMessaggio(err.message, "err");
    }
}

document.addEventListener("DOMContentLoaded", async function () {
    try {
        var stato = await caricaStato("VIAGGIATORE");
        if (!stato) return;

        var params = new URLSearchParams(window.location.search);
        var lineaParam = params.get("linea") || (stato.linee[0] ? stato.linee[0].codice : "LIN-01");

        var sel = document.getElementById("doc-linea");
        popolaSelect(sel, stato.linee.map(function (l) {
            return { valore: l.codice, testo: l.codice + " - " + l.nome };
        }), lineaParam);

        await caricaAlbero(sel.value);
    } catch (err) {
        mostraMessaggio(err.message, "err");
    }

    document.getElementById("doc-linea").addEventListener("change", function () {
        document.getElementById("box-anteprima").hidden = true;
        caricaAlbero(this.value);
    });
});

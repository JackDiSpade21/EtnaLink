"use strict";

var statoExtra = null;

function raccogliCartelle(nodo, prefisso, out) {
    if (!nodo || !nodo.isCartella) return out;
    out.push({ valore: nodo.id, testo: prefisso ? (prefisso + nodo.nome) : "Cartella principale" });
    (nodo.elementi || []).forEach(function (figlio) {
        if (figlio.isCartella) {
            raccogliCartelle(figlio, (prefisso || "") + "  -> ", out);
        }
    });
    return out;
}

function creaNodoAdmin(nodo, codiceLinea) {
    var li = document.createElement("li");
    var riga = document.createElement("div");
    riga.className = "azioni";
    riga.style.marginTop = "4px";

    var tit = document.createElement("strong");
    tit.textContent = "[" + etichetta(nodo.tipo) + "] " + nodo.nome;
    riga.appendChild(tit);

    riga.appendChild(creaBottone("Anteprima", "btn btn-chiaro btn-piccolo", async function () {
        try {
            var res = await api("GET", "/api/documentazione/anteprima?id=" + encodeURIComponent(nodo.id));
            var a = res.anteprima;
            var box = document.getElementById("box-anteprima");
            box.hidden = false;
            box.textContent = a.nome + " (" + a.mimeType + "): " + (a.testoAnteprima || "-");
        } catch (err) {
            mostraMessaggio(err.message, "err");
        }
    }));

    if (!nodo.isCartella) {
        riga.appendChild(creaBottone("Scarica", "btn btn-piccolo", function () {
            window.location.href = "/api/documentazione/download?id=" + encodeURIComponent(nodo.id);
        }));
    }

    if (!String(nodo.id || "").startsWith("ROOT_")) {
        riga.appendChild(creaBottone("Elimina", "btn btn-rosso btn-piccolo", async function () {
            try {
                var res = await api("POST", "/api/admin/documentazione/elimina", {
                    codiceLinea: codiceLinea,
                    idElemento: nodo.id
                });
                statoExtra = res.state;
                mostraMessaggio(res.message, "ok");
                document.getElementById("box-anteprima").hidden = true;
                await caricaAlberoAdmin();
            } catch (err) {
                mostraMessaggio(err.message, "err");
            }
        }));
    }

    li.appendChild(riga);

    if (nodo.isCartella && nodo.elementi && nodo.elementi.length > 0) {
        var ul = document.createElement("ul");
        ul.className = "albero";
        nodo.elementi.forEach(function (figlio) {
            ul.appendChild(creaNodoAdmin(figlio, codiceLinea));
        });
        li.appendChild(ul);
    }
    return li;
}

async function caricaAlberoAdmin() {
    var codLinea = document.getElementById("doc-linea").value;
    var res = await api("GET", "/api/documentazione/albero?codiceLinea=" + encodeURIComponent(codLinea));
    var ul = document.createElement("ul");
    ul.className = "albero";
    ul.appendChild(creaNodoAdmin(res.albero, codLinea));
    document.getElementById("albero-doc").replaceChildren(ul);

    var cartelle = raccogliCartelle(res.albero, "", []);
    popolaSelect(document.getElementById("dir-genitore"), cartelle);
    popolaSelect(document.getElementById("doc-genitore"), cartelle);
}

function aggiornaOnDemand() {
    var tb = document.getElementById("tbody-ondemand");
    var lista = statoExtra.richiesteOnDemand || [];
    if (lista.length === 0) {
        var trV = document.createElement("tr");
        var td = creaCella("Nessuna richiesta presente.");
        td.colSpan = 9;
        trV.appendChild(td);
        tb.replaceChildren(trV);
        return;
    }

    tb.replaceChildren.apply(tb, lista.map(function (r) {
        var tr = document.createElement("tr");
        tr.appendChild(creaCella(r.codice));
        tr.appendChild(creaCella(r.viaggiatoreNome));
        tr.appendChild(creaCella(r.codiceLinea + " (" + (r.tratte || []).join(", ") + ")"));
        tr.appendChild(creaCella(etichetta(r.tipologiaMezzo)));
        tr.appendChild(creaCella(r.numeroPartecipanti));
        tr.appendChild(creaCella(formatDataOra(r.dataOraPartenza)));
        tr.appendChild(creaCella(r.nomeAutistaAssegnato || "-"));
        tr.appendChild(creaCella(etichetta(r.stato)));

        var tdAz = document.createElement("td");
        if (r.stato === "IN_ATTESA") {
            var wrap = document.createElement("div");
            wrap.className = "azioni";
            wrap.style.marginTop = "0";
            var inputMot = document.createElement("input");
            inputMot.type = "text";
            inputMot.placeholder = "Motivazione rifiuto";
            inputMot.style.width = "130px";

            wrap.appendChild(creaBottone("Approva", "btn btn-piccolo", async function () {
                try {
                    var res = await api("POST", "/api/admin/ondemand/approva", { codiceRichiesta: r.codice });
                    statoExtra = res.state;
                    mostraMessaggio(res.message, "ok");
                    aggiornaOnDemand();
                } catch (err) {
                    mostraMessaggio(err.message, "err");
                }
            }));
            wrap.appendChild(inputMot);
            wrap.appendChild(creaBottone("Rifiuta", "btn btn-rosso btn-piccolo", async function () {
                try {
                    var res = await api("POST", "/api/admin/ondemand/rifiuta", {
                        codiceRichiesta: r.codice,
                        motivazione: inputMot.value
                    });
                    statoExtra = res.state;
                    mostraMessaggio(res.message, "ok");
                    aggiornaOnDemand();
                } catch (err) {
                    mostraMessaggio(err.message, "err");
                }
            }));
            tdAz.appendChild(wrap);
        } else {
            tdAz.textContent = r.motivazioneRifiuto || "-";
        }
        tr.appendChild(tdAz);
        return tr;
    }));
}

function leggiFileBase64(file) {
    return new Promise(function (resolve, reject) {
        var reader = new FileReader();
        reader.onload = function () {
            var s = String(reader.result || "");
            var idx = s.indexOf(",");
            resolve(idx >= 0 ? s.slice(idx + 1) : s);
        };
        reader.onerror = function () { reject(new Error("Errore lettura file.")); };
        reader.readAsDataURL(file);
    });
}

document.addEventListener("DOMContentLoaded", async function () {
    try {
        statoExtra = await caricaStato("AMMINISTRATORE");
        if (!statoExtra) return;

        popolaSelect(document.getElementById("doc-linea"), statoExtra.linee.map(function (l) {
            return { valore: l.codice, testo: l.codice + " - " + l.nome };
        }));
        aggiornaOnDemand();
        await caricaAlberoAdmin();
    } catch (err) {
        mostraMessaggio(err.message, "err");
    }

    document.getElementById("doc-linea").addEventListener("change", function () {
        document.getElementById("box-anteprima").hidden = true;
        caricaAlberoAdmin();
    });

    document.getElementById("form-cartella").addEventListener("submit", async function (e) {
        e.preventDefault();
        try {
            var res = await api("POST", "/api/admin/documentazione/cartella", {
                codiceLinea: document.getElementById("doc-linea").value,
                idCartellaGenitore: document.getElementById("dir-genitore").value,
                nomeCartella: document.getElementById("dir-nome").value,
                descrizione: document.getElementById("dir-desc").value
            });
            statoExtra = res.state;
            mostraMessaggio(res.message, "ok");
            document.getElementById("dir-nome").value = "";
            await caricaAlberoAdmin();
        } catch (err) {
            mostraMessaggio(err.message, "err");
        }
    });

    document.getElementById("form-documento").addEventListener("submit", async function (e) {
        e.preventDefault();
        var fileInput = document.getElementById("doc-file");
        var base64 = "";
        if (fileInput.files && fileInput.files.length > 0) {
            base64 = await leggiFileBase64(fileInput.files[0]);
        }
        try {
            var res = await api("POST", "/api/admin/documentazione/documento", {
                codiceLinea: document.getElementById("doc-linea").value,
                idCartellaGenitore: document.getElementById("doc-genitore").value,
                nomeFile: document.getElementById("doc-nome").value,
                descrizione: document.getElementById("doc-desc").value,
                tipo: document.getElementById("doc-tipo").value,
                contenutoBase64: base64,
                contenutoTesto: document.getElementById("doc-testo").value
            });
            statoExtra = res.state;
            mostraMessaggio(res.message, "ok");
            document.getElementById("doc-nome").value = "";
            document.getElementById("doc-testo").value = "";
            fileInput.value = "";
            await caricaAlberoAdmin();
        } catch (err) {
            mostraMessaggio(err.message, "err");
        }
    });
});

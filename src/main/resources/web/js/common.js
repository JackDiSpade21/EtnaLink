"use strict";

async function api(metodo, url, dati) {
    var opzioni = { method: metodo, headers: {} };
    if (dati !== undefined && dati !== null) {
        var params = new URLSearchParams();
        Object.keys(dati).forEach(function (k) {
            var val = dati[k];
            if (Array.isArray(val)) {
                val.forEach(function (item) {
                    if (item !== undefined && item !== null) {
                        params.append(k, String(item));
                    }
                });
            } else if (val !== undefined && val !== null) {
                params.append(k, String(val));
            }
        });
        opzioni.headers["Content-Type"] = "application/x-www-form-urlencoded; charset=UTF-8";
        opzioni.body = params.toString();
    }
    var risposta = await fetch(url, opzioni);
    var json = await risposta.json().catch(function () { return {}; });
    if (!risposta.ok) {
        throw new Error(json.error || ("Errore HTTP " + risposta.status));
    }
    return json;
}

function mostraMessaggio(testo, tipo) {
    var el = document.getElementById("messaggio");
    if (!el) return;
    el.textContent = testo || "";
    el.className = "msg";
    if (testo) {
        if (tipo === "ok") el.classList.add("msg-ok");
        else if (tipo === "err") el.classList.add("msg-err");
        else el.classList.add("msg-info");
    }
}

function formatEuro(n) {
    return "\u20AC " + Number(n || 0).toFixed(2).replace(".", ",");
}

function formatData(iso) {
    if (!iso) return "-";
    var parti = String(iso).slice(0, 10).split("-");
    if (parti.length !== 3) return iso;
    return parti[2] + "/" + parti[1] + "/" + parti[0];
}

function formatDataOra(iso) {
    if (!iso) return "-";
    var s = String(iso);
    return formatData(s.slice(0, 10)) + (s.length >= 16 ? " " + s.slice(11, 16) : "");
}

function etichetta(codice) {
    var mappa = {
        ATTIVA: "Attiva",
        BOZZA: "Bozza",
        PROGRAMMATA: "Programmata",
        MODIFICATA: "Modificata",
        COMPLETATA: "Completata",
        ANNULLATA: "Annullata",
        VALIDA: "Valida",
        CONVALIDATA: "Convalidata",
        INDENNIZZATA: "Indennizzata",
        IN_ATTESA: "In attesa",
        APPROVATA: "Approvata",
        RIFIUTATA: "Rifiutata",
        LIBERO: "Libero",
        OCCUPATO: "Occupato",
        BIGLIETTO_SINGOLO: "Biglietto singolo",
        ABBONAMENTO: "Abbonamento",
        URBANA: "Urbana",
        EXTRAURBANA: "Extraurbana",
        DI_LINEA: "Di linea",
        ON_DEMAND: "On-Demand",
        GIORNALIERA: "Giornaliera",
        SETTIMANALE: "Settimanale",
        MENSILE: "Mensile",
        UNICA: "Unica",
        GIORNALIERO: "Giornaliero",
        STANDARD: "Standard",
        VIP: "VIP",
        SEMPLICE: "Semplice",
        PREMIUM: "Premium",
        FINESTRINO: "Finestrino",
        USCITA: "Vicino uscita",
        TAVOLINO: "Con tavolino",
        TURNO_ORDINARIO: "Turno ordinario",
        STRAORDINARIO: "Straordinario",
        TABELLA_ORARI_PDF: "Tabella orari (PDF)",
        MAPPA_PERCORSO: "Mappa percorso",
        REGOLAMENTO_BORDO: "Regolamento di bordo",
        AVVISO_TESTUALE: "Avviso testuale",
        LINK_INFORMATIVO: "Link informativo",
        CARTELLA: "Cartella"
    };
    if (!codice) return "-";
    var k = String(codice).toUpperCase();
    return mappa[k] || codice;
}

function giornoPiu(giorni, baseOggi) {
    var base = baseOggi || "2026-11-19";
    var d = new Date(base + "T00:00:00");
    d.setDate(d.getDate() + giorni);
    var mm = String(d.getMonth() + 1).padStart(2, "0");
    var gg = String(d.getDate()).padStart(2, "0");
    return d.getFullYear() + "-" + mm + "-" + gg;
}

function domaniAlle(hhmm, baseOggi) {
    return giornoPiu(1, baseOggi) + "T" + hhmm;
}

function creaCella(testo) {
    var td = document.createElement("td");
    td.textContent = testo !== undefined && testo !== null ? String(testo) : "-";
    return td;
}

function creaBottone(testo, classe, onClick) {
    var btn = document.createElement("button");
    btn.type = "button";
    btn.className = classe || "btn btn-piccolo";
    btn.textContent = testo;
    btn.addEventListener("click", onClick);
    return btn;
}

function popolaSelect(selectEl, opzioni, valoreAttuale) {
    if (!selectEl) return;
    var lista = [];
    opzioni.forEach(function (op) {
        var o = document.createElement("option");
        o.value = op.valore;
        o.textContent = op.testo;
        if (valoreAttuale !== undefined && op.valore === valoreAttuale) {
            o.selected = true;
        }
        lista.push(o);
    });
    selectEl.replaceChildren.apply(selectEl, lista);
}

async function caricaStato(ruoloRichiesto) {
    var res = await api("GET", "/api/state");
    var stato = res.state;
    var utente = stato.currentUser;

    if (ruoloRichiesto) {
        if (!utente || utente.ruolo !== ruoloRichiesto) {
            window.location.href = "/index.html";
            return null;
        }
    }

    var nomeEl = document.getElementById("nome-utente");
    if (nomeEl && utente) {
        nomeEl.textContent = utente.nome + " " + utente.cognome;
    }

    var btnLogout = document.getElementById("btn-logout");
    if (btnLogout && !btnLogout.dataset.collegato) {
        btnLogout.dataset.collegato = "1";
        btnLogout.addEventListener("click", async function () {
            await api("POST", "/api/auth/logout", {});
            window.location.href = "/index.html";
        });
    }
    return stato;
}

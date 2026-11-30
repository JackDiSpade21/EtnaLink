"use strict";

function vaiAllaAreaRuolo(utente) {
    if (!utente) return;
    if (utente.ruolo === "VIAGGIATORE") window.location.href = "/home.html";
    else if (utente.ruolo === "ISPETTORE") window.location.href = "/ispettore.html";
    else if (utente.ruolo === "AUTISTA") window.location.href = "/autista.html";
    else if (utente.ruolo === "AMMINISTRATORE") window.location.href = "/admin-rete.html";
}

async function eseguiLogin(email, password) {
    try {
        var res = await api("POST", "/api/auth/login", { email: email, password: password });
        vaiAllaAreaRuolo(res.state.currentUser);
    } catch (err) {
        mostraMessaggio(err.message, "err");
    }
}

document.addEventListener("DOMContentLoaded", async function () {
    try {
        var res = await api("GET", "/api/state");
        if (res.state.currentUser) {
            vaiAllaAreaRuolo(res.state.currentUser);
            return;
        }
    } catch (e) {
        mostraMessaggio(e.message, "err");
    }

    document.getElementById("form-login").addEventListener("submit", function (e) {
        e.preventDefault();
        eseguiLogin(
            document.getElementById("email").value,
            document.getElementById("password").value
        );
    });

    var bottoniDemo = document.querySelectorAll("#demo-accounts button");
    bottoniDemo.forEach(function (btn) {
        btn.addEventListener("click", function () {
            eseguiLogin(btn.dataset.email, btn.dataset.pass);
        });
    });
});

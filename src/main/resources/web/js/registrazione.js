"use strict";

document.addEventListener("DOMContentLoaded", function () {
    document.getElementById("form-registrazione").addEventListener("submit", async function (e) {
        e.preventDefault();
        var agevolazioni = [];
        if (document.getElementById("chk-disabilita").checked) agevolazioni.push("DISABILITA");
        if (document.getElementById("chk-studente").checked) agevolazioni.push("STUDENTE");

        try {
            await api("POST", "/api/auth/register", {
                nome: document.getElementById("nome").value,
                cognome: document.getElementById("cognome").value,
                email: document.getElementById("email").value,
                password: document.getElementById("password").value,
                codiceFiscale: document.getElementById("cf").value,
                dataNascita: document.getElementById("nascita").value,
                agevolazioni: agevolazioni
            });
            window.location.href = "/home.html";
        } catch (err) {
            mostraMessaggio(err.message, "err");
        }
    });
});

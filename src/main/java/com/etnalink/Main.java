package com.etnalink;

import com.etnalink.controller.EtnaLink;
import com.etnalink.controller.MenuController;
import com.etnalink.documentazione.CartellaDocumentazione;
import com.etnalink.documentazione.TipoDocumentoLinea;
import com.etnalink.dominio.Corsa;
import com.etnalink.dominio.Linea;
import com.etnalink.dominio.Posto;
import com.etnalink.dominio.Viaggiatore;
import com.etnalink.generator.ClockProvider;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;


public class Main {

    public static void main(String[] args) {
        EtnaLink etnaLink = EtnaLink.getInstance();
        etnaLink.inizializzaDatiDiBase();
        inizializzaDatiDemo(etnaLink);
        MenuController menuController = new MenuController(etnaLink);
        menuController.avvia();
    }


    private static void inizializzaDatiDemo(EtnaLink etnaLink) {

        LocalDate today = ClockProvider.getInstance().today();
        LocalDate domani = today.plusDays(1);
        LocalDate dopodomani = today.plusDays(2);

        Viaggiatore marco = etnaLink.getRegistrazioneController().registraViaggiatore(
                "Marco", "Polo", "viaggiatore@etnalink.it", "Viag2026!",
                "PLOMRC95E10C351K", LocalDate.of(1995, 5, 10), List.of()
        );
        Viaggiatore anna = etnaLink.getRegistrazioneController().registraViaggiatore(
                "Anna", "Marino", "anna@etnalink.it", "Anna2026!",
                "MRNNNA55L45C351Q", LocalDate.of(1955, 7, 5), List.of("OVER_65")
        );
        etnaLink.getAbbonamentoController().sottoscriviAbbonamento(marco, "POL-MENS-L1", "LIN-01");

        etnaLink.getGestioneFlottaController().aggiungiAutobus("ET456LK", "STANDARD", 6, List.of(
                new Posto(1, "SEMPLICE", "FINESTRINO"),
                new Posto(2, "SEMPLICE", "STANDARD"),
                new Posto(3, "SEMPLICE", "FINESTRINO"),
                new Posto(4, "SEMPLICE", "STANDARD"),
                new Posto(5, "SEMPLICE", "USCITA"),
                new Posto(6, "SEMPLICE", "USCITA")
        ));
        etnaLink.getGestioneAutistiController().inserisciAutista(
                "Salvo", "Russo", "salvo.russo@etnalink.it", "Aut2026!", "RSSSLV85M10C351T", 1800.0
        );
        for (int i = 0; i <= 30; i++) {
            etnaLink.getGestioneAutistiController().assegnaTurnoOrdinario(
                    "RSSSLV85M10C351T", today.plusDays(i), LocalTime.of(7, 0), LocalTime.of(15, 0)
            );
        }

        etnaLink.getGestioneAutistiController().aggiungiFasciaDisponibilita(
                "VRDGPP75C12C351Y", domani, LocalTime.of(15, 0), LocalTime.of(18, 0)
        );
        etnaLink.getGestioneAutistiController().aggiungiFasciaDisponibilita(
                "VRDGPP75C12C351Y", dopodomani, LocalTime.of(15, 0), LocalTime.of(18, 0)
        );
        etnaLink.getGestioneAutistiController().aggiungiFasciaDisponibilita(
                "BNCCRM82D15C351Z", domani, LocalTime.of(8, 0), LocalTime.of(12, 0)
        );

        Corsa c1 = etnaLink.getGestioneCorseController().creaCorsa(
                "LIN-01", "DI_LINEA", "GIORNALIERA",
                LocalDateTime.of(domani, LocalTime.of(9, 0)),
                LocalDateTime.of(domani, LocalTime.of(10, 30)),
                LocalDateTime.of(domani, LocalTime.of(8, 30)),
                "AA123BB", "VRDGPP75C12C351Y"
        );
        Corsa c2 = etnaLink.getGestioneCorseController().creaCorsa(
                "LIN-01", "DI_LINEA", "GIORNALIERA",
                LocalDateTime.of(domani, LocalTime.of(16, 0)),
                LocalDateTime.of(domani, LocalTime.of(17, 30)),
                LocalDateTime.of(domani, LocalTime.of(15, 30)),
                "VIP999ZZ", "BNCCRM82D15C351Z"
        );
        etnaLink.getGestioneCorseController().creaCorsa(
                "LIN-02", "DI_LINEA", "GIORNALIERA",
                LocalDateTime.of(domani, LocalTime.of(11, 0)),
                LocalDateTime.of(domani, LocalTime.of(11, 30)),
                LocalDateTime.of(domani, LocalTime.of(10, 30)),
                "AA123BB", "VRDGPP75C12C351Y"
        );
        etnaLink.getGestioneCorseController().creaCorsa(
                "LIN-04", "DI_LINEA", "GIORNALIERA",
                LocalDateTime.of(domani, LocalTime.of(8, 30)),
                LocalDateTime.of(domani, LocalTime.of(9, 20)),
                LocalDateTime.of(domani, LocalTime.of(8, 0)),
                "ET456LK", "RSSSLV85M10C351T"
        );
        etnaLink.getGestioneCorseController().creaCorsa(
                "LIN-05", "DI_LINEA", "GIORNALIERA",
                LocalDateTime.of(domani, LocalTime.of(10, 0)),
                LocalDateTime.of(domani, LocalTime.of(10, 35)),
                LocalDateTime.of(domani, LocalTime.of(9, 30)),
                "ET456LK", "RSSSLV85M10C351T"
        );

        etnaLink.getPrenotazioneController().confermaPrenotazione(
                marco, c1.getCodice(), "Catania", "Rifugio Sapienza",
                1, "ABBONAMENTO", marco.getAbbonamentoAttivo().getCodice()
        );
        etnaLink.getPrenotazioneController().confermaPrenotazione(
                anna, c2.getCodice(), "Catania", "Rifugio Sapienza",
                1, "BIGLIETTO_SINGOLO", null
        );

        Linea lin1 = etnaLink.trovaLinea("LIN-01");
        if (lin1 != null) {
            etnaLink.getRichiestaOnDemandController().creaRichiestaOnDemand(
                    anna, "LIN-01", lin1.getTratte(), "VIP", 15,
                    LocalDateTime.of(dopodomani, LocalTime.of(15, 0)),
                    LocalDateTime.of(dopodomani, LocalTime.of(17, 0))
            );
        }

        CartellaDocumentazione cartellaOrari = etnaLink.getDocumentazioneLineaController().creaCartella(
                "LIN-01", null, "Orari e Mappe", "Documenti informativi ufficiali Catania - Etna Sud"
        );
        etnaLink.getDocumentazioneLineaController().caricaDocumento(
                "LIN-01", cartellaOrari.getId(), "avviso_meteo.txt",
                "Bollettino viabilita Etna", TipoDocumentoLinea.AVVISO_TESTUALE,
                "Possibile neve oltre 1800m: catene a bordo obbligatorie.".getBytes(StandardCharsets.UTF_8)
        );
        etnaLink.getDocumentazioneLineaController().caricaDocumento(
                "LIN-01", cartellaOrari.getId(), "orari_stagionali.pdf",
                "Quadro orario ufficiale", TipoDocumentoLinea.TABELLA_ORARI_PDF,
                "%PDF-1.4 Demo Orari LIN-01".getBytes(StandardCharsets.UTF_8)
        );
        etnaLink.getDocumentazioneLineaController().caricaDocumento(
                "LIN-01", null, "bollettino_esterno",
                "Portale infomobilita regionale", TipoDocumentoLinea.LINK_INFORMATIVO,
                "https://etnalink.it/infomobilita".getBytes(StandardCharsets.UTF_8)
        );

        CartellaDocumentazione cartellaUrbana = etnaLink.getDocumentazioneLineaController().creaCartella(
                "LIN-02", null, "Orari e Fermate", "Percorso urbano Catania - Gravina / Canalicchio"
        );
        etnaLink.getDocumentazioneLineaController().caricaDocumento(
                "LIN-02", cartellaUrbana.getId(), "orari_urbana_lin02.pdf",
                "Orario feriale e festivo LIN-02", TipoDocumentoLinea.TABELLA_ORARI_PDF,
                "%PDF-1.4 Demo Orari LIN-02".getBytes(StandardCharsets.UTF_8)
        );

        CartellaDocumentazione cartellaPaesi = etnaLink.getDocumentazioneLineaController().creaCartella(
                "LIN-04", null, "Orari Paesi Etnei", "Fermate Tremestieri, San Giovanni la Punta, Trecastagni, Pedara"
        );
        etnaLink.getDocumentazioneLineaController().caricaDocumento(
                "LIN-04", cartellaPaesi.getId(), "fermate_paesi_etnei.txt",
                "Elenco fermate principali LIN-04", TipoDocumentoLinea.AVVISO_TESTUALE,
                "Fermate: Catania Stazione, Tremestieri Etneo, San Giovanni la Punta, Trecastagni, Pedara.".getBytes(StandardCharsets.UTF_8)
        );

        System.out.println("Dati demo caricati | Account: admin@etnalink.it / Admin2026! | ispettore@etnalink.it / Isp2026! | viaggiatore@etnalink.it / Viag2026! | anna@etnalink.it / Anna2026! | autista@etnalink.it / Aut2026!");
        System.out.println("Autisti precaricati (CF): VRDGPP75C12C351Y (Verdi), BNCCRM82D15C351Z (Bianchi), RSSSLV85M10C351T (Russo) | Data base corse demo: " + domani);
    }
}

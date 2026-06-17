package it.unibs.ingsoft.v2.composition;

import it.unibs.ingsoft.v2.application.AuthenticationService;
import it.unibs.ingsoft.v2.application.CatalogoService;
import it.unibs.ingsoft.v2.application.PropostaService;
import it.unibs.ingsoft.v2.domain.Configuratore;
import it.unibs.ingsoft.v2.persistence.api.IBachecaRepository;
import it.unibs.ingsoft.v2.persistence.api.ICatalogoRepository;
import it.unibs.ingsoft.v2.persistence.api.ICredenzialiRepository;
import it.unibs.ingsoft.v2.persistence.impl.FileBachecaRepository;
import it.unibs.ingsoft.v2.persistence.impl.FileCatalogoRepository;
import it.unibs.ingsoft.v2.persistence.impl.FileCredenzialiRepository;
import it.unibs.ingsoft.v2.presentation.controller.AuthController;
import it.unibs.ingsoft.v2.presentation.controller.ConfiguratoreController;
import it.unibs.ingsoft.v2.presentation.controller.PropostaController;
import it.unibs.ingsoft.v2.presentation.view.cli.ConsoleUI;
import it.unibs.ingsoft.v2.presentation.view.contract.IAppView;
import it.unibs.ingsoft.v2.presentation.view.contract.OperationCancelledException;

import java.nio.file.Path;
import java.util.Scanner;

/**
 * Radice di composizione: istanzia la persistenza, i servizi e i controller/UI,
 * quindi esegue il loop principale dell'applicazione.
 */
public final class Application {
    private static final Path DATA_CATALOGO = Path.of("data/v2", "catalogo.json");
    private static final Path DATA_UTENTI = Path.of("data/v2", "utenti.json");
    private static final Path DATA_PROPOSTE = Path.of("data/v2", "proposte.json");

    public void start() {
        ICatalogoRepository catalogoRepo = new FileCatalogoRepository(DATA_CATALOGO);
        ICredenzialiRepository credenzialiRepo = new FileCredenzialiRepository(DATA_UTENTI);
        IBachecaRepository propostaRepo = new FileBachecaRepository(DATA_PROPOSTE);

        AuthenticationService authService = new AuthenticationService(credenzialiRepo);
        CatalogoService catalogoService = new CatalogoService(catalogoRepo);
        PropostaService propostaService = new PropostaService(propostaRepo);

        IAppView ui = new ConsoleUI(new Scanner(System.in));
        AuthController authCtrl = new AuthController(ui, authService);
        PropostaController propostaController = new PropostaController(ui, propostaService);
        ConfiguratoreController configuratoreController;

        ui.header("Gestore Eventi - Versione 2 (solo configuratore)");
        while (true) {
            try {
                Configuratore configuratore = authCtrl.loginConfiguratore();
                ui.stampa("Benvenuto, " + configuratore.getUsername() + "!");
                ui.newLine();

                configuratoreController = new ConfiguratoreController(configuratore, ui, catalogoService, propostaController);
                configuratoreController.run();

                propostaService.clearProposteValide();

                ui.stampa("Logout effettuato.");
                ui.newLine();
            } catch (OperationCancelledException e) {
                ui.stampaInfo("Operazione annullata. Uscita dall'applicazione.");
                return;
            }

            try {
                if (!ui.acquisisciSiNo("Vuoi accedere di nuovo?"))
                    return;
            } catch (OperationCancelledException e) {
                ui.stampaInfo("Operazione annullata. Uscita dall'applicazione.");
                return;
            }
        }
    }
}

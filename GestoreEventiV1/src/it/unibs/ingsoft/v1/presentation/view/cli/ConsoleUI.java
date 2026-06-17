package it.unibs.ingsoft.v1.presentation.view.cli;

import it.unibs.ingsoft.v1.domain.Campo;
import it.unibs.ingsoft.v1.domain.Categoria;
import it.unibs.ingsoft.v1.domain.TipoDato;
import it.unibs.ingsoft.v1.presentation.view.contract.IAppView;
import it.unibs.ingsoft.v1.presentation.view.contract.OperationCancelledException;

import java.io.Console;
import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.IntStream;

/**
 * Implementazione console (stdin/stdout) di {@link IAppView}.
 *
 * <p>Regole UX applicate:
 * <ul>
 *   <li>Ogni stringa letta verifica le parole chiave CANCEL_KEYWORD / BACK_KEYWORD e lancia l'eccezione corrispondente.</li>
 *   <li>La validazione è inline (campo per campo), mai rinviata alla fine del form.</li>
 *   <li>L'acquisizione a batch ({@code acquisisciListaNomi}) mostra un contatore progressivo,
 *       rileva duplicati inline e richiede una fase di riepilogo/conferma prima di restituire.</li>
 *   <li>L'input della password usa {@code System.console().readPassword()} quando disponibile.</li>
 * </ul>
 * </p>
 */
public final class ConsoleUI implements IAppView {
    public static final String CANCEL_KEYWORD = "annulla";

    /**
     * Messaggio di aiuto mostrato all'inizio di ogni form che accetta testo libero.
     */
    public static final String HINT_ANNULLA =
            "Digita '" + CANCEL_KEYWORD + "' per annullare.";

    private static final String SEPARATORE = "-".repeat(60);
    private static final String SEPARATORE_DOPPIO = "=".repeat(60);

    private final Scanner scanner;

    public ConsoleUI(Scanner scanner) {
        this.scanner = scanner;
    }

    @Override
    public void stampa(String testo) {
        System.out.println(testo);
    }

    @Override
    public void newLine() {
        System.out.println();
    }

    @Override
    public void header(String titolo) {
        newLine();
        System.out.println(SEPARATORE_DOPPIO);
        System.out.println("  " + titolo.toUpperCase());
        System.out.println(SEPARATORE_DOPPIO);
    }

    @Override
    public void stampaSezione(String titolo) {
        newLine();
        System.out.println("-- " + titolo + " " + "-".repeat(Math.max(0, 56 - titolo.length())));
    }

    @Override
    public void stampaCampi(List<Campo> campi) {
        if (campi.isEmpty()) {
            stampa("    (nessun campo)");
            return;
        }
        for (Campo c : campi)
            stampa("  - " + c);
    }

    @Override
    public void stampaCategorie(List<Categoria> categorie) {
        if (categorie.isEmpty()) {
            stampa("  (nessuna categoria)");
            return;
        }
        for (Categoria cat : categorie) {
            stampa("  - " + cat.getNome());
            for (Campo c : cat.getCampiSpecifici())
                stampa("      - " + c);
        }
    }

    @Override
    public void stampaCategorieDettaglio(Map<String, List<String>> categorieConCampi) {
        if (categorieConCampi.isEmpty()) {
            stampa("    (nessuna categoria)");
            return;
        }
        for (Map.Entry<String, List<String>> entry : categorieConCampi.entrySet()) {
            stampa("    - " + entry.getKey());
            if (entry.getValue().isEmpty())
                stampa("          (nessun campo specifico)");
            else
                entry.getValue().forEach(c -> stampa("          - " + c));
        }
    }

    @Override
    public void pausa() {
        System.out.print("Premere INVIO per continuare...");
        scanner.nextLine();
    }

    @Override
    public void stampaSuccesso(String msg) {
        stampa("  OK | " + msg);
    }

    @Override
    public void stampaErrore(String msg) {
        stampa("  !! | " + msg);
    }

    @Override
    public void stampaAvviso(String msg) {
        stampa("  /!\\  | " + msg);
    }

    @Override
    public void stampaInfo(String msg) {
        stampa("  (i)  | " + msg);
    }

    @Override
    public void pausaConSpaziatura() {
        IAppView.super.pausaConSpaziatura();
    }

    @Override
    public void stampaMenu(String titolo, String[] lista, String uscitaLabel) {
        if (!titolo.isBlank())
            header(titolo);

        if (lista.length == 0)
            return;

        IntStream.range(0, lista.length)
                .forEach(i -> stampa((i + 1) + ") " + lista[i]));

        stampa("0) " + uscitaLabel);
        newLine();
    }

    @Override
    public void stampaMenu(String titolo, String[] lista) {
        stampaMenu(titolo, lista, "Torna");
    }

    /**
     * Legge una riga da stdin, la esegue il trim e verifica le parole chiave di annullamento/indietro.
     *
     * @throws OperationCancelledException se l'input trimmed corrisponde a {@link #CANCEL_KEYWORD} (case-insensitive)
     */
    @Override
    public String acquisisciStringa(String prompt) {
        System.out.print(prompt);
        String line = scanner.nextLine();
        String trimmed = (line == null) ? "" : line.trim();

        if (CANCEL_KEYWORD.equalsIgnoreCase(trimmed)) throw new OperationCancelledException();

        return trimmed;
    }

    @Override
    public String acquisisciStringaConValidazione(String prompt,
                                                  Predicate<String> validatore,
                                                  String messaggioErrore) {
        while (true) {
            String val = acquisisciStringa(prompt);
            if (validatore.test(val)) return val;
            stampaErrore(messaggioErrore);
        }
    }

    @Override
    public String acquisisciPassword(String prompt) {
        Console console = System.console();
        if (console != null) {
            char[] pwd = console.readPassword(prompt);
            String value = pwd != null ? new String(pwd) : "";
            String trimmed = value.trim();

            if (CANCEL_KEYWORD.equalsIgnoreCase(trimmed)) throw new OperationCancelledException();

            return value;
        }

        return acquisisciStringa(prompt);
    }

    @Override
    public int acquisisciIntero(String prompt, int min, int max) {
        while (true) {
            String s = acquisisciStringa(prompt);
            try {
                int v = Integer.parseInt(s);

                if (v < min || v > max) {
                    stampa("Inserisci un numero tra " + min + " e " + max + ".");
                    continue;
                }

                return v;
            } catch (NumberFormatException e) {
                stampa("Inserisci un intero valido.");
            }
        }
    }

    @Override
    public boolean acquisisciSiNo(String prompt) {
        while (true) {
            String s = acquisisciStringa(prompt + " (s/n): ").toLowerCase();
            if (s.equals("s") || s.equals("si") || s.equals("sì"))
                return true;
            if (s.equals("n") || s.equals("no"))
                return false;

            stampa("Rispondi con s/n.");
        }
    }

    @Override
    public TipoDato acquisisciTipoDato(String prompt) {
        TipoDato[] valori = TipoDato.values();
        stampa(prompt);
        for (int i = 0; i < valori.length; i++)
            stampa("  " + (i + 1) + ") " + valori[i]);
        newLine();

        int choice = acquisisciIntero("Scelta: ", 1, valori.length);
        return valori[choice - 1];
    }

    /**
     * Raccoglie interattivamente una lista di nomi:
     * <ul>
     *   <li>Il prompt mostra un contatore progressivo ({@code [N] > }).</li>
     *   <li>Rilevamento duplicati case-insensitive — i duplicati sono segnalati e ignorati.</li>
     *   <li>Una riga vuota termina l'inserimento.</li>
     *   <li>Fase di riepilogo/conferma prima di restituire.</li>
     *   <li>Se l'utente digita la parola chiave di annullamento, viene lanciata {@link OperationCancelledException}.</li>
     * </ul>
     */
    @Override
    public List<String> acquisisciListaNomi(String titolo) {
        while (true) {
            stampa(titolo);
            stampaInfo("Riga vuota per terminare. " + HINT_ANNULLA);
            newLine();

            List<String> list = new ArrayList<>();

            while (true) {
                System.out.print("[" + list.size() + "] > ");
                String line = scanner.nextLine();
                String trimmed = (line == null) ? "" : line.trim();

                if (CANCEL_KEYWORD.equalsIgnoreCase(trimmed)) throw new OperationCancelledException();

                if (trimmed.isEmpty()) break;

                boolean duplicato = list.stream().anyMatch(n -> n.equalsIgnoreCase(trimmed));
                if (duplicato) {
                    stampaAvviso("'" + trimmed + "' già presente nella lista, ignorato.");
                    continue;
                }

                list.add(trimmed);
            }

            if (list.isEmpty()) {
                stampaAvviso("Nessun nome inserito.");
                if (!acquisisciSiNo("Vuoi riprovare?")) return list;
                newLine();
                continue;
            }

            String riepilogo = String.join(", ", list);
            stampaInfo(list.size() + " element" + (list.size() == 1 ? "o" : "i") +
                    " inserit" + (list.size() == 1 ? "o" : "i") + ": " + riepilogo);

            if (acquisisciSiNo("Confermare?")) return list;

            newLine();
        }
    }

    @Override
    public <T> Optional<T> selezionaElemento(String prompt, List<T> elementi) {
        if (elementi.isEmpty()) {
            stampa("  (nessun elemento disponibile)");
            return Optional.empty();
        }

        stampa(prompt);
        for (int i = 0; i < elementi.size(); i++)
            stampa("  " + (i + 1) + ") " + elementi.get(i));
        stampa("  0) Annulla");
        newLine();

        try {
            int choice = acquisisciIntero("Scelta: ", 0, elementi.size());
            return choice == 0 ? Optional.empty() : Optional.of(elementi.get(choice - 1));
        } catch (OperationCancelledException e) {
            return Optional.empty();
        }
    }

    @Override
    public <T> Optional<T> selezionaElementoConInfo(String prompt, List<T> elementi,
                                                    Function<T, String> infoMapper) {
        if (elementi.isEmpty()) {
            stampa("  (nessun elemento disponibile)");
            return Optional.empty();
        }

        stampa(prompt);
        for (int i = 0; i < elementi.size(); i++)
            stampa("  " + (i + 1) + ") " + elementi.get(i) +
                    "  [" + infoMapper.apply(elementi.get(i)) + "]");
        stampa("  0) Annulla");
        newLine();

        try {
            int choice = acquisisciIntero("Scelta: ", 0, elementi.size());
            return choice == 0 ? Optional.empty() : Optional.of(elementi.get(choice - 1));
        } catch (OperationCancelledException e) {
            return Optional.empty();
        }
    }
}

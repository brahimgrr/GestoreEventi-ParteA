package it.unibs.ingsoft.v5.application;

import it.unibs.ingsoft.v5.domain.Configuratore;
import it.unibs.ingsoft.v5.domain.Credenziali;
import it.unibs.ingsoft.v5.domain.Fruitore;
import it.unibs.ingsoft.v5.persistence.api.ICredenzialiRepository;

import java.util.Objects;
import java.util.Optional;

/**
 * Gestisce autenticazione e registrazione di configuratori e fruitori.
 *
 * <p>Il primo accesso usa le credenziali predefinite ({@code config/config}).
 * Dopo il login con tali credenziali, il controller forza la registrazione
 * di credenziali personali prima di consentire qualsiasi operazione.</p>
 */
public final class AuthenticationService {
    public static final String USERNAME_PREDEFINITO = "config";
    public static final String PASSWORD_PREDEFINITA = "config";

    private static final int MIN_USERNAME_LENGTH = 3;
    private static final int MIN_PASSWORD_LENGTH = 4;

    private final ICredenzialiRepository repo;

    /**
     * @pre repo   != null
     */
    public AuthenticationService(ICredenzialiRepository repo) {
        this.repo = Objects.requireNonNull(repo);
    }

    private static void validaCredenziali(String username, String password) {
        if (username == null || username.isBlank())
            throw new IllegalArgumentException("Username non valido.");

        if (password == null || password.isBlank())
            throw new IllegalArgumentException("Password non valida.");

        if (username.length() < MIN_USERNAME_LENGTH)
            throw new IllegalArgumentException(
                    "Lo username deve avere almeno " + MIN_USERNAME_LENGTH + " caratteri.");
        if (password.length() < MIN_PASSWORD_LENGTH)
            throw new IllegalArgumentException(
                    "La password deve avere almeno " + MIN_PASSWORD_LENGTH + " caratteri.");
    }

    private Credenziali credenziali() {
        return repo.get();
    }

    /**
     * Tenta il login con le credenziali fornite.
     *
     * @return il configuratore autenticato, o empty se le credenziali non sono valide
     */
    public Optional<Configuratore> login(String username, String password) {
        if (username == null || password == null)
            return Optional.empty();

        // Le credenziali predefinite condivise rimangono disponibili per i flussi di primo accesso.
        if (USERNAME_PREDEFINITO.equals(username) &&
                PASSWORD_PREDEFINITA.equals(password))
            return Optional.of(new Configuratore(USERNAME_PREDEFINITO));

        String key = username.trim().toLowerCase();
        String stored = credenziali().getConfiguratori().get(key);
        if (stored != null && stored.equals(password))
            return Optional.of(new Configuratore(username));

        return Optional.empty();
    }

    /**
     * Tenta il login di un fruitore.
     *
     * @return il fruitore autenticato, o empty se le credenziali non sono valide
     */
    public Optional<Fruitore> loginFruitore(String username, String password) {
        if (username == null || password == null)
            return Optional.empty();

        String key = username.trim().toLowerCase();
        String stored = credenziali().getFruitori().get(key);
        if (stored != null && stored.equals(password))
            return Optional.of(new Fruitore(username));

        return Optional.empty();
    }

    /**
     * Registra un nuovo configuratore con le credenziali personali.
     *
     * @throws IllegalArgumentException se le credenziali sono riservate, duplicate o troppo corte
     */
    public Configuratore registraNuovoConfiguratore(String username, String password) {
        validaNuovoAccount(username, password);

        String normalized = username.trim();
        credenziali().addConfiguratore(normalized, password);
        repo.save();
        return new Configuratore(normalized);
    }

    /**
     * Registra un nuovo fruitore con le credenziali fornite.
     *
     * @throws IllegalArgumentException se le credenziali sono riservate, duplicate o troppo corte
     * @post esisteUsername(username)
     */
    public Fruitore registraNuovoFruitore(String username, String password) {
        validaNuovoAccount(username, password);

        String normalized = username.trim();
        credenziali().addFruitore(normalized, password);
        repo.save();
        return new Fruitore(normalized);
    }

    private void validaNuovoAccount(String username, String password) {
        validaCredenziali(username, password);

        if (USERNAME_PREDEFINITO.equalsIgnoreCase(username))
            throw new IllegalArgumentException("Lo username \"" + username + "\" è riservato.");

        if (esisteUsername(username))
            throw new IllegalArgumentException("Esiste già un utente (configuratore o fruitore) con username \"" + username + "\".");
    }

    /**
     * Restituisce true se un account con questo username è già registrato (in qualsiasi ruolo).
     */
    public boolean esisteUsername(String username) {
        if (username == null) return false;
        String u = username.trim().toLowerCase();
        return credenziali().getConfiguratori().containsKey(u) ||
                credenziali().getFruitori().containsKey(u);
    }
}

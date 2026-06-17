package it.unibs.ingsoft.v1.application;

import it.unibs.ingsoft.v1.domain.Configuratore;
import it.unibs.ingsoft.v1.domain.Credenziali;
import it.unibs.ingsoft.v1.persistence.api.ICredenzialiRepository;

import java.util.Objects;
import java.util.Optional;

/**
 * Gestisce l'autenticazione e la registrazione del configuratore.
 *
 * <p>Il primo accesso usa le credenziali predefinite (config/config).
 * Dopo il login con tali credenziali, il controller forza la scelta
 * di credenziali personali prima di qualsiasi altra operazione.</p>
 *
 * <p>Invariante: {@code repo != null}.</p>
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
     * @return il configuratore autenticato, o {@link Optional#empty()} se le credenziali non sono valide
     */
    public Optional<Configuratore> login(String username, String password) {
        if (username == null || password == null)
            return Optional.empty();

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
     * Registra un nuovo configuratore con credenziali personali.
     *
     * @throws IllegalArgumentException se le credenziali sono riservate, duplicate o troppo corte
     * @pre username != null &amp;&amp; password != null
     * @post esisteUsername(username.trim ())
     */
    public Configuratore registraNuovoConfiguratore(String username, String password) {
        validaNuovoAccount(username, password);

        String normalized = username.trim();
        credenziali().addConfiguratore(normalized, password);
        repo.save();
        return new Configuratore(normalized);
    }

    private void validaNuovoAccount(String username, String password) {
        validaCredenziali(username, password);

        if (USERNAME_PREDEFINITO.equalsIgnoreCase(username))
            throw new IllegalArgumentException("Lo username \"" + username + "\" è riservato.");

        if (esisteUsername(username))
            throw new IllegalArgumentException("Esiste già un utente (configuratore o fruitore) con username \"" + username + "\".");
    }

    /**
     * Restituisce {@code true} se esiste già un account con questo username.
     */
    public boolean esisteUsername(String username) {
        if (username == null) return false;
        String u = username.trim().toLowerCase();
        return credenziali().getConfiguratori().containsKey(u);
    }
}

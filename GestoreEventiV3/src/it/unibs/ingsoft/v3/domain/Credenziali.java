package it.unibs.ingsoft.v3.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * DTO per le credenziali degli utenti (configuratori e fruitori).
 * La sicurezza è esplicitamente fuori ambito per la specifica del progetto.
 *
 * <p>Invariante: {@code configuratori != null}, {@code fruitori != null}</p>
 */
public final class Credenziali {
    private final Map<String, String> configuratori;
    private final Map<String, String> fruitori;

    public Credenziali() {
        this.configuratori = new HashMap<>();
        this.fruitori = new HashMap<>();
    }

    /**
     * Factory di deserializzazione Jackson.
     */
    @JsonCreator
    public static Credenziali fromJson(
            @JsonProperty("configuratori") Map<String, String> configuratori,
            @JsonProperty("fruitori") Map<String, String> fruitori) {
        Credenziali d = new Credenziali();
        if (configuratori != null)
            d.configuratori.putAll(configuratori);
        if (fruitori != null)
            d.fruitori.putAll(fruitori);
        return d;
    }

    public Map<String, String> getConfiguratori() {
        return Collections.unmodifiableMap(configuratori);
    }

    /**
     * Aggiunge (o sovrascrive) le credenziali di un configuratore.
     *
     * @pre username != null &amp;&amp; !username.isBlank()
     * @pre password != null
     */
    public void addConfiguratore(String username, String password) {
        configuratori.put(username.trim().toLowerCase(), password);
    }

    public Map<String, String> getFruitori() {
        return Collections.unmodifiableMap(fruitori);
    }

    /**
     * Aggiunge (o sovrascrive) le credenziali di un fruitore.
     *
     * @pre username != null &amp;&amp; !username.isBlank()
     * @pre password != null
     */
    public void addFruitore(String username, String password) {
        fruitori.put(username.trim().toLowerCase(), password);
    }
}

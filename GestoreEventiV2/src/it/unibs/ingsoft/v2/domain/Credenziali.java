package it.unibs.ingsoft.v2.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * DTO per le credenziali degli utenti.
 * La sicurezza è esplicitamente fuori ambito per la specifica del progetto.
 *
 * <p>Invariante: {@code configuratori != null}</p>
 */
public final class Credenziali {
    private final Map<String, String> configuratori;

    public Credenziali() {
        this.configuratori = new HashMap<>();
    }

    /**
     * Factory di deserializzazione Jackson.
     */
    @JsonCreator
    public static Credenziali fromJson(
            @JsonProperty("configuratori") Map<String, String> configuratori) {
        Credenziali d = new Credenziali();
        if (configuratori != null)
            d.configuratori.putAll(configuratori);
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
}

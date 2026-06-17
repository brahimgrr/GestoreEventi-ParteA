package it.unibs.ingsoft.v2.domain;

/**
 * Classe base astratta per tutti gli utenti dell'applicazione.
 *
 * <p>Invariante: {@code username != null && !username.isBlank()}</p>
 */
public abstract class Persona {
    private final String username;

    /**
     * @throws IllegalArgumentException se lo username è null o vuoto
     * @pre username != null &amp;&amp; !username.isBlank()
     * @post getUsername().equals(username.trim ())
     * @post !getUsername().isBlank()
     */
    protected Persona(String username) {
        if (username == null || username.isBlank())
            throw new IllegalArgumentException("Lo username non può essere vuoto.");
        this.username = username.trim();
    }

    public String getUsername() {
        return username;
    }

    /**
     * Due istanze di {@code Persona} sono uguali se e solo se hanno lo stesso tipo concreto
     * e lo stesso username. Il confronto usa {@code getClass()} (non {@code instanceof})
     * deliberatamente: un {@code Configuratore} e un {@code Fruitore} con lo stesso username
     * sono entità distinte, poiché rappresentano ruoli utente diversi.
     */
    @Override
    public final boolean equals(Object o) {
        if (this == o)
            return true;

        if (o == null || this.getClass() != o.getClass())
            return false;

        Persona persona = (Persona) o;
        return username.equals(persona.username);
    }

    @Override
    public final int hashCode() {
        return username.hashCode();
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[" + username + "]";
    }
}

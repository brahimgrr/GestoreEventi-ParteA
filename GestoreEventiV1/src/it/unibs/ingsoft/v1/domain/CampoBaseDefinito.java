package it.unibs.ingsoft.v1.domain;

/**
 * Enumerazione degli otto campi base fissi definiti dalla specifica.
 * Ogni costante definisce il nome canonico del campo e il tipo di dato atteso.
 */
public enum CampoBaseDefinito {
    TITOLO("Titolo", TipoDato.STRINGA),
    NUMERO_PARTECIPANTI("Numero di partecipanti", TipoDato.INTERO),
    TERMINE_ISCRIZIONE("Termine ultimo di iscrizione", TipoDato.DATA),
    LUOGO("Luogo", TipoDato.STRINGA),
    DATA("Data", TipoDato.DATA),
    ORA("Ora", TipoDato.ORA),
    QUOTA_INDIVIDUALE("Quota individuale", TipoDato.DECIMALE),
    DATA_CONCLUSIVA("Data conclusiva", TipoDato.DATA);

    private final String nomeCampo;
    private final TipoDato tipoDato;

    CampoBaseDefinito(String nomeCampo, TipoDato tipoDato) {
        this.nomeCampo = nomeCampo;
        this.tipoDato = tipoDato;
    }

    /**
     * Ricerca per nome senza distinzione tra maiuscole e minuscole; restituisce {@code null} se non trovato.
     */
    public static CampoBaseDefinito fromNome(String nome) {
        if (nome == null) return null;
        for (CampoBaseDefinito c : values())
            if (c.nomeCampo.equalsIgnoreCase(nome.trim()))
                return c;
        return null;
    }

    /**
     * Restituisce {@code true} se {@code nome} corrisponde a un campo base fisso (case-insensitive).
     */
    public static boolean isNomeFisso(String nome) {
        return fromNome(nome) != null;
    }

    public String getNomeCampo() {
        return nomeCampo;
    }

    public TipoDato getTipoDato() {
        return tipoDato;
    }

    /**
     * Converte questa costante in un'istanza di {@link Campo}.
     * I campi base sono sempre obbligatori ({@code obbligatorio = true}).
     */
    public Campo toCampo() {
        return new Campo(nomeCampo, TipoCampo.BASE, tipoDato, true);
    }
}

package it.unibs.ingsoft.v3.domain;

import java.time.Clock;
import java.time.format.DateTimeFormatter;

/**
 * Costanti globali dell'applicazione: formati di data/ora, clock e nomi canonici dei campi.
 *
 * <p>Invariante: questa classe non è istanziabile.</p>
 */
public final class AppConstants {
    public static final String DATE_FORMAT_LABEL = "dd/MM/yyyy";
    public static final String TIME_FORMAT_LABEL = "HH:mm";
    public static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern(DATE_FORMAT_LABEL);
    public static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern(TIME_FORMAT_LABEL);
    public static final String CAMPO_TITOLO = "Titolo";
    public static final String CAMPO_TERMINE_ISCRIZIONE = "Termine ultimo di iscrizione";
    public static final String CAMPO_DATA = "Data";
    public static final String CAMPO_DATA_CONCLUSIVA = "Data conclusiva";
    public static final String CAMPO_ORA = "Ora";
    public static final String CAMPO_LUOGO = "Luogo";
    public static final String CAMPO_QUOTA = "Quota individuale";
    public static final String CAMPO_NUM_PARTECIPANTI = "Numero di partecipanti";
    public static Clock clock = Clock.systemDefaultZone();

    private AppConstants() {
    }
}

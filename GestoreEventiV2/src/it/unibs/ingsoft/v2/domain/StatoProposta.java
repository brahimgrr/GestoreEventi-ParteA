package it.unibs.ingsoft.v2.domain;

/**
 * Macchina a stati delle proposte.
 *
 * <pre>
 *   BOZZA ──→ VALIDA ──→ APERTA (terminale)
 * </pre>
 */
public enum StatoProposta {
    BOZZA {
        @Override
        public boolean canTransitionTo(StatoProposta next) {
            return next == VALIDA;
        }
    },
    VALIDA {
        @Override
        public boolean canTransitionTo(StatoProposta next) {
            return next == APERTA || next == BOZZA;
        }
    },
    APERTA {
        @Override
        public boolean canTransitionTo(StatoProposta next) {
            return false;
        }
    };

    public abstract boolean canTransitionTo(StatoProposta next);
}

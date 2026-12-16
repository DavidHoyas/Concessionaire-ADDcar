package es.etg.daw.dawes.addcar.coche.domain.error;

import es.etg.daw.dawes.addcar.common.domain.error.EntityNotFoundException;

public class CocheNotFoundException extends EntityNotFoundException {

    private static final String ENTIDAD = "Coche";

    public CocheNotFoundException() {
        super(ENTIDAD);
    }

    public CocheNotFoundException(int id) {
        super(ENTIDAD, id);
    }
}
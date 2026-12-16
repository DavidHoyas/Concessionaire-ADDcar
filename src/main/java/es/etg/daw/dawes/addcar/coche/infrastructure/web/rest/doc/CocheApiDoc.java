package es.etg.daw.dawes.addcar.coche.infrastructure.web.rest.doc;

public final class CocheApiDoc {

    private CocheApiDoc() {
    }

    public static final String TAG_NAME = "Coches";
    public static final String TAG_DESCRIPTION = "Endpoints para consultar, registrar, actualizar y eliminar coches del concesionario";

    public static final String HTTP_200 = "200";
    public static final String HTTP_201 = "201";
    public static final String HTTP_204 = "204";
    public static final String HTTP_400 = "400";
    public static final String HTTP_404 = "404";
    public static final String HTTP_500 = "500";

    public static final String PROBLEM_JSON = "application/problem+json";

    public static final String CREATE_SUMMARY = "Crear un coche";
    public static final String CREATE_DESCRIPTION = "Registra un nuevo coche en el catálogo y devuelve su representación. "
            + "La cabecera Location apunta al recurso creado.";
    public static final String CREATE_201 = "Coche creado correctamente";

    public static final String LIST_SUMMARY = "Listar todos los coches";
    public static final String LIST_DESCRIPTION = "Devuelve el listado completo de coches del concesionario (vacío si no hay ninguno).";
    public static final String LIST_200 = "Listado de coches";

    public static final String GET_SUMMARY = "Obtener un coche por ID";
    public static final String GET_DESCRIPTION = "Devuelve el coche identificado por su ID.";
    public static final String GET_200 = "Coche encontrado";

    public static final String DELETE_SUMMARY = "Eliminar un coche";
    public static final String DELETE_DESCRIPTION = "Elimina el coche identificado por su ID.";
    public static final String DELETE_204 = "Coche eliminado correctamente";

    public static final String UPDATE_SUMMARY = "Actualizar un coche existente";
    public static final String UPDATE_DESCRIPTION = "Modifica todos los datos de un coche identificado por su ID y devuelve su representación actualizada.";
    public static final String UPDATE_200 = "Coche actualizado correctamente";

    public static final String RESPONSE_400 = "Datos de entrada inválidos";
    public static final String RESPONSE_404 = "Coche no encontrado";
    public static final String RESPONSE_500 = "Error interno del servidor";

    public static final String PARAM_ID_DESCRIPTION = "Identificador del coche";
    public static final String PARAM_ID_EXAMPLE = "1";
}
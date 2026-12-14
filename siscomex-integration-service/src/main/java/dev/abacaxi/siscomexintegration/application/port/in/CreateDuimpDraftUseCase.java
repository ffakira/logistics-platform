package dev.abacaxi.siscomexintegration.application.port.in;

/**
 * Defines the application operation for creating a DUIMP draft in Siscomex.
 *
 * <p>The request follows the {@code DuimpCover} contract defined by the
 * <a href="https://docs.portalunico.siscomex.gov.br/api/dimp/intervenientes-privados.json">
 * official Siscomex IMPEXP API specification</a>.
 */
public interface CreateDuimpDraftUseCase {

    /**
     * Creates a DUIMP draft using the supplied JSON request.
     *
     * @param requestBody JSON representation of the Siscomex {@code DuimpCover}
     *                    request
     * @return the JSON response returned by Siscomex, including the DUIMP
     *         identification when creation succeeds
     * @throws IllegalArgumentException if the request body is null or blank
     */
    String create(String requestBody);
}

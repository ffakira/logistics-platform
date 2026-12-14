package dev.abacaxi.siscomexintegration.application.port.out;

/**
 * Outbound port for operations supported by the Siscomex DUIMP API.
 *
 * <p>Operations use the IMPEXP role and follow the
 * <a href="https://docs.portalunico.siscomex.gov.br/api/dimp/intervenientes-privados.json">
 * official Siscomex IMPEXP API specification</a>.
 */
public interface SiscomexDuimpPort {

    String findRegisteredDuimp(
            String declarationNumber,
            String version
    );

    String getDuimpModel(
            String declarationNumber,
            String version
    );

    String getDuimpItemsModel(
            String declarationNumber,
            String version
    );

    String getDuimpRegistrationModel(
            String declarationNumber,
            String version
    );

    String requestDiagnostic(
            String declarationNumber,
            String version
    );

    String getDiagnostic(
            String declarationNumber,
            String version
    );

    String requestRegistration(
            String declarationNumber,
            String version,
            String requestBody
    );

    /**
     * Creates a DUIMP draft in Siscomex.
     *
     * <p>External operation: {@code POST /duimp-api/api/ext/duimp}.
     *
     * @param requestBody JSON representation of the Siscomex {@code DuimpCover}
     *                    request
     * @return the JSON response containing the created DUIMP identification
     */
    String createDuimpDraft(String requestBody);
}

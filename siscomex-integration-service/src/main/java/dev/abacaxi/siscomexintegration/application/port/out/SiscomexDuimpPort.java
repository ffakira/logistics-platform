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
            String version,
            int initialItem,
            int pageSize
    );

    String getDuimpRegistrationModel(
            String declarationNumber,
            String version
    );

    String requestDiagnostic(
            String declarationNumber,
            String version,
            String requestBody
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

    String createRetification(
            String declarationNumber,
            String version,
            String requestBody
    );

    String updateDuimp(
            String declarationNumber,
            String version,
            String requestBody
    );

    String deleteDuimp(
            String declarationNumber,
            String version
    );

    String getCalculatedValues(
            String declarationNumber,
            String version
    );

    String getDuimpItems(
            String declarationNumber,
            String version,
            int initialItem,
            int pageSize
    );

    String getDuimpItem(
            String declarationNumber,
            String version,
            String itemNumber
    );

    String saveDuimpItems(
            String declarationNumber,
            String version,
            String requestBody
    );

    String updateDuimpItems(
            String declarationNumber,
            String version,
            String requestBody
    );

    String deleteDuimpItem(
            String declarationNumber,
            String version,
            String itemNumber
    );

    String getCalculatedItemValues(
            String declarationNumber,
            String version,
            String itemNumber
    );

    String unlockDiagnostic(
            String declarationNumber,
            String version
    );

    String getDocumentTypesByOperation(String operationType);

    String getDocumentTypeKeywords(String documentTypeId);
}

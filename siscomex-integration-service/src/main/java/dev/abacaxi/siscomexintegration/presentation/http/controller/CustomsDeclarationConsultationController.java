package dev.abacaxi.siscomexintegration.presentation.http.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpStatusCodeException;

import dev.abacaxi.siscomexintegration.application.exception.CustomsDeclarationNotFoundException;
import dev.abacaxi.siscomexintegration.application.port.in.ConsultCustomsDeclarationUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.CreateDuimpDraftUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.DeleteDuimpItemUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.GetDuimpItemsModelUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.GetDuimpModelUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.GetDuimpRegistrationModelUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.SaveDuimpItemsUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.UpdateDuimpItemsUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.UpdateDuimpUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;

/**
 * REST controller for customs declaration consultation and Siscomex DUIMP
 * operations.
 *
 * <p>Exposes application-level endpoints for:
 * <ul>
 *     <li>Consulting customs declarations stored by the application.</li>
 *     <li>Creating DUIMP drafts and rectifications through the Siscomex IMPEXP API.</li>
 *     <li>Retrieving DUIMP models and registration models.</li>
 *     <li>Consulting registered DUIMPs, their items and calculated values.</li>
 *     <li>Requesting, retrieving and unlocking DUIMP diagnostic processing.</li>
 *     <li>Updating DUIMP general data and item information.</li>
 *     <li>Deleting DUIMP drafts and individual draft items.</li>
 *     <li>Requesting DUIMP registration in Siscomex.</li>
 *     <li>Retrieving E-Docex document types and their associated keywords.</li>
 * </ul>
 *
 * <p>All endpoints require an authenticated service user.
 *
 * <p>Official Siscomex API specification:
 * <a href="https://docs.portalunico.siscomex.gov.br/api/dimp/intervenientes-privados.json">
 * Siscomex IMPEXP - Intervenientes Privados
 * </a>
 */
@RestController
@RequestMapping("/api/customs-declarations")
@PreAuthorize("@serviceAuthorization.isUser(authentication)")
public class CustomsDeclarationConsultationController {

    private final ConsultCustomsDeclarationUseCase consultCustomsDeclaration;
    private final CreateDuimpDraftUseCase createDuimpDraft;
    private final GetDuimpModelUseCase getDuimpModel;
    private final GetDuimpItemsModelUseCase getDuimpItemsModel;
    private final GetDuimpRegistrationModelUseCase getDuimpRegistrationModel;
    private final SaveDuimpItemsUseCase saveDuimpItems;
    private final UpdateDuimpItemsUseCase updateDuimpItems;
    private final SiscomexDuimpPort siscomexDuimpPort;
    private final UpdateDuimpUseCase updateDuimp;
    private final DeleteDuimpItemUseCase deleteDuimpItem;

    public CustomsDeclarationConsultationController(
            ConsultCustomsDeclarationUseCase consultCustomsDeclaration,
            CreateDuimpDraftUseCase createDuimpDraft,
            GetDuimpModelUseCase getDuimpModel,
            GetDuimpItemsModelUseCase getDuimpItemsModel,
            GetDuimpRegistrationModelUseCase getDuimpRegistrationModel,
            SaveDuimpItemsUseCase saveDuimpItems,
            UpdateDuimpItemsUseCase updateDuimpItems,
            SiscomexDuimpPort siscomexDuimpPort,
            UpdateDuimpUseCase updateDuimp,
            DeleteDuimpItemUseCase deleteDuimpItem
    ) {
        this.consultCustomsDeclaration = consultCustomsDeclaration;
        this.createDuimpDraft = createDuimpDraft;
        this.getDuimpModel = getDuimpModel;
        this.getDuimpItemsModel = getDuimpItemsModel;
        this.getDuimpRegistrationModel = getDuimpRegistrationModel;
        this.saveDuimpItems = saveDuimpItems;
        this.updateDuimpItems = updateDuimpItems;
        this.siscomexDuimpPort = siscomexDuimpPort;
        this.updateDuimp = updateDuimp;
        this.deleteDuimpItem = deleteDuimpItem;
    }

    /**
     * Consults a customs declaration managed by the application.
     *
     * @param id internal customs declaration identifier
     * @param version declaration version
     * @return HTTP 200 with the declaration JSON representation
     */
    @GetMapping("/{id}/consult")
    public ResponseEntity<String> consult(
            @PathVariable UUID id,
            @RequestParam String version
    ) {
        String response = consultCustomsDeclaration.consult(id, version);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

    /**
     * Creates a new DUIMP draft in Siscomex.
     *
     * <p>Corresponds to the Siscomex operation:
     * {@code POST /duimp-api/api/ext/duimp}.
     *
     * <p>The request body must follow the DUIMP cover schema defined in the
     * official Siscomex Swagger specification.
     *
     * @param requestBody JSON representation of the DUIMP cover
     * @return HTTP 201 with the Siscomex creation response
     */
    @PostMapping(
            value = "/siscomex/duimp",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> createDuimpDraft(
            @RequestBody String requestBody
    ) {
        String response = createDuimpDraft.create(requestBody);

        return ResponseEntity.status(HttpStatus.CREATED)
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

    /**
     * Retrieves the DUIMP model for a given declaration and version.
     *
     * @param number DUIMP number
     * @param version DUIMP version
     * @return HTTP 200 with the DUIMP model JSON
     */
    @GetMapping("/siscomex/model")
    public ResponseEntity<String> getModel(
            @RequestParam String number,
            @RequestParam String version
    ) {
        String response = getDuimpModel.getModel(number, version);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

    /**
     * Retrieves the item model for a DUIMP.
     *
     * <p>Supports pagination through the initial item number and page size.
     *
     * @param number DUIMP number
     * @param version DUIMP version
     * @param initialItem first item to retrieve (1-based)
     * @param pageSize maximum number of items to retrieve
     * @return HTTP 200 with the DUIMP item model JSON
     */
    @GetMapping("/siscomex/model/items")
    public ResponseEntity<String> getItemsModel(
            @RequestParam String number,
            @RequestParam String version,
            @RequestParam int initialItem,
            @RequestParam int pageSize
    ) {
        String response = getDuimpItemsModel.getModel(
                number,
                version,
                initialItem,
                pageSize
        );

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

    /**
     * Retrieves the registration model for a DUIMP.
     *
     * @param number DUIMP number
     * @param version DUIMP version
     * @return HTTP 200 with the registration model JSON
     */
    @GetMapping("/siscomex/model/registration")
    public ResponseEntity<String> getRegistrationModel(
            @RequestParam String number,
            @RequestParam String version
    ) {
        String response = getDuimpRegistrationModel.getModel(number, version);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

    /**
     * Requests diagnostic processing for a DUIMP.
     *
     * <p>The result is delivered asynchronously through a webhook.
     *
     * @param number DUIMP number
     * @param version DUIMP version
     * @param requestBody diagnostic request JSON
     * @return HTTP 202 Accepted with the Siscomex response
     */
    @PostMapping(
            value = "/siscomex/{number}/{version}/diagnostics",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> requestDiagnostic(
            @PathVariable String number,
            @PathVariable String version,
            @RequestBody String requestBody
    ) {
        String response = siscomexDuimpPort.requestDiagnostic(
                number,
                version,
                requestBody
        );

        return ResponseEntity.accepted()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

    /**
     * Retrieves diagnostic information associated with a DUIMP.
     *
     * @param number DUIMP number
     * @param version DUIMP version
     * @return HTTP 200 with the diagnostic JSON
     */
    @GetMapping("/siscomex/{number}/{version}/diagnostics")
    public ResponseEntity<String> getDiagnostic(
            @PathVariable String number,
            @PathVariable String version
    ) {
        String response = siscomexDuimpPort.getDiagnostic(number, version);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

    /**
     * Retrieves a registered DUIMP.
     *
     * <p>Availability depends on the declaration's current workflow state.
     *
     * @param number DUIMP number
     * @param version DUIMP version
     * @return HTTP 200 with the registered DUIMP JSON
     */
    @GetMapping("/siscomex/{number}/{version}")
    public ResponseEntity<String> getRegisteredDuimp(
            @PathVariable String number,
            @PathVariable String version
    ) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(siscomexDuimpPort.findRegisteredDuimp(number, version));
    }

    /**
     * Retrieves calculated values for a DUIMP.
     *
     * @param number DUIMP number
     * @param version DUIMP version
     * @return HTTP 200 with the calculated values JSON
     */
    @GetMapping("/siscomex/{number}/{version}/calculated-values")
    public ResponseEntity<String> getCalculatedValues(
            @PathVariable String number,
            @PathVariable String version
    ) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(siscomexDuimpPort.getCalculatedValues(number, version));
    }

    /**
     * Initially saves item data for a DUIMP draft.
     *
     * @param number DUIMP number
     * @param version DUIMP version
     * @param requestBody JSON representation of the items
     * @return HTTP 200 with the Siscomex response
     */
    @PostMapping(
            value = "/siscomex/{number}/{version}/items",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> saveDuimpItems(
            @PathVariable String number,
            @PathVariable String version,
            @RequestBody String requestBody
    ) {
        String response = saveDuimpItems.save(number, version, requestBody);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

    /**
     * Updates previously saved item data for a DUIMP draft.
     *
     * @param number DUIMP number
     * @param version DUIMP version
     * @param requestBody JSON representation of the items
     * @return HTTP 200 with the Siscomex response
     */
    @PutMapping(
            value = "/siscomex/{number}/{version}/items",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> updateDuimpItems(
            @PathVariable String number,
            @PathVariable String version,
            @RequestBody String requestBody
    ) {
        String response = updateDuimpItems.update(number, version, requestBody);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

    /**
     * Retrieves a paginated collection of items belonging to a DUIMP.
     *
     * @param number DUIMP number
     * @param version DUIMP version
     * @param initialItem first item to retrieve (defaults to 1)
     * @param pageSize maximum number of items to retrieve (defaults to 100)
     * @return HTTP 200 with the DUIMP items JSON
     */
    @GetMapping("/siscomex/{number}/{version}/items")
    public ResponseEntity<String> getDuimpItems(
            @PathVariable String number,
            @PathVariable String version,
            @RequestParam(defaultValue = "1") int initialItem,
            @RequestParam(defaultValue = "100") int pageSize
    ) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(siscomexDuimpPort.getDuimpItems(
                        number,
                        version,
                        initialItem,
                        pageSize
                ));
    }

    /**
     * Retrieves an individual item belonging to a DUIMP.
     *
     * @param number DUIMP number
     * @param version DUIMP version
     * @param itemNumber item number within the DUIMP
     * @return HTTP 200 with the requested item JSON
     */
    @GetMapping("/siscomex/{number}/{version}/items/{itemNumber}")
    public ResponseEntity<String> getDuimpItem(
            @PathVariable String number,
            @PathVariable String version,
            @PathVariable String itemNumber
    ) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(siscomexDuimpPort.getDuimpItem(
                        number,
                        version,
                        itemNumber
                ));
    }

    /**
     * Retrieves calculated values for an individual DUIMP item.
     *
     * @param number DUIMP number
     * @param version DUIMP version
     * @param itemNumber item number within the DUIMP
     * @return HTTP 200 with the item's calculated values JSON
     */
    @GetMapping("/siscomex/{number}/{version}/items/{itemNumber}/calculated-values")
    public ResponseEntity<String> getCalculatedItemValues(
            @PathVariable String number,
            @PathVariable String version,
            @PathVariable String itemNumber
    ) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(siscomexDuimpPort.getCalculatedItemValues(
                        number,
                        version,
                        itemNumber
                ));
    }

    /**
     * Updates general data for a DUIMP draft.
     *
     * @param number DUIMP number
     * @param version DUIMP version
     * @param requestBody updated DUIMP general data
     * @return HTTP 200 with the Siscomex response
     */
    @PutMapping(
            value = "/siscomex/{number}/{version}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> updateDuimp(
            @PathVariable String number,
            @PathVariable String version,
            @RequestBody String requestBody
    ) {
        String response = updateDuimp.update(number, version, requestBody);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

    /**
     * Deletes an item from a DUIMP draft.
     *
     * @param number DUIMP number
     * @param version DUIMP version
     * @param itemNumber item number
     * @return HTTP 200 with the Siscomex response
     */
    @DeleteMapping(
            value = "/siscomex/{number}/{version}/items/{itemNumber}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> deleteDuimpItem(
            @PathVariable String number,
            @PathVariable String version,
            @PathVariable String itemNumber
    ) {
        String response = deleteDuimpItem.delete(
                number,
                version,
                itemNumber
        );

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

    /**
     * Retrieves E-Docex document types available for a specific operation.
     *
     * <p>Corresponds to the application operation:
     * {@code GET /api/customs-declarations/siscomex/edocex/operations/{operationType}/document-types}.
     *
     * <p>The request is forwarded to the Siscomex E-Docex API using the
     * authenticated IMPEXP client.
     *
     * @param operationType operation type supported by E-Docex (e.g. DUIMP)
     * @return HTTP 200 with the available document types in JSON format
     */
    @GetMapping("/siscomex/edocex/operations/{operationType}/document-types")
    public ResponseEntity<String> getDocumentTypesByOperation(
            @PathVariable String operationType
    ) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(siscomexDuimpPort.getDocumentTypesByOperation(
                        operationType
                ));
    }

    /**
     * Retrieves the keywords associated with an E-Docex document type.
     *
     * <p>Corresponds to the application operation:
     * {@code GET /api/customs-declarations/siscomex/edocex/document-types/{documentTypeId}/keywords}.
     *
     * <p>The request is forwarded to the Siscomex E-Docex API using the
     * authenticated IMPEXP client.
     *
     * @param documentTypeId identifier of the E-Docex document type
     * @return HTTP 200 with the document type keywords in JSON format
     */
    @GetMapping("/siscomex/edocex/document-types/{documentTypeId}/keywords")
    public ResponseEntity<String> getDocumentTypeKeywords(
            @PathVariable String documentTypeId
    ) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(siscomexDuimpPort.getDocumentTypeKeywords(
                        documentTypeId
                ));
    }

    /**
     * Creates a rectification version of an existing DUIMP.
     *
     * <p>Corresponds to the Siscomex operation:
     * {@code POST /duimp-api/api/ext/duimp/{numero}/{versao}}.
     *
     * <p>The request body must follow the rectification request schema
     * defined in the official Siscomex Swagger specification.
     *
     * @param number DUIMP number to be rectified
     * @param version current DUIMP version
     * @param requestBody JSON representation of the rectification request
     * @return HTTP 200 with the Siscomex rectification response
     */
    @PostMapping(
            value = "/siscomex/{number}/{version}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> createRectification(
            @PathVariable String number,
            @PathVariable String version,
            @RequestBody String requestBody
    ) {
        String response = siscomexDuimpPort.createRetification(
                number,
                version,
                requestBody
        );

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

    /**
     * Deletes a DUIMP draft from Siscomex.
     *
     * <p>Corresponds to the Siscomex operation:
     * {@code DELETE /duimp-api/api/ext/duimp/{numero}/{versao}}.
     *
     * <p>The operation is subject to the DUIMP workflow restrictions
     * enforced by Siscomex.
     *
     * @param number DUIMP number
     * @param version DUIMP version
     * @return HTTP 200 with the Siscomex deletion response
     */
    @DeleteMapping(
            value = "/siscomex/{number}/{version}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> deleteDuimp(
            @PathVariable String number,
            @PathVariable String version
    ) {
        String response = siscomexDuimpPort.deleteDuimp(number, version);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

    /**
     * Requests the unlocking of DUIMP diagnostic processing.
     *
     * <p>Corresponds to the Siscomex operation:
     * {@code POST /duimp-api/api/ext/duimp/{numero}/{versao}/diagnosticos/desbloqueios}.
     *
     * <p>This operation requests that Siscomex resumes diagnostic processing
     * when the diagnostic workflow is in a state that permits unlocking.
     *
     * @param number DUIMP number
     * @param version DUIMP version
     * @return HTTP 200 with the Siscomex unlocking response
     */
    @PostMapping(
            value = "/siscomex/{number}/{version}/diagnostics/unlock",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> unlockDiagnostic(
            @PathVariable String number,
            @PathVariable String version
    ) {
        String response = siscomexDuimpPort.unlockDiagnostic(
                number,
                version
        );

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

    /**
     * Requests registration of a DUIMP in Siscomex.
     *
     * <p>Corresponds to the Siscomex operation:
     * {@code POST /duimp-api/api/ext/duimp/{numero}/{versao}/registros}.
     *
     * <p>The request body must follow the registration request schema
     * defined in the official Siscomex Swagger specification.
     *
     * <p>The registration result may be processed asynchronously by
     * Siscomex and reported through the configured webhook.
     *
     * @param number DUIMP number
     * @param version DUIMP version
     * @param requestBody JSON representation of the registration request
     * @return HTTP 202 Accepted with the Siscomex registration response
     */
    @PostMapping(
            value = "/siscomex/{number}/{version}/registration",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> requestRegistration(
            @PathVariable String number,
            @PathVariable String version,
            @RequestBody String requestBody
    ) {
        String response = siscomexDuimpPort.requestRegistration(
                number,
                version,
                requestBody
        );

        return ResponseEntity.accepted()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

    /**
     * Handles missing customs declarations.
     *
     * @param exception exception raised when a declaration cannot be found
     * @return HTTP 404 with the exception message
     */
    @ExceptionHandler(CustomsDeclarationNotFoundException.class)
    public ResponseEntity<String> handleNotFound(
            CustomsDeclarationNotFoundException exception
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(exception.getMessage());
    }

    /**
     * Handles invalid request arguments.
     *
     * @param exception exception containing the validation error
     * @return HTTP 400 with the exception message
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBadRequest(
            IllegalArgumentException exception
    ) {
        return ResponseEntity.badRequest()
                .body(exception.getMessage());
    }

    /**
     * Propagates HTTP errors returned by the Siscomex API.
     *
     * <p>Preserves the upstream HTTP status, response content type and
     * response body so callers can inspect Siscomex error codes and messages.
     *
     * @param exception HTTP exception returned by the upstream API
     * @return response containing the original Siscomex status and body
     */
    @ExceptionHandler(HttpStatusCodeException.class)
    public ResponseEntity<String> handleSiscomexError(
            HttpStatusCodeException exception
    ) {
        MediaType contentType = exception.getResponseHeaders() != null
                ? exception.getResponseHeaders().getContentType()
                : null;

        return ResponseEntity.status(exception.getStatusCode())
                .contentType(contentType != null
                        ? contentType
                        : MediaType.TEXT_PLAIN)
                .body(exception.getResponseBodyAsString());
    }
}

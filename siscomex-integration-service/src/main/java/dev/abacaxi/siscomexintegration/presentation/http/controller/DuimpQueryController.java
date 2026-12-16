package dev.abacaxi.siscomexintegration.presentation.http.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import dev.abacaxi.siscomexintegration.application.port.in.DuimpQueryUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.GetDuimpItemsModelUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.GetDuimpModelUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.GetDuimpRegistrationModelUseCase;

/**
 * REST controller responsible for retrieving DUIMP models, declarations, items
 * and calculated values from Siscomex.
 *
 * <p>All endpoints require an authenticated user. Model retrieval is delegated
 * to dedicated application use cases, while declaration and item queries are
 * handled by {@link DuimpQueryUseCase}.</p>
 */
@RestController
@RequestMapping("/api/customs-declarations")
@PreAuthorize("@serviceAuthorization.isUser(authentication)")
public class DuimpQueryController {

    private final GetDuimpModelUseCase getModel;
    private final GetDuimpItemsModelUseCase getItemsModel;
    private final GetDuimpRegistrationModelUseCase getRegistrationModel;
    private final DuimpQueryUseCase query;

    /**
     * Creates the controller with the application use cases required to retrieve
     * DUIMP models and query existing declarations.
     *
     * @param getModel use case for retrieving the DUIMP model
     * @param getItemsModel use case for retrieving the DUIMP items model
     * @param getRegistrationModel use case for retrieving the DUIMP registration model
     * @param query use case for querying DUIMP declarations, items and calculated values
     */
    public DuimpQueryController(
            GetDuimpModelUseCase getModel,
            GetDuimpItemsModelUseCase getItemsModel,
            GetDuimpRegistrationModelUseCase getRegistrationModel,
            DuimpQueryUseCase query
    ) {
        this.getModel = getModel;
        this.getItemsModel = getItemsModel;
        this.getRegistrationModel = getRegistrationModel;
        this.query = query;
    }

    /**
     * Retrieves the DUIMP model for the specified declaration.
     *
     * @param number DUIMP identification number
     * @param version DUIMP version
     * @return the DUIMP model as a JSON response
     */
    @GetMapping("/siscomex/model")
    public ResponseEntity<String> getModel(
            @RequestParam String number,
            @RequestParam String version
    ) {
        return json(getModel.getModel(number, version));
    }

    /**
     * Retrieves the DUIMP item model for the specified declaration and pagination range.
     *
     * @param number DUIMP identification number
     * @param version DUIMP version
     * @param initialItem position of the first item to retrieve
     * @param pageSize maximum number of items to retrieve
     * @return the DUIMP items model as a JSON response
     */
    @GetMapping("/siscomex/model/items")
    public ResponseEntity<String> getItemsModel(
            @RequestParam String number,
            @RequestParam String version,
            @RequestParam int initialItem,
            @RequestParam int pageSize
    ) {
        return json(getItemsModel.getModel(number, version, initialItem, pageSize));
    }

    /**
     * Retrieves the DUIMP registration model for the specified declaration.
     *
     * @param number DUIMP identification number
     * @param version DUIMP version
     * @return the DUIMP registration model as a JSON response
     */
    @GetMapping("/siscomex/model/registration")
    public ResponseEntity<String> getRegistrationModel(
            @RequestParam String number,
            @RequestParam String version
    ) {
        return json(getRegistrationModel.getModel(number, version));
    }

    /**
     * Retrieves an existing DUIMP declaration from Siscomex.
     *
     * @param number DUIMP identification number
     * @param version DUIMP version
     * @return the registered DUIMP as a JSON response
     */
    @GetMapping("/siscomex/{number}/{version}")
    public ResponseEntity<String> getRegisteredDuimp(
            @PathVariable String number,
            @PathVariable String version
    ) {
        return json(query.findRegisteredDuimp(number, version));
    }

    /**
     * Retrieves the calculated values for a DUIMP declaration.
     *
     * @param number DUIMP identification number
     * @param version DUIMP version
     * @return the calculated declaration values as a JSON response
     */
    @GetMapping("/siscomex/{number}/{version}/calculated-values")
    public ResponseEntity<String> getCalculatedValues(
            @PathVariable String number,
            @PathVariable String version
    ) {
        return json(query.getCalculatedValues(number, version));
    }

    /**
     * Retrieves a paginated collection of items belonging to a DUIMP declaration.
     *
     * @param number DUIMP identification number
     * @param version DUIMP version
     * @param initialItem position of the first item to retrieve; defaults to {@code 1}
     * @param pageSize maximum number of items to retrieve; defaults to {@code 100}
     * @return the requested DUIMP items as a JSON response
     */
    @GetMapping("/siscomex/{number}/{version}/items")
    public ResponseEntity<String> getItems(
            @PathVariable String number,
            @PathVariable String version,
            @RequestParam(defaultValue = "1") int initialItem,
            @RequestParam(defaultValue = "100") int pageSize
    ) {
        return json(query.getItems(number, version, initialItem, pageSize));
    }

    /**
     * Retrieves an individual item belonging to a DUIMP declaration.
     *
     * @param number DUIMP identification number
     * @param version DUIMP version
     * @param itemNumber identifier of the item to retrieve
     * @return the requested DUIMP item as a JSON response
     */
    @GetMapping("/siscomex/{number}/{version}/items/{itemNumber}")
    public ResponseEntity<String> getItem(
            @PathVariable String number,
            @PathVariable String version,
            @PathVariable String itemNumber
    ) {
        return json(query.getItem(number, version, itemNumber));
    }

    /**
     * Retrieves the calculated values for an individual DUIMP item.
     *
     * @param number DUIMP identification number
     * @param version DUIMP version
     * @param itemNumber identifier of the item
     * @return the calculated item values as a JSON response
     */
    @GetMapping("/siscomex/{number}/{version}/items/{itemNumber}/calculated-values")
    public ResponseEntity<String> getCalculatedItemValues(
            @PathVariable String number,
            @PathVariable String version,
            @PathVariable String itemNumber
    ) {
        return json(query.getCalculatedItemValues(number, version, itemNumber));
    }

    /**
     * Builds a successful JSON response.
     *
     * @param body response payload
     * @return HTTP 200 response with a JSON content type and the supplied body
     */
    private ResponseEntity<String> json(String body) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(body);
    }
}

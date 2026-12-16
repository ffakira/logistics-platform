package dev.abacaxi.siscomexintegration.presentation.http.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import dev.abacaxi.siscomexintegration.application.port.in.CreateDuimpDraftUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.DeleteDuimpItemUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.DeleteDuimpUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.SaveDuimpItemsUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.UpdateDuimpItemsUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.UpdateDuimpUseCase;

/**
 * REST controller responsible for creating, updating and deleting DUIMP drafts
 * and their associated items.
 *
 * <p>All endpoints require an authenticated user. Each operation is delegated
 * to its corresponding application use case, keeping business logic and
 * communication with Siscomex outside the presentation layer.</p>
 */
@RestController
@RequestMapping("/api/customs-declarations")
@PreAuthorize("@serviceAuthorization.isUser(authentication)")
public class DuimpDraftController {

    private final CreateDuimpDraftUseCase createDraft;
    private final UpdateDuimpUseCase updateDuimp;
    private final DeleteDuimpUseCase deleteDuimp;
    private final SaveDuimpItemsUseCase saveItems;
    private final UpdateDuimpItemsUseCase updateItems;
    private final DeleteDuimpItemUseCase deleteItem;

    /**
     * Creates the controller with the application use cases required to manage
     * DUIMP drafts and their items.
     *
     * @param createDraft use case for creating a DUIMP draft
     * @param updateDuimp use case for updating a DUIMP draft
     * @param deleteDuimp use case for deleting a DUIMP draft
     * @param saveItems use case for adding items to a DUIMP draft
     * @param updateItems use case for updating items in a DUIMP draft
     * @param deleteItem use case for deleting an individual DUIMP item
     */
    public DuimpDraftController(
            CreateDuimpDraftUseCase createDraft,
            UpdateDuimpUseCase updateDuimp,
            DeleteDuimpUseCase deleteDuimp,
            SaveDuimpItemsUseCase saveItems,
            UpdateDuimpItemsUseCase updateItems,
            DeleteDuimpItemUseCase deleteItem
    ) {
        this.createDraft = createDraft;
        this.updateDuimp = updateDuimp;
        this.deleteDuimp = deleteDuimp;
        this.saveItems = saveItems;
        this.updateItems = updateItems;
        this.deleteItem = deleteItem;
    }

    /**
     * Creates a new DUIMP draft in Siscomex.
     *
     * @param body JSON payload containing the draft data
     * @return the creation result with HTTP status {@code 201 Created}
     */
    @PostMapping(
            value = "/siscomex/duimp",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> create(@RequestBody String body) {
        return ResponseEntity.status(201)
                .contentType(MediaType.APPLICATION_JSON)
                .body(createDraft.create(body));
    }

    /**
     * Updates an existing DUIMP draft.
     *
     * @param number DUIMP identification number
     * @param version DUIMP version
     * @param body JSON payload containing the draft changes
     * @return the update result as a JSON response
     */
    @PutMapping(
            value = "/siscomex/{number}/{version}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> update(
            @PathVariable String number,
            @PathVariable String version,
            @RequestBody String body
    ) {
        return json(updateDuimp.update(number, version, body));
    }

    /**
     * Deletes an existing DUIMP draft.
     *
     * @param number DUIMP identification number
     * @param version DUIMP version
     * @return the deletion result as a JSON response
     */
    @DeleteMapping(
            value = "/siscomex/{number}/{version}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> delete(
            @PathVariable String number,
            @PathVariable String version
    ) {
        return json(deleteDuimp.delete(number, version));
    }

    /**
     * Adds items to an existing DUIMP draft.
     *
     * @param number DUIMP identification number
     * @param version DUIMP version
     * @param body JSON payload containing the items to add
     * @return the save result as a JSON response
     */
    @PostMapping(
            value = "/siscomex/{number}/{version}/items",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> saveItems(
            @PathVariable String number,
            @PathVariable String version,
            @RequestBody String body
    ) {
        return json(saveItems.save(number, version, body));
    }

    /**
     * Updates items belonging to an existing DUIMP draft.
     *
     * @param number DUIMP identification number
     * @param version DUIMP version
     * @param body JSON payload containing the item changes
     * @return the update result as a JSON response
     */
    @PutMapping(
            value = "/siscomex/{number}/{version}/items",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> updateItems(
            @PathVariable String number,
            @PathVariable String version,
            @RequestBody String body
    ) {
        return json(updateItems.update(number, version, body));
    }

    /**
     * Deletes an individual item from a DUIMP draft.
     *
     * @param number DUIMP identification number
     * @param version DUIMP version
     * @param itemNumber identifier of the item to delete
     * @return the deletion result as a JSON response
     */
    @DeleteMapping(
            value = "/siscomex/{number}/{version}/items/{itemNumber}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> deleteItem(
            @PathVariable String number,
            @PathVariable String version,
            @PathVariable String itemNumber
    ) {
        return json(deleteItem.delete(number, version, itemNumber));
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

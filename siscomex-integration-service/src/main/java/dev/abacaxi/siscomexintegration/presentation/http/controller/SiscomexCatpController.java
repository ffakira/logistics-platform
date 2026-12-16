package dev.abacaxi.siscomexintegration.presentation.http.controller;

import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import dev.abacaxi.siscomexintegration.application.port.in.SiscomexCatpUseCase;

/**
 * REST controller providing access to the Siscomex Product Catalogue (CATP).
 *
 * <p>Exposes endpoints for searching and retrieving product and foreign operator
 * records, as well as exporting catalogue data and manufacturer associations.</p>
 *
 * <p>All endpoints require an authenticated user. Catalogue operations are
 * delegated to {@link SiscomexCatpUseCase}, keeping integration logic outside
 * the presentation layer.</p>
 */
@RestController
@RequestMapping("/api/siscomex/catp")
@PreAuthorize("@serviceAuthorization.isUser(authentication)")
public class SiscomexCatpController {

    private final SiscomexCatpUseCase catp;

    /**
     * Creates the controller with the application use case for CATP operations.
     *
     * @param catp use case responsible for searching, retrieving and exporting catalogue data
     */
    public SiscomexCatpController(SiscomexCatpUseCase catp) {
        this.catp = catp;
    }

    /**
     * Searches the product catalogue using the supplied query parameters.
     *
     * <p>The root CPF/CNPJ identifier is included in the query parameters
     * forwarded to the application layer.</p>
     *
     * @param cpfCnpjRaiz root CPF/CNPJ identifier used for the catalogue query
     * @param queryParameters additional product search filters
     * @return matching product records as a JSON response
     */
    @GetMapping(
            value = "/products",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> searchProducts(
            @RequestParam(name = "cpfCnpjRaiz") String cpfCnpjRaiz,
            @RequestParam Map<String, String> queryParameters
    ) {
        queryParameters.put("cpfCnpjRaiz", cpfCnpjRaiz);

        return json(catp.searchProducts(queryParameters));
    }

    /**
     * Retrieves a specific version of a product catalogue entry.
     *
     * @param root root CPF/CNPJ identifier associated with the catalogue entry
     * @param code product code
     * @param version product record version
     * @return the requested product record as a JSON response
     */
    @GetMapping(
            value = "/products/{root}/{code}/{version}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> getProductVersion(
            @PathVariable String root,
            @PathVariable String code,
            @PathVariable String version
    ) {
        return json(catp.getProductVersion(root, code, version));
    }

    /**
     * Exports product catalogue records for the specified root identifier.
     *
     * @param root root CPF/CNPJ identifier used to select catalogue records
     * @param showDeactivated whether deactivated product records should be included;
     *                        defaults to {@code false}
     * @return a ZIP archive containing the exported product catalogue data
     */
    @GetMapping(
            value = "/products/{root}/export",
            produces = "application/zip"
    )
    public ResponseEntity<byte[]> exportProducts(
            @PathVariable String root,
            @RequestParam(
                    name = "showDeactivated",
                    defaultValue = "false"
            ) boolean showDeactivated
    ) {
        return zip(catp.exportProducts(root, showDeactivated));
    }

    /**
     * Searches the foreign operator catalogue using the supplied query parameters.
     *
     * <p>The root CPF/CNPJ identifier is included in the query parameters
     * forwarded to the application layer.</p>
     *
     * @param cpfCnpjRaiz root CPF/CNPJ identifier used for the catalogue query
     * @param queryParameters additional foreign operator search filters
     * @return matching foreign operator records as a JSON response
     */
    @GetMapping(
            value = "/foreign-operators",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> searchForeignOperators(
            @RequestParam(name = "cpfCnpjRaiz") String cpfCnpjRaiz,
            @RequestParam Map<String, String> queryParameters
    ) {
        queryParameters.put("cpfCnpjRaiz", cpfCnpjRaiz);

        return json(catp.searchForeignOperators(queryParameters));
    }

    /**
     * Retrieves a specific version of a foreign operator catalogue entry.
     *
     * @param root root CPF/CNPJ identifier associated with the catalogue entry
     * @param countryCode foreign operator's country code
     * @param code foreign operator code
     * @param version foreign operator record version
     * @return the requested foreign operator record as a JSON response
     */
    @GetMapping(
            value = "/foreign-operators/{root}/{countryCode}/{code}/{version}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> getForeignOperatorVersion(
            @PathVariable String root,
            @PathVariable String countryCode,
            @PathVariable String code,
            @PathVariable String version
    ) {
        return json(
                catp.getForeignOperatorVersion(
                        root,
                        countryCode,
                        code,
                        version
                )
        );
    }

    /**
     * Exports foreign operator catalogue records for the specified root identifier.
     *
     * @param root root CPF/CNPJ identifier used to select catalogue records
     * @param showDeactivated whether deactivated foreign operator records should be included;
     *                        defaults to {@code false}
     * @return a ZIP archive containing the exported foreign operator data
     */
    @GetMapping(
            value = "/foreign-operators/{root}/export",
            produces = "application/zip"
    )
    public ResponseEntity<byte[]> exportForeignOperators(
            @PathVariable String root,
            @RequestParam(
                    name = "showDeactivated",
                    defaultValue = "false"
            ) boolean showDeactivated
    ) {
        return zip(catp.exportForeignOperators(root, showDeactivated));
    }

    /**
     * Exports manufacturer associations for the specified root identifier.
     *
     * @param root root CPF/CNPJ identifier used to select manufacturer associations
     * @return a ZIP archive containing the exported manufacturer association data
     */
    @GetMapping(
            value = "/manufacturers/{root}/export",
            produces = "application/zip"
    )
    public ResponseEntity<byte[]> exportManufacturerAssociations(
            @PathVariable String root
    ) {
        return zip(catp.exportManufacturerAssociations(root));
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

    /**
     * Builds a successful ZIP file download response.
     *
     * @param content ZIP archive content
     * @return HTTP 200 response with ZIP content type and an attachment disposition
     */
    private ResponseEntity<byte[]> zip(byte[] content) {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/zip"))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"catp-export.zip\""
                )
                .body(content);
    }
}

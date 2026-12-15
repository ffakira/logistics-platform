package dev.abacaxi.siscomexintegration.presentation.http.controller;

import java.util.Map;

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
 * HTTP endpoints for Siscomex Product Catalogue (CATP).
 */
@RestController
@RequestMapping("/api/siscomex/catp")
@PreAuthorize("@serviceAuthorization.isUser(authentication)")
public class SiscomexCatpController {

    private final SiscomexCatpUseCase catp;

    public SiscomexCatpController(SiscomexCatpUseCase catp) {
        this.catp = catp;
    }

    @GetMapping(
            value = "/products",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> searchProducts(
            @RequestParam Map<String, String> queryParameters
    ) {
        return json(catp.searchProducts(queryParameters));
    }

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

    @GetMapping(
            value = "/products/{root}/export",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> exportProducts(
            @PathVariable String root,
            @RequestParam(
                    name = "showDeactivated",
                    defaultValue = "false"
            ) boolean showDeactivated
    ) {
        return json(catp.exportProducts(root, showDeactivated));
    }

    @GetMapping(
            value = "/foreign-operators",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> searchForeignOperators(
            @RequestParam Map<String, String> queryParameters
    ) {
        return json(catp.searchForeignOperators(queryParameters));
    }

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
        return json(catp.getForeignOperatorVersion(
                root,
                countryCode,
                code,
                version
        ));
    }

    @GetMapping(
            value = "/foreign-operators/{root}/export",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> exportForeignOperators(
            @PathVariable String root,
            @RequestParam(
                    name = "showDeactivated",
                    defaultValue = "false"
            ) boolean showDeactivated
    ) {
        return json(catp.exportForeignOperators(root, showDeactivated));
    }

    @GetMapping(
            value = "/manufacturers/{root}/export",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> exportManufacturerAssociations(
            @PathVariable String root
    ) {
        return json(catp.exportManufacturerAssociations(root));
    }

    private ResponseEntity<String> json(String body) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(body);
    }
}

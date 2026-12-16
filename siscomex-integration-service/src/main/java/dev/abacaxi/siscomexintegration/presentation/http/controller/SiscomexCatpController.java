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
            @RequestParam(name = "cpfCnpjRaiz") String cpfCnpjRaiz,
            @RequestParam Map<String, String> queryParameters
    ) {
        queryParameters.put("cpfCnpjRaiz", cpfCnpjRaiz);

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

    @GetMapping(
            value = "/manufacturers/{root}/export",
            produces = "application/zip"
    )
    public ResponseEntity<byte[]> exportManufacturerAssociations(
            @PathVariable String root
    ) {
        return zip(catp.exportManufacturerAssociations(root));
    }

    private ResponseEntity<String> json(String body) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(body);
    }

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

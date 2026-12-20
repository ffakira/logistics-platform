package dev.abacaxi.importmanagement.application.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.abacaxi.importmanagement.application.port.DuimpDiagnosticGateway;
import dev.abacaxi.importmanagement.application.port.in.GetImportOperationUseCase;
import dev.abacaxi.importmanagement.domain.model.ImportOperation;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class DuimpDiagnosticService {

    private final DuimpDiagnosticGateway gateway;
    private final GetImportOperationUseCase getImportOperation;
    private final PersistDuimpDiagnosticSnapshotService snapshotService;
    private final ObjectMapper objectMapper;

    public DuimpDiagnosticService(
            DuimpDiagnosticGateway gateway,
            GetImportOperationUseCase getImportOperation,
            PersistDuimpDiagnosticSnapshotService snapshotService,
            ObjectMapper objectMapper
    ) {
        this.gateway = gateway;
        this.getImportOperation = getImportOperation;
        this.snapshotService = snapshotService;
        this.objectMapper = objectMapper;
    }

    public String request(
            UUID operationId,
            String number,
            String version,
            String requestBody
    ) {
        requireValue(number, "DUIMP number");
        requireValue(version, "DUIMP version");
        requireValue(requestBody, "Diagnostic request body");

        requireAssociatedOperation(operationId, number);

        return gateway.request(number.trim(), version.trim(), requestBody);
    }

    @Transactional
    public String get(
            UUID operationId,
            String number,
            String version
    ) {
        requireValue(number, "DUIMP number");
        requireValue(version, "DUIMP version");

        ImportOperation operation = requireAssociatedOperation(
                operationId,
                number
        );

        String response = gateway.get(number.trim(), version.trim());

        if (response == null || response.isBlank()) {
            throw new IllegalStateException(
                    "Siscomex returned an empty diagnostic response"
            );
        }

        JsonNode payload;

        try {
            payload = objectMapper.readTree(response);
        } catch (JacksonException exception) {
            throw new IllegalStateException(
                    "Siscomex returned an invalid diagnostic JSON response",
                    exception
            );
        }

        if (payload == null || payload.isNull()) {
            throw new IllegalStateException(
                    "Siscomex returned an empty diagnostic JSON payload"
            );
        }

        snapshotService.persist(
                operation,
                number,
                version,
                payload
        );

        return response;
    }

    public String unlock(
            UUID operationId,
            String number,
            String version
    ) {
        requireValue(number, "DUIMP number");
        requireValue(version, "DUIMP version");

        requireAssociatedOperation(operationId, number);

        return gateway.unlock(number.trim(), version.trim());
    }

    private ImportOperation requireAssociatedOperation(
            UUID operationId,
            String declarationNumber
    ) {
        if (operationId == null) {
            throw new IllegalArgumentException(
                    "Operation ID is required"
            );
        }

        ImportOperation operation = getImportOperation.get(operationId);

        String associatedDeclaration = operation.getDeclarationNumber();

        if (associatedDeclaration == null
                || !associatedDeclaration.equals(declarationNumber.trim())) {
            throw new IllegalArgumentException(
                    "DUIMP does not belong to the specified import operation"
            );
        }

        return operation;
    }

    private void requireValue(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
    }
}

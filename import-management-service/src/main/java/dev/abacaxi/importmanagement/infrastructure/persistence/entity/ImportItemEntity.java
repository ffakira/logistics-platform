package dev.abacaxi.importmanagement.infrastructure.persistence.entity;

import dev.abacaxi.importmanagement.domain.model.ImportItem;
import dev.abacaxi.importmanagement.domain.model.ImportItemStatus;
import dev.abacaxi.importmanagement.domain.model.ImportRegistrationError;
import dev.abacaxi.importmanagement.domain.model.ImportValidationError;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "import_items", schema = "import_management")
public class ImportItemEntity {

    @Id
    private UUID id;

    @Column(name = "operation_id", nullable = false)
    private UUID operationId;

    @Column(name = "source_row_number", nullable = false)
    private int sourceRowNumber;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "source_data", nullable = false, columnDefinition = "jsonb")
    private Map<String, String> sourceData;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ImportItemStatus status;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "validation_errors", nullable = false, columnDefinition = "jsonb")
    private List<ImportValidationError> validationErrors;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "registration_error", columnDefinition = "jsonb")
    private ImportRegistrationError registrationError;

    protected ImportItemEntity() {
    }

    public static ImportItemEntity from(ImportItem item) {
        ImportItemEntity entity = new ImportItemEntity();

        entity.id = item.getId();
        entity.operationId = item.getOperationId();
        entity.sourceRowNumber = item.getSourceRowNumber();
        entity.sourceData = item.getSourceData();
        entity.status = item.getStatus();
        entity.validationErrors = item.getValidationErrors();
        entity.registrationError = item.getRegistrationError();

        return entity;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOperationId() {
        return operationId;
    }

    public int getSourceRowNumber() {
        return sourceRowNumber;
    }

    public ImportItemStatus getStatus() {
        return status;
    }
}

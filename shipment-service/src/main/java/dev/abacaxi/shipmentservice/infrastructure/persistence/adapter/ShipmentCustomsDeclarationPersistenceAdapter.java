package dev.abacaxi.shipmentservice.infrastructure.persistence.adapter;

import java.util.UUID;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import dev.abacaxi.shipmentservice.application.port.ShipmentCustomsDeclarationRepository;
import dev.abacaxi.shipmentservice.application.service.ShipmentCustomsDeclarationAlreadyAssociatedException;
import dev.abacaxi.shipmentservice.domain.model.ShipmentCustomsDeclaration;

@Repository
public class ShipmentCustomsDeclarationPersistenceAdapter
        implements ShipmentCustomsDeclarationRepository {

    private static final String INSERT_SQL = """
            INSERT INTO shipment_customs_declarations (
                id,
                shipment_id,
                declaration_id,
                declaration_type,
                declaration_number
            )
            VALUES (?, ?, ?, ?, ?)
            RETURNING
                id,
                shipment_id,
                declaration_id,
                declaration_type,
                declaration_number,
                created_at
            """;

    private final JdbcTemplate jdbcTemplate;

    public ShipmentCustomsDeclarationPersistenceAdapter(
            JdbcTemplate jdbcTemplate
    ) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public ShipmentCustomsDeclaration save(
            UUID shipmentId,
            UUID declarationId,
            String declarationType,
            String declarationNumber
    ) {
        try {
            return jdbcTemplate.queryForObject(
                    INSERT_SQL,
                    (resultSet, rowNumber) -> new ShipmentCustomsDeclaration(
                            resultSet.getObject("id", UUID.class),
                            resultSet.getObject("shipment_id", UUID.class),
                            resultSet.getObject("declaration_id", UUID.class),
                            resultSet.getString("declaration_type"),
                            resultSet.getString("declaration_number"),
                            resultSet.getTimestamp("created_at").toInstant()
                    ),
                    UUID.randomUUID(),
                    shipmentId,
                    declarationId,
                    declarationType,
                    declarationNumber
            );

        } catch (DuplicateKeyException exception) {
            throw new ShipmentCustomsDeclarationAlreadyAssociatedException();
        }
    }
}

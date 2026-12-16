package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.exception.InvalidRequestException;
import dev.abacaxi.siscomexintegration.application.port.in.GetDuimpItemsModelUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;

/**
 * Application service responsible for retrieving the DUIMP items model.
 *
 * <p>Validates the declaration details and pagination parameters before
 * delegating the request to the Siscomex integration port.</p>
 */
public class GetDuimpItemsModelService implements GetDuimpItemsModelUseCase {

    private final SiscomexDuimpPort siscomexDuimpPort;

    /**
     * Creates a service for retrieving DUIMP items models.
     *
     * @param siscomexDuimpPort port used to communicate with Siscomex
     */
    public GetDuimpItemsModelService(SiscomexDuimpPort siscomexDuimpPort) {
        this.siscomexDuimpPort = siscomexDuimpPort;
    }

    /**
     * Retrieves a paginated model of items for a DUIMP declaration.
     *
     * @param declarationNumber DUIMP declaration number
     * @param version DUIMP version
     * @param initialItem first item number to include in the result
     * @param pageSize maximum number of items to return, between 1 and 100
     * @return the DUIMP items model returned by Siscomex
     * @throws InvalidRequestException if the declaration number or version
     *         is null or blank, the initial item is less than 1, or the
     *         page size is outside the range of 1 to 100
     */
    @Override
    public String getModel(
            String declarationNumber,
            String version,
            int initialItem,
            int pageSize
    ) {
        if (declarationNumber == null || declarationNumber.isBlank()) {
            throw new InvalidRequestException("DUIMP number is required");
        }

        if (version == null || version.isBlank()) {
            throw new InvalidRequestException("DUIMP version is required");
        }

        if (initialItem < 1) {
            throw new InvalidRequestException(
                    "initialItem must be greater than or equal to 1"
            );
        }

        if (pageSize < 1 || pageSize > 100) {
            throw new InvalidRequestException(
                    "pageSize must be between 1 and 100"
            );
        }

        return siscomexDuimpPort.getDuimpItemsModel(
                declarationNumber,
                version,
                initialItem,
                pageSize
        );
    }
}

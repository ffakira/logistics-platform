package dev.abacaxi.siscomexintegration.infrastructure.siscomex.duimp.adapter;

import org.springframework.stereotype.Component;

import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;
import dev.abacaxi.siscomexintegration.infrastructure.siscomex.duimp.client.SiscomexDuimpClient;

@Component
public class SiscomexDuimpAdapter implements SiscomexDuimpPort {

    private final SiscomexDuimpClient client;

    public SiscomexDuimpAdapter(SiscomexDuimpClient client) {
        this.client = client;
    }

    @Override
    public String createDuimpDraft(String requestBody) {
        return client.createDuimpDraft(requestBody);
    }

    @Override
    public String findRegisteredDuimp(
            String declarationNumber,
            String version
    ) {
        return client.findRegisteredDuimp(declarationNumber, version);
    }

    @Override
    public String createRetification(
            String declarationNumber,
            String version,
            String requestBody
    ) {
        return client.createRetification(
                declarationNumber,
                version,
                requestBody
        );
    }

    @Override
    public String updateDuimp(
            String declarationNumber,
            String version,
            String requestBody
    ) {
        return client.updateDuimp(
                declarationNumber,
                version,
                requestBody
        );
    }

    @Override
    public String deleteDuimp(
            String declarationNumber,
            String version
    ) {
        return client.deleteDuimp(declarationNumber, version);
    }

    @Override
    public String getCalculatedValues(
            String declarationNumber,
            String version
    ) {
        return client.getCalculatedValues(declarationNumber, version);
    }

    @Override
    public String getDuimpModel(
            String declarationNumber,
            String version
    ) {
        return client.getDuimpModel(declarationNumber, version);
    }

    @Override
    public String getDuimpItemsModel(
            String declarationNumber,
            String version,
            int initialItem,
            int pageSize
    ) {
        return client.getDuimpItemsModel(
                declarationNumber,
                version,
                initialItem,
                pageSize
        );
    }

    @Override
    public String getDuimpRegistrationModel(
            String declarationNumber,
            String version
    ) {
        return client.getDuimpRegistrationModel(
                declarationNumber,
                version
        );
    }

    @Override
    public String getDuimpItems(
            String declarationNumber,
            String version,
            int initialItem,
            int pageSize
    ) {
        return client.getDuimpItems(
                declarationNumber,
                version,
                initialItem,
                pageSize
        );
    }

    @Override
    public String getDuimpItem(
            String declarationNumber,
            String version,
            String itemNumber
    ) {
        return client.getDuimpItem(
                declarationNumber,
                version,
                itemNumber
        );
    }

    @Override
    public String saveDuimpItems(
            String declarationNumber,
            String version,
            String requestBody
    ) {
        return client.saveDuimpItems(
                declarationNumber,
                version,
                requestBody
        );
    }

    @Override
    public String updateDuimpItems(
            String declarationNumber,
            String version,
            String requestBody
    ) {
        return client.updateDuimpItems(
                declarationNumber,
                version,
                requestBody
        );
    }

    @Override
    public String deleteDuimpItem(
            String declarationNumber,
            String version,
            String itemNumber
    ) {
        return client.deleteDuimpItem(
                declarationNumber,
                version,
                itemNumber
        );
    }

    @Override
    public String getCalculatedItemValues(
            String declarationNumber,
            String version,
            String itemNumber
    ) {
        return client.getCalculatedItemValues(
                declarationNumber,
                version,
                itemNumber
        );
    }

    @Override
    public String requestDiagnostic(
            String declarationNumber,
            String version,
            String requestBody
    ) {
        return client.requestDiagnostic(
                declarationNumber,
                version,
                requestBody
        );
    }

    @Override
    public String getDiagnostic(
            String declarationNumber,
            String version
    ) {
        return client.getDiagnostic(declarationNumber, version);
    }

    @Override
    public String unlockDiagnostic(
            String declarationNumber,
            String version
    ) {
        return client.unlockDiagnostic(declarationNumber, version);
    }

    @Override
    public String requestRegistration(
            String declarationNumber,
            String version,
            String requestBody
    ) {
        return client.requestRegistration(
                declarationNumber,
                version,
                requestBody
        );
    }

    @Override
    public String getDocumentTypesByOperation(String operationType) {
        return client.getDocumentTypesByOperation(operationType);
    }
    
    @Override
    public String getDocumentTypeKeywords(String documentTypeId) {
        return client.getDocumentTypeKeywords(documentTypeId);
    }
}

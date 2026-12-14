package dev.abacaxi.siscomexintegration.application.port.out;

import dev.abacaxi.siscomexintegration.domain.model.CustomsDeclarationConsultation;

public interface CustomsDeclarationConsultationRepository {

    CustomsDeclarationConsultation save(
            CustomsDeclarationConsultation consultation
    );

}

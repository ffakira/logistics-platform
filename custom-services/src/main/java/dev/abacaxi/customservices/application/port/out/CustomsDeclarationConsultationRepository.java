package dev.abacaxi.customservices.application.port.out;

import dev.abacaxi.customservices.domain.model.CustomsDeclarationConsultation;

public interface CustomsDeclarationConsultationRepository {

    CustomsDeclarationConsultation save(
            CustomsDeclarationConsultation consultation
    );

}

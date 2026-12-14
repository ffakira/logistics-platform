package dev.abacaxi.siscomexintegration.infrastructure.persistence.adapter;

import org.springframework.stereotype.Repository;

import dev.abacaxi.siscomexintegration.application.port.out.CustomsDeclarationConsultationRepository;
import dev.abacaxi.siscomexintegration.domain.model.CustomsDeclarationConsultation;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.entity.CustomsDeclarationConsultationEntity;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.repository.SpringDataCustomsDeclarationConsultationRepository;

@Repository
public class CustomsDeclarationConsultationPersistenceAdapter
        implements CustomsDeclarationConsultationRepository {

    private final SpringDataCustomsDeclarationConsultationRepository repository;

    public CustomsDeclarationConsultationPersistenceAdapter(
            SpringDataCustomsDeclarationConsultationRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public CustomsDeclarationConsultation save(
            CustomsDeclarationConsultation consultation
    ) {
        CustomsDeclarationConsultationEntity entity =
                new CustomsDeclarationConsultationEntity(
                        consultation.id(),
                        consultation.declarationId(),
                        consultation.declarationVersion(),
                        consultation.responsePayload(),
                        consultation.consultedAt()
                );

        repository.save(entity);

        return consultation;
    }

}

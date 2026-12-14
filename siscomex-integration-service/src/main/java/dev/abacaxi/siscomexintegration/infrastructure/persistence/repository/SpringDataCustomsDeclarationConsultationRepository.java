package dev.abacaxi.siscomexintegration.infrastructure.persistence.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.abacaxi.siscomexintegration.infrastructure.persistence.entity.CustomsDeclarationConsultationEntity;

public interface SpringDataCustomsDeclarationConsultationRepository
        extends JpaRepository<CustomsDeclarationConsultationEntity, UUID> {
}

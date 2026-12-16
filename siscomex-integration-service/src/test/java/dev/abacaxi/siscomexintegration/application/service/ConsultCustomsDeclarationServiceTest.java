package dev.abacaxi.siscomexintegration.application.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import dev.abacaxi.siscomexintegration.domain.model.CustomsDeclaration;
import dev.abacaxi.siscomexintegration.domain.model.DeclarationType;
import dev.abacaxi.siscomexintegration.application.port.out.CustomsDeclarationConsultationRepository;
import dev.abacaxi.siscomexintegration.application.port.out.CustomsDeclarationRepository;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;
import dev.abacaxi.siscomexintegration.infrastructure.siscomex.duimp.mapper.SiscomexDuimpStatusMapper;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@ExtendWith(MockitoExtension.class)
class ConsultCustomsDeclarationServiceTest {

    @Mock
    private CustomsDeclarationRepository repository;

    @Mock
    private CustomsDeclarationConsultationRepository consultationRepository;

    @Mock
    private SiscomexDuimpPort siscomexDuimpPort;

    private ConsultCustomsDeclarationService service;

    @BeforeEach
    void setUp() {
        SiscomexDuimpStatusMapper statusMapper =
                new SiscomexDuimpStatusMapper(JsonMapper.builder().build());

        service = new ConsultCustomsDeclarationService(
                repository,
                consultationRepository,
                siscomexDuimpPort,
                statusMapper
        );
    }

    @Test
    void shouldNotSaveConsultationWhenSiscomexResponseIsMalformed() {
        UUID declarationId = UUID.randomUUID();
        String version = "1";
        CustomsDeclaration declaration = CustomsDeclaration.register(
                DeclarationType.DUIMP,
                "123456789012345"
        );

        when(repository.findById(declarationId))
                .thenReturn(Optional.of(declaration));

        when(siscomexDuimpPort.findRegisteredDuimp(
                declaration.getDeclarationNumber(),
                version
        )).thenReturn("{ invalid json");

        assertThrows(
                JacksonException.class,
                () -> service.consult(declarationId, version)
        );

        verify(repository, never()).save(declaration);
        verify(consultationRepository, never()).save(
                org.mockito.ArgumentMatchers.any()
        );
    }
}

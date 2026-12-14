package dev.abacaxi.siscomexintegration.application.configuration;

import dev.abacaxi.siscomexintegration.application.port.in.ConsultCctStockUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.ConsultCustomsDeclarationUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.CreateDuimpDraftUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.GetDuimpItemsModelUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.GetDuimpModelUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.GetDuimpRegistrationModelUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.ReceiveDuimpStatusNotificationUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.ReceiveSiscomexWebhookNotificationUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.RegisterCustomsDeclarationUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.CustomsDeclarationConsultationRepository;
import dev.abacaxi.siscomexintegration.application.port.out.CustomsDeclarationRepository;
import dev.abacaxi.siscomexintegration.application.port.out.DuimpStatusNotificationPublisher;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexCctPort;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;
import dev.abacaxi.siscomexintegration.application.service.ConsultCctStockService;
import dev.abacaxi.siscomexintegration.application.service.ConsultCustomsDeclarationService;
import dev.abacaxi.siscomexintegration.application.service.CreateDuimpDraftService;
import dev.abacaxi.siscomexintegration.application.service.GetDuimpItemsModelService;
import dev.abacaxi.siscomexintegration.application.service.GetDuimpModelService;
import dev.abacaxi.siscomexintegration.application.service.GetDuimpRegistrationModelService;
import dev.abacaxi.siscomexintegration.application.service.ReceiveDuimpStatusNotificationService;
import dev.abacaxi.siscomexintegration.application.service.ReceiveSiscomexWebhookNotificationService;
import dev.abacaxi.siscomexintegration.application.service.RegisterCustomsDeclarationService;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.repository.SpringDataOutboxEventRepository;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.repository.SpringDataSiscomexWebhookNotificationRepository;
import dev.abacaxi.siscomexintegration.infrastructure.siscomex.duimp.mapper.SiscomexDuimpStatusMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

/**
 * Configures application use-case implementations and their dependencies.
 */
@Configuration
public class UseCaseConfiguration {

    @Bean
    RegisterCustomsDeclarationUseCase registerCustomsDeclarationUseCase(
            CustomsDeclarationRepository repository
    ) {
        return new RegisterCustomsDeclarationService(repository);
    }

    @Bean
    ConsultCustomsDeclarationUseCase consultCustomsDeclarationUseCase(
            CustomsDeclarationRepository repository,
            CustomsDeclarationConsultationRepository consultationRepository,
            SiscomexDuimpPort siscomexDuimpPort,
            SiscomexDuimpStatusMapper statusMapper
    ) {
        return new ConsultCustomsDeclarationService(
                repository,
                consultationRepository,
                siscomexDuimpPort,
                statusMapper
        );
    }

    @Bean
    ReceiveDuimpStatusNotificationUseCase receiveDuimpStatusNotificationUseCase(
            DuimpStatusNotificationPublisher publisher
    ) {
        return new ReceiveDuimpStatusNotificationService(publisher);
    }

    @Bean
    GetDuimpModelUseCase getDuimpModelUseCase(
            SiscomexDuimpPort siscomexDuimpPort
    ) {
        return new GetDuimpModelService(siscomexDuimpPort);
    }

    @Bean
    GetDuimpItemsModelUseCase getDuimpItemsModelUseCase(
            SiscomexDuimpPort siscomexDuimpPort
    ) {
        return new GetDuimpItemsModelService(siscomexDuimpPort);
    }

    @Bean
    GetDuimpRegistrationModelUseCase getDuimpRegistrationModelUseCase(
            SiscomexDuimpPort siscomexDuimpPort
    ) {
        return new GetDuimpRegistrationModelService(siscomexDuimpPort);
    }

    /**
     * Configures the use case responsible for creating DUIMP drafts.
     *
     * @param siscomexDuimpPort outbound port for Siscomex DUIMP operations
     * @return the configured draft creation use case
     */
    @Bean
    CreateDuimpDraftUseCase createDuimpDraftUseCase(
            SiscomexDuimpPort siscomexDuimpPort
    ) {
        return new CreateDuimpDraftService(siscomexDuimpPort);
    }

    @Bean
    ReceiveSiscomexWebhookNotificationUseCase receiveSiscomexWebhookNotificationUseCase(
            SpringDataSiscomexWebhookNotificationRepository inboxRepository,
            SpringDataOutboxEventRepository outboxRepository,
            JsonMapper jsonMapper,
            @Value("${customs.events.siscomex-notifications-topic}") String topic
    ) {
        return new ReceiveSiscomexWebhookNotificationService(
                inboxRepository,
                outboxRepository,
                jsonMapper,
                topic
        );
    }

    @Bean
    ConsultCctStockUseCase consultCctStockUseCase(
            SiscomexCctPort siscomexCctPort
    ) {
        return new ConsultCctStockService(siscomexCctPort);
    }
}

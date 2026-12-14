package dev.abacaxi.customservices.application.configuration;

import dev.abacaxi.customservices.application.port.in.ConsultCctStockUseCase;
import dev.abacaxi.customservices.application.port.in.GetDuimpItemsModelUseCase;
import dev.abacaxi.customservices.application.port.in.GetDuimpRegistrationModelUseCase;
import dev.abacaxi.customservices.application.port.in.ReceiveSiscomexWebhookNotificationUseCase;
import dev.abacaxi.customservices.application.port.out.SiscomexCctPort;
import dev.abacaxi.customservices.application.service.ConsultCctStockService;
import dev.abacaxi.customservices.application.service.GetDuimpItemsModelService;
import dev.abacaxi.customservices.application.service.GetDuimpRegistrationModelService;
import dev.abacaxi.customservices.application.service.ReceiveSiscomexWebhookNotificationService;
import dev.abacaxi.customservices.infrastructure.persistence.repository.SpringDataOutboxEventRepository;
import dev.abacaxi.customservices.infrastructure.persistence.repository.SpringDataSiscomexWebhookNotificationRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import dev.abacaxi.customservices.application.port.in.ConsultCustomsDeclarationUseCase;
import dev.abacaxi.customservices.application.port.in.ReceiveDuimpStatusNotificationUseCase;
import dev.abacaxi.customservices.application.port.in.RegisterCustomsDeclarationUseCase;
import dev.abacaxi.customservices.application.port.in.GetDuimpModelUseCase;
import dev.abacaxi.customservices.application.service.GetDuimpModelService;
import dev.abacaxi.customservices.application.port.out.CustomsDeclarationConsultationRepository;
import dev.abacaxi.customservices.application.port.out.CustomsDeclarationEventPublisher;
import dev.abacaxi.customservices.application.port.out.CustomsDeclarationRepository;
import dev.abacaxi.customservices.application.port.out.SiscomexDuimpPort;
import dev.abacaxi.customservices.application.service.ConsultCustomsDeclarationService;
import dev.abacaxi.customservices.application.service.ReceiveDuimpStatusNotificationService;
import dev.abacaxi.customservices.application.service.RegisterCustomsDeclarationService;
import dev.abacaxi.customservices.infrastructure.siscomex.duimp.mapper.SiscomexDuimpStatusMapper;
import tools.jackson.databind.json.JsonMapper;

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
            CustomsDeclarationRepository repository,
            CustomsDeclarationEventPublisher eventPublisher,
            SiscomexDuimpStatusMapper statusMapper
    ) {
        return new ReceiveDuimpStatusNotificationService(
                repository,
                eventPublisher,
                statusMapper
        );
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

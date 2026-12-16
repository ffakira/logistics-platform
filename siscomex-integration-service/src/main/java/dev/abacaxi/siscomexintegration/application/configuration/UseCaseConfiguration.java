package dev.abacaxi.siscomexintegration.application.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import dev.abacaxi.siscomexintegration.application.port.in.ConsultCustomsDeclarationUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.CreateDuimpDraftUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.GetDuimpItemsModelUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.GetDuimpModelUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.GetDuimpRegistrationModelUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.ReceiveDuimpStatusNotificationUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.ReceiveSiscomexWebhookNotificationUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.RegisterCustomsDeclarationUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.SaveDuimpItemsUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.SiscomexCatpUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.UpdateDuimpItemsUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.DeleteDuimpItemUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.UpdateDuimpUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.CustomsDeclarationConsultationRepository;
import dev.abacaxi.siscomexintegration.application.port.out.CustomsDeclarationRepository;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexCatpPort;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;
import dev.abacaxi.siscomexintegration.application.service.ConsultCustomsDeclarationService;
import dev.abacaxi.siscomexintegration.application.service.CreateDuimpDraftService;
import dev.abacaxi.siscomexintegration.application.service.GetDuimpItemsModelService;
import dev.abacaxi.siscomexintegration.application.service.GetDuimpModelService;
import dev.abacaxi.siscomexintegration.application.service.GetDuimpRegistrationModelService;
import dev.abacaxi.siscomexintegration.application.service.PersistSiscomexWebhookNotificationService;
import dev.abacaxi.siscomexintegration.application.service.ProcessSiscomexWebhookNotificationService;
import dev.abacaxi.siscomexintegration.application.service.ReceiveDuimpStatusNotificationService;
import dev.abacaxi.siscomexintegration.application.service.ReceiveSiscomexWebhookNotificationService;
import dev.abacaxi.siscomexintegration.application.service.RecordSiscomexNotificationFailureService;
import dev.abacaxi.siscomexintegration.application.service.RegisterCustomsDeclarationService;
import dev.abacaxi.siscomexintegration.application.service.SaveDuimpItemsService;
import dev.abacaxi.siscomexintegration.application.service.SiscomexCatpService;
import dev.abacaxi.siscomexintegration.application.service.UpdateDuimpItemsService;
import dev.abacaxi.siscomexintegration.application.service.DeleteDuimpItemService;
import dev.abacaxi.siscomexintegration.application.service.UpdateDuimpService;
import dev.abacaxi.siscomexintegration.infrastructure.siscomex.duimp.mapper.SiscomexDuimpStatusMapper;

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
            CustomsDeclarationRepository repository,
            SiscomexDuimpStatusMapper statusMapper
    ) {
        return new ReceiveDuimpStatusNotificationService(
                repository,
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
    CreateDuimpDraftUseCase createDuimpDraftUseCase(
            SiscomexDuimpPort siscomexDuimpPort
    ) {
        return new CreateDuimpDraftService(siscomexDuimpPort);
    }

    @Bean
    SaveDuimpItemsUseCase saveDuimpItemsUseCase(
            SiscomexDuimpPort siscomexDuimpPort
    ) {
        return new SaveDuimpItemsService(siscomexDuimpPort);
    }

    @Bean
    UpdateDuimpItemsUseCase updateDuimpItemsUseCase(
            SiscomexDuimpPort siscomexDuimpPort
    ) {
        return new UpdateDuimpItemsService(siscomexDuimpPort);
    }

    @Bean
    ReceiveSiscomexWebhookNotificationUseCase receiveSiscomexWebhookNotificationUseCase(
            PersistSiscomexWebhookNotificationService persistenceService,
            ProcessSiscomexWebhookNotificationService processingService,
            RecordSiscomexNotificationFailureService failureService
    ) {
        return new ReceiveSiscomexWebhookNotificationService(
                persistenceService,
                processingService,
                failureService
        );
    }

    @Bean
    SiscomexCatpUseCase siscomexCatpUseCase(
            SiscomexCatpPort siscomexCatpPort
    ) {
        return new SiscomexCatpService(siscomexCatpPort);
    }

    @Bean
    UpdateDuimpUseCase updateDuimpUseCase(
            SiscomexDuimpPort siscomexDuimpPort
    ) {
        return new UpdateDuimpService(siscomexDuimpPort);
    }
    
    @Bean
    DeleteDuimpItemUseCase deleteDuimpItemUseCase(
            SiscomexDuimpPort siscomexDuimpPort
    ) {
        return new DeleteDuimpItemService(siscomexDuimpPort);
    }
}

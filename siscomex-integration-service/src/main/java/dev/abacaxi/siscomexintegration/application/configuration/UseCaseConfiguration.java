package dev.abacaxi.siscomexintegration.application.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import dev.abacaxi.siscomexintegration.application.port.in.ConsultCustomsDeclarationUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.CreateDuimpDraftUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.CreateDuimpRectificationUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.DeleteDuimpItemUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.DeleteDuimpUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.DuimpDiagnosticUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.DuimpQueryUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.EDocexUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.GetDuimpItemsModelUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.GetDuimpModelUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.GetDuimpRegistrationModelUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.ReceiveDuimpStatusNotificationUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.ReceiveSiscomexWebhookNotificationUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.RegisterCustomsDeclarationUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.RequestDuimpRegistrationUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.SaveDuimpItemsUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.SiscomexCatpUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.UnlockDuimpDiagnosticUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.UpdateDuimpItemsUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.UpdateDuimpUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.CustomsDeclarationConsultationRepository;
import dev.abacaxi.siscomexintegration.application.port.out.CustomsDeclarationRepository;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexCatpPort;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;
import dev.abacaxi.siscomexintegration.application.service.ConsultCustomsDeclarationService;
import dev.abacaxi.siscomexintegration.application.service.CreateDuimpDraftService;
import dev.abacaxi.siscomexintegration.application.service.CreateDuimpRectificationService;
import dev.abacaxi.siscomexintegration.application.service.DeleteDuimpItemService;
import dev.abacaxi.siscomexintegration.application.service.DeleteDuimpService;
import dev.abacaxi.siscomexintegration.application.service.DuimpDiagnosticService;
import dev.abacaxi.siscomexintegration.application.service.DuimpQueryService;
import dev.abacaxi.siscomexintegration.application.service.EDocexService;
import dev.abacaxi.siscomexintegration.application.service.GetDuimpItemsModelService;
import dev.abacaxi.siscomexintegration.application.service.GetDuimpModelService;
import dev.abacaxi.siscomexintegration.application.service.GetDuimpRegistrationModelService;
import dev.abacaxi.siscomexintegration.application.service.PersistSiscomexWebhookNotificationService;
import dev.abacaxi.siscomexintegration.application.service.ProcessSiscomexWebhookNotificationService;
import dev.abacaxi.siscomexintegration.application.service.ReceiveDuimpStatusNotificationService;
import dev.abacaxi.siscomexintegration.application.service.ReceiveSiscomexWebhookNotificationService;
import dev.abacaxi.siscomexintegration.application.service.RecordSiscomexNotificationFailureService;
import dev.abacaxi.siscomexintegration.application.service.RegisterCustomsDeclarationService;
import dev.abacaxi.siscomexintegration.application.service.RequestDuimpRegistrationService;
import dev.abacaxi.siscomexintegration.application.service.SaveDuimpItemsService;
import dev.abacaxi.siscomexintegration.application.service.SiscomexCatpService;
import dev.abacaxi.siscomexintegration.application.service.UnlockDuimpDiagnosticService;
import dev.abacaxi.siscomexintegration.application.service.UpdateDuimpItemsService;
import dev.abacaxi.siscomexintegration.application.service.UpdateDuimpService;
import dev.abacaxi.siscomexintegration.infrastructure.siscomex.duimp.mapper.SiscomexDuimpStatusMapper;

/** Configures application use-case implementations and their dependencies. */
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
            SiscomexDuimpPort port,
            SiscomexDuimpStatusMapper statusMapper
    ) {
        return new ConsultCustomsDeclarationService(
                repository,
                consultationRepository,
                port,
                statusMapper
        );
    }

    @Bean
    ReceiveDuimpStatusNotificationUseCase receiveDuimpStatusNotificationUseCase(
            CustomsDeclarationRepository repository,
            SiscomexDuimpStatusMapper statusMapper
    ) {
        return new ReceiveDuimpStatusNotificationService(repository, statusMapper);
    }

    @Bean
    GetDuimpModelUseCase getDuimpModelUseCase(SiscomexDuimpPort port) {
        return new GetDuimpModelService(port);
    }

    @Bean
    GetDuimpItemsModelUseCase getDuimpItemsModelUseCase(SiscomexDuimpPort port) {
        return new GetDuimpItemsModelService(port);
    }

    @Bean
    GetDuimpRegistrationModelUseCase getDuimpRegistrationModelUseCase(SiscomexDuimpPort port) {
        return new GetDuimpRegistrationModelService(port);
    }

    @Bean
    CreateDuimpDraftUseCase createDuimpDraftUseCase(SiscomexDuimpPort port) {
        return new CreateDuimpDraftService(port);
    }

    @Bean
    SaveDuimpItemsUseCase saveDuimpItemsUseCase(SiscomexDuimpPort port) {
        return new SaveDuimpItemsService(port);
    }

    @Bean
    UpdateDuimpItemsUseCase updateDuimpItemsUseCase(SiscomexDuimpPort port) {
        return new UpdateDuimpItemsService(port);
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
    SiscomexCatpUseCase siscomexCatpUseCase(SiscomexCatpPort port) {
        return new SiscomexCatpService(port);
    }

    @Bean
    UpdateDuimpUseCase updateDuimpUseCase(SiscomexDuimpPort port) {
        return new UpdateDuimpService(port);
    }

    @Bean
    DeleteDuimpItemUseCase deleteDuimpItemUseCase(SiscomexDuimpPort port) {
        return new DeleteDuimpItemService(port);
    }

    @Bean
    CreateDuimpRectificationUseCase createDuimpRectificationUseCase(SiscomexDuimpPort port) {
        return new CreateDuimpRectificationService(port);
    }

    @Bean
    DeleteDuimpUseCase deleteDuimpUseCase(SiscomexDuimpPort port) {
        return new DeleteDuimpService(port);
    }

    @Bean
    UnlockDuimpDiagnosticUseCase unlockDuimpDiagnosticUseCase(SiscomexDuimpPort port) {
        return new UnlockDuimpDiagnosticService(port);
    }

    @Bean
    RequestDuimpRegistrationUseCase requestDuimpRegistrationUseCase(SiscomexDuimpPort port) {
        return new RequestDuimpRegistrationService(port);
    }

    @Bean
    DuimpQueryUseCase duimpQueryUseCase(SiscomexDuimpPort port) {
        return new DuimpQueryService(port);
    }

    @Bean
    DuimpDiagnosticUseCase duimpDiagnosticUseCase(SiscomexDuimpPort port) {
        return new DuimpDiagnosticService(port);
    }

    @Bean
    EDocexUseCase edocexUseCase(SiscomexDuimpPort port) {
        return new EDocexService(port);
    }
}

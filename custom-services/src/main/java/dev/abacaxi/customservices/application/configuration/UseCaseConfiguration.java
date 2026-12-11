package dev.abacaxi.customservices.application.configuration;

import dev.abacaxi.customservices.application.port.in.ConsultCustomsDeclarationUseCase;
import dev.abacaxi.customservices.application.port.in.ReceiveDuimpStatusNotificationUseCase;
import dev.abacaxi.customservices.application.port.in.RegisterCustomsDeclarationUseCase;
import dev.abacaxi.customservices.application.port.out.CustomsDeclarationEventPublisher;
import dev.abacaxi.customservices.application.port.out.CustomsDeclarationRepository;
import dev.abacaxi.customservices.application.port.out.SiscomexDuimpPort;
import dev.abacaxi.customservices.application.service.ConsultCustomsDeclarationService;
import dev.abacaxi.customservices.application.service.ReceiveDuimpStatusNotificationService;
import dev.abacaxi.customservices.application.service.RegisterCustomsDeclarationService;
import dev.abacaxi.customservices.infrastructure.siscomex.mapper.SiscomexDuimpStatusMapper;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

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
            SiscomexDuimpPort siscomexDuimpPort
    ) {
        return new ConsultCustomsDeclarationService(
                repository,
                siscomexDuimpPort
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

}

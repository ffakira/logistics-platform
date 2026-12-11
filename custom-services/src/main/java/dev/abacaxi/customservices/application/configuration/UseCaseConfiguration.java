package dev.abacaxi.customservices.application.configuration;

import dev.abacaxi.customservices.application.port.in.RegisterCustomsDeclarationUseCase;
import dev.abacaxi.customservices.application.port.out.CustomsDeclarationRepository;
import dev.abacaxi.customservices.application.service.RegisterCustomsDeclarationService;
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

}

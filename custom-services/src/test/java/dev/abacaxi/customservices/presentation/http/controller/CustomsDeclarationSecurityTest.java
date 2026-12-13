package dev.abacaxi.customservices.presentation.http.controller;

import java.util.Optional;
import java.util.UUID;

import dev.abacaxi.customservices.application.port.in.ConsultCustomsDeclarationUseCase;
import dev.abacaxi.customservices.application.port.in.GetDuimpItemsModelUseCase;
import dev.abacaxi.customservices.application.port.in.GetDuimpModelUseCase;
import dev.abacaxi.customservices.application.port.in.GetDuimpRegistrationModelUseCase;
import dev.abacaxi.customservices.application.port.in.RegisterCustomsDeclarationUseCase;
import dev.abacaxi.customservices.application.port.out.CustomsDeclarationRepository;
import dev.abacaxi.customservices.application.port.out.SiscomexDuimpPort;
import dev.abacaxi.customservices.infrastructure.security.SecurityConfiguration;
import dev.abacaxi.customservices.infrastructure.security.ServiceAuthorization;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        CustomsDeclarationController.class,
        CustomsDeclarationConsultationController.class
})
@TestPropertySource(properties = {
        "spring.cloud.config.enabled=false",
        "spring.cloud.config.import-check.enabled=false"
})
@Import({
        SecurityConfiguration.class,
        ServiceAuthorization.class
})
class CustomsDeclarationSecurityTest {

    private static final String USER_CLIENT = "logistics-cli";

    private static final String SHIPMENT_SERVICE_CLIENT =
            "logistics-shipment-service";

    private static final UUID DECLARATION_ID =
            UUID.fromString("00000000-0000-0000-0000-000000000001");

    private static final SimpleGrantedAuthority CUSTOM_SERVICES_READ =
            new SimpleGrantedAuthority("ROLE_CUSTOM_SERVICES_READ");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @MockitoBean
    private RegisterCustomsDeclarationUseCase registerCustomsDeclaration;

    @MockitoBean
    private CustomsDeclarationRepository customsDeclarationRepository;

    @MockitoBean
    private ConsultCustomsDeclarationUseCase consultCustomsDeclaration;

    @MockitoBean
    private GetDuimpModelUseCase getDuimpModel;

    @MockitoBean
    private GetDuimpItemsModelUseCase getDuimpItemsModel;

    @MockitoBean
    private GetDuimpRegistrationModelUseCase getDuimpRegistrationModel;

    @MockitoBean
    private SiscomexDuimpPort siscomexDuimpPort;

    @Test
    void shouldRejectUnauthenticatedDeclarationRead() throws Exception {
        mockMvc.perform(get("/api/customs-declarations/{id}", DECLARATION_ID))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectUnknownClientDeclarationRead() throws Exception {
        mockMvc.perform(get("/api/customs-declarations/{id}", DECLARATION_ID)
                        .with(jwt().jwt(token -> token.claim("azp", "unknown-client"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowUserDeclarationRead() throws Exception {
        when(customsDeclarationRepository.findById(DECLARATION_ID))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/customs-declarations/{id}", DECLARATION_ID)
                        .with(jwt().jwt(token -> token.claim("azp", USER_CLIENT))))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldAllowShipmentServiceDeclarationReadWithRequiredRole()
            throws Exception {

        when(customsDeclarationRepository.findById(DECLARATION_ID))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/customs-declarations/{id}", DECLARATION_ID)
                        .with(jwt()
                                .jwt(token -> token.claim(
                                        "azp",
                                        SHIPMENT_SERVICE_CLIENT
                                ))
                                .authorities(CUSTOM_SERVICES_READ)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectShipmentServiceDeclarationReadWithoutRequiredRole()
            throws Exception {

        mockMvc.perform(get("/api/customs-declarations/{id}", DECLARATION_ID)
                        .with(jwt().jwt(token -> token.claim(
                                "azp",
                                SHIPMENT_SERVICE_CLIENT
                        ))))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectShipmentServiceDeclarationCreation() throws Exception {
        mockMvc.perform(post("/api/customs-declarations")
                        .contentType("application/json")
                        .content("""
                            {
                                "type": "DUIMP",
                                "declarationNumber": "TEST-001"
                            }
                            """)
                        .with(jwt().jwt(token -> token.claim(
                                "azp",
                                SHIPMENT_SERVICE_CLIENT
                        ))))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectShipmentServiceConsultation() throws Exception {
        mockMvc.perform(get(
                        "/api/customs-declarations/{id}/consult",
                        DECLARATION_ID
                )
                        .param("version", "0000")
                        .with(jwt().jwt(token -> token.claim(
                                "azp",
                                SHIPMENT_SERVICE_CLIENT
                        ))))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectShipmentServiceSiscomexModelAccess() throws Exception {
        mockMvc.perform(get("/api/customs-declarations/siscomex/model")
                        .param("number", "test")
                        .param("version", "0000")
                        .with(jwt().jwt(token -> token.claim(
                                "azp",
                                SHIPMENT_SERVICE_CLIENT
                        ))))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowUserConsultation() throws Exception {
        when(consultCustomsDeclaration.consult(DECLARATION_ID, "0000"))
                .thenReturn("{}");

        mockMvc.perform(get(
                        "/api/customs-declarations/{id}/consult",
                        DECLARATION_ID
                )
                        .param("version", "0000")
                        .with(jwt().jwt(token -> token.claim("azp", USER_CLIENT))))
                .andExpect(status().isOk());
    }
}

package dev.abacaxi.siscomexintegration.presentation.http.controller;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import dev.abacaxi.siscomexintegration.application.port.in.RegisterCustomsDeclarationUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.RequestDuimpRegistrationUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.SaveDuimpItemsUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.SiscomexCatpUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.UnlockDuimpDiagnosticUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.UpdateDuimpItemsUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.UpdateDuimpUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.CustomsDeclarationRepository;
import dev.abacaxi.siscomexintegration.infrastructure.security.SecurityConfiguration;
import dev.abacaxi.siscomexintegration.infrastructure.security.ServiceAuthorization;

@WebMvcTest(
    controllers = {
        CustomsDeclarationController.class,
        CustomsDeclarationConsultationController.class,
        DuimpDraftController.class,
        DuimpQueryController.class,
        DuimpDiagnosticController.class,
        DuimpRegistrationController.class,
        EDocexController.class,
        SiscomexCatpController.class
    },
    properties = {
        "siscomex.base-url=https://localhost",
        "siscomex.client-id=test-client",
        "siscomex.client-secret=test-secret"
    }
)
@TestPropertySource(properties = {
        "spring.cloud.config.enabled=false",
        "spring.cloud.config.import-check.enabled=false"
})
@Import({SecurityConfiguration.class, ServiceAuthorization.class})
class CustomsDeclarationSecurityTest {

    private static final String USER_CLIENT = "logistics-cli";
    private static final String IMPORT_MANAGEMENT_SERVICE_CLIENT =
            "logistics-import-management-service";
    private static final String CNPJ_ROOT = "27088559056";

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
    private CreateDuimpDraftUseCase createDuimpDraft;

    @MockitoBean
    private GetDuimpModelUseCase getDuimpModel;

    @MockitoBean
    private GetDuimpItemsModelUseCase getDuimpItemsModel;

    @MockitoBean
    private GetDuimpRegistrationModelUseCase getDuimpRegistrationModel;

    @MockitoBean
    private SaveDuimpItemsUseCase saveDuimpItemsUseCase;

    @MockitoBean
    private UpdateDuimpItemsUseCase updateDuimpItemsUseCase;

    @MockitoBean
    private SiscomexCatpUseCase siscomexCatpUseCase;

    @MockitoBean
    private UpdateDuimpUseCase updateDuimpUseCase;

    @MockitoBean
    private DeleteDuimpItemUseCase deleteDuimpItemUseCase;

    @MockitoBean
    private CreateDuimpRectificationUseCase createDuimpRectificationUseCase;

    @MockitoBean
    private DeleteDuimpUseCase deleteDuimpUseCase;

    @MockitoBean
    private UnlockDuimpDiagnosticUseCase unlockDuimpDiagnosticUseCase;

    @MockitoBean
    private RequestDuimpRegistrationUseCase requestDuimpRegistrationUseCase;

    @MockitoBean
    private DuimpQueryUseCase duimpQueryUseCase;

    @MockitoBean
    private DuimpDiagnosticUseCase duimpDiagnosticUseCase;

    @MockitoBean
    private EDocexUseCase edocexUseCase;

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
    void shouldAllowImportManagementDeclarationReadWithRequiredRole() throws Exception {
        when(customsDeclarationRepository.findById(DECLARATION_ID))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/customs-declarations/{id}", DECLARATION_ID)
                        .with(jwt().jwt(token -> token
                                .claim("azp", IMPORT_MANAGEMENT_SERVICE_CLIENT))
                                .authorities(CUSTOM_SERVICES_READ)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectImportManagementDeclarationReadWithoutRequiredRole() throws Exception {
        mockMvc.perform(get("/api/customs-declarations/{id}", DECLARATION_ID)
                        .with(jwt().jwt(token -> token
                                .claim("azp", IMPORT_MANAGEMENT_SERVICE_CLIENT))))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectImportManagementDeclarationCreation() throws Exception {
        mockMvc.perform(post("/api/customs-declarations")
                        .contentType("application/json")
                        .content("{\"type\":\"DUIMP\",\"declarationNumber\":\"TEST-001\"}")
                        .with(jwt().jwt(token -> token
                                .claim("azp", IMPORT_MANAGEMENT_SERVICE_CLIENT))))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectImportManagementConsultation() throws Exception {
        mockMvc.perform(get(
                        "/api/customs-declarations/{id}/consult",
                        DECLARATION_ID
                )
                        .param("version", "0000")
                        .with(jwt().jwt(token -> token
                                .claim("azp", IMPORT_MANAGEMENT_SERVICE_CLIENT))))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectImportManagementSiscomexModelAccess() throws Exception {
        mockMvc.perform(get("/api/customs-declarations/siscomex/model")
                        .param("number", "test")
                        .param("version", "0000")
                        .with(jwt().jwt(token -> token
                                .claim("azp", IMPORT_MANAGEMENT_SERVICE_CLIENT))))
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

    @Test
    void shouldRejectUnauthenticatedCatpProductSearch() throws Exception {
        mockMvc.perform(get("/api/siscomex/catp/products"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectUnknownClientCatpProductSearch() throws Exception {
        mockMvc.perform(get("/api/siscomex/catp/products")
                        .param("cpfCnpjRaiz", CNPJ_ROOT)
                        .with(jwt().jwt(token -> token.claim("azp", "unknown-client"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowUserCatpProductSearch() throws Exception {
        when(siscomexCatpUseCase.searchProducts(
                org.mockito.ArgumentMatchers.anyMap()
        )).thenReturn("{\"produtos\":[]}");

        mockMvc.perform(get("/api/siscomex/catp/products")
                        .param("cpfCnpjRaiz", CNPJ_ROOT)
                        .with(jwt().jwt(token -> token.claim("azp", USER_CLIENT))))
                .andExpect(status().isOk());
    }
}

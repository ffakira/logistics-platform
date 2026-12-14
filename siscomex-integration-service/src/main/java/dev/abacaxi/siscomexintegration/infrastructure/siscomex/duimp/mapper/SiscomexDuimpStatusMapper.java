package dev.abacaxi.siscomexintegration.infrastructure.siscomex.duimp.mapper;

import java.util.Optional;

import org.springframework.stereotype.Component;

import dev.abacaxi.siscomexintegration.domain.model.DeclarationStatus;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Component
public class SiscomexDuimpStatusMapper {

    private final JsonMapper jsonMapper;

    public SiscomexDuimpStatusMapper(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    public Optional<DeclarationStatus> map(String siscomexStatus) {
        if (siscomexStatus == null) {
            return Optional.empty();
        }

        return switch (siscomexStatus) {
            case "REGISTRADA_AGUARDANDO_CANAL" ->
                    Optional.of(DeclarationStatus.PROCESSING);

            case "EM_CONFERENCIA_SELECIONADA" ->
                    Optional.of(DeclarationStatus.UNDER_REVIEW);

            case "DESEMBARACADA_AGUARDANDO_PENDENCIA_TRIBUTOS_ESTADUAIS",
                 "DESEMBARACADA_AGUARDANDO_ENTREGA_CARGA",
                 "DESEMBARACADA_CARGA_ENTREGUE" ->
                    Optional.of(DeclarationStatus.CLEARED);

            case "CANCELADA_PELA_ADUANA",
                 "CANCELADA_POR_APURACAO" ->
                    Optional.of(DeclarationStatus.CANCELLED);

            default -> Optional.empty();
        };
    }

    public Optional<DeclarationStatus> mapResponse(String response) {
        try {
            JsonNode root = jsonMapper.readTree(response);

            String siscomexStatus = root
                    .path("situacao")
                    .path("situacaoDuimp")
                    .asString(null);

            return map(siscomexStatus);
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

}

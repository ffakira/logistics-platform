package dev.abacaxi.customservices.infrastructure.siscomex.mapper;

import java.util.Optional;

import org.springframework.stereotype.Component;

import dev.abacaxi.customservices.domain.model.DeclarationStatus;

@Component
public class SiscomexDuimpStatusMapper {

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

}

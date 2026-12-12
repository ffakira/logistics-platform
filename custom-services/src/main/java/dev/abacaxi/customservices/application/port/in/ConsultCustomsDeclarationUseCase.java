package dev.abacaxi.customservices.application.port.in;

import java.util.UUID;

public interface ConsultCustomsDeclarationUseCase {

    String consult(UUID declarationId, String version);

}

package dev.abacaxi.importmanagement.infrastructure.grpc;

import java.time.Instant;
import java.util.UUID;

import org.springframework.grpc.server.service.GrpcService;

import dev.abacaxi.importmanagement.application.model.CustomsEvent;
import dev.abacaxi.importmanagement.application.port.in.ReceiveCustomsEventUseCase;
import dev.abacaxi.importmanagement.infrastructure.grpc.security.InternalServiceTokenServerInterceptor;
import dev.abacaxi.logistics.contracts.customs.v1.CustomsEventAcknowledgement;
import dev.abacaxi.logistics.contracts.customs.v1.CustomsEventReceiverGrpc;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import tools.jackson.databind.json.JsonMapper;

@GrpcService(interceptors = InternalServiceTokenServerInterceptor.class)
public class CustomsEventGrpcService
        extends CustomsEventReceiverGrpc.CustomsEventReceiverImplBase {

    private final ReceiveCustomsEventUseCase receiveCustomsEvent;
    private final JsonMapper jsonMapper;

    public CustomsEventGrpcService(
            ReceiveCustomsEventUseCase receiveCustomsEvent,
            JsonMapper jsonMapper
    ) {
        this.receiveCustomsEvent = receiveCustomsEvent;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void publishCustomsEvent(
            dev.abacaxi.logistics.contracts.customs.v1.CustomsEvent request,
            StreamObserver<CustomsEventAcknowledgement> responseObserver
    ) {
        try {
            UUID eventId = UUID.fromString(request.getEventId());
            UUID declarationId = UUID.fromString(request.getDeclarationId());

            Instant occurredAt = request.getOccurredAt().isBlank()
                    ? null
                    : Instant.parse(request.getOccurredAt());

            String payloadJson = request.getPayloadJson();

            if (payloadJson.isBlank()) {
                throw new IllegalArgumentException("Payload JSON is required");
            }

            // Reject malformed JSON before entering the application layer.
            try {
                jsonMapper.readTree(payloadJson);
            } catch (tools.jackson.core.JacksonException exception) {
                throw new IllegalArgumentException("Payload must contain valid json", exception);
            }

            CustomsEvent event = new CustomsEvent(
                    eventId,
                    request.getEventType(),
                    declarationId,
                    request.getDeclarationNumber(),
                    request.getDeclarationVersion(),
                    request.getStatus(),
                    occurredAt,
                    payloadJson
            );

            boolean inserted = receiveCustomsEvent.receive(event);

            responseObserver.onNext(
                    CustomsEventAcknowledgement.newBuilder()
                            .setEventId(eventId.toString())
                            .setAccepted(true)
                            .setDuplicate(!inserted)
                            .build()
            );
            responseObserver.onCompleted();

        } catch (IllegalArgumentException exception) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT
                            .withDescription(exception.getMessage())
                            .withCause(exception)
                            .asRuntimeException()
            );

        } catch (IllegalStateException exception) {
            responseObserver.onError(
                    Status.FAILED_PRECONDITION
                            .withDescription(exception.getMessage())
                            .withCause(exception)
                            .asRuntimeException()
            );

        } catch (Exception exception) {
            responseObserver.onError(
                    Status.UNAVAILABLE
                            .withDescription("Unable to persist customs event")
                            .withCause(exception)
                            .asRuntimeException()
            );
        }
    }
}

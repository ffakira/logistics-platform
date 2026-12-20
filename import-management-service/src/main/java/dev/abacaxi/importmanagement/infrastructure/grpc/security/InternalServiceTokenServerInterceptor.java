package dev.abacaxi.importmanagement.infrastructure.grpc.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.grpc.Metadata;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;
import io.grpc.Status;

@Component
public class InternalServiceTokenServerInterceptor implements ServerInterceptor {

    public static final Metadata.Key<String> TOKEN_HEADER = Metadata.Key.of(
            "x-internal-service-token",
            Metadata.ASCII_STRING_MARSHALLER
    );

    private final byte[] expectedToken;

    public InternalServiceTokenServerInterceptor(
            @Value("${customs.events.grpc.shared-secret}") String sharedSecret
    ) {
        if (sharedSecret == null || sharedSecret.isBlank()) {
            throw new IllegalArgumentException(
                    "customs.events.grpc.shared-secret must be configured"
            );
        }

        this.expectedToken = sharedSecret.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
            ServerCall<ReqT, RespT> call,
            Metadata headers,
            ServerCallHandler<ReqT, RespT> next
    ) {
        String supplied = headers.get(TOKEN_HEADER);

        byte[] suppliedToken = supplied == null
                ? new byte[0]
                : supplied.getBytes(StandardCharsets.UTF_8);

        if (!MessageDigest.isEqual(expectedToken, suppliedToken)) {
            call.close(Status.UNAUTHENTICATED, new Metadata());
            return new ServerCall.Listener<>() {};
        }

        return next.startCall(call, headers);
    }
}

package dev.abacaxi.siscomexintegration.presentation.http.exception;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Parses validation-error payloads returned by the Siscomex API.
 *
 * <p>Supports the Siscomex envelope containing {@code message},
 * {@code errors} and optional {@code internal-code}.</p>
 */
final class SiscomexErrorParser {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private SiscomexErrorParser() {
    }

    /**
     * Parses a Siscomex error response.
     *
     * @param responseBody the upstream response body
     * @return structured error details, if recognised
     */
    static Optional<SiscomexErrorDetails> parse(String responseBody) {
        if (responseBody == null || responseBody.isBlank()) {
            return Optional.empty();
        }

        try {
            JsonNode root = MAPPER.readTree(responseBody);

            if (root == null || !root.isObject()) {
                return Optional.empty();
            }

            String message = text(root.get("message"));
            String internalCode = text(root.get("internal-code"));

            List<SiscomexErrorDetails.SiscomexError> errors =
                    parseErrors(root.get("errors"));

            if (message == null && internalCode == null && errors.isEmpty()) {
                return Optional.empty();
            }

            return Optional.of(new SiscomexErrorDetails(
                    message,
                    errors,
                    internalCode
            ));
        } catch (Exception ignored) {
            return Optional.empty();
        }
    }

    private static List<SiscomexErrorDetails.SiscomexError> parseErrors(
            JsonNode errorsNode
    ) {
        if (errorsNode == null || !errorsNode.isArray()) {
            return List.of();
        }

        List<SiscomexErrorDetails.SiscomexError> errors = new ArrayList<>();

        for (JsonNode error : errorsNode) {
            if (!error.isObject()) {
                continue;
            }

            String code = text(error.get("code"));
            String message = text(error.get("message"));

            if (code != null || message != null) {
                errors.add(new SiscomexErrorDetails.SiscomexError(
                        code,
                        message
                ));
            }
        }

        return errors;
    }

    private static String text(JsonNode node) {
        return node != null && node.isValueNode() && !node.isNull()
                ? node.asText()
                : null;
    }
}

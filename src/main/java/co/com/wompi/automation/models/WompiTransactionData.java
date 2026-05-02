package co.com.wompi.automation.models;

import co.com.wompi.automation.utils.IntegritySignatureGenerator;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import lombok.Builder;
import lombok.Getter;

@Builder(toBuilder = true)
@Getter
public class WompiTransactionData {
    private static final String PSE_PAYMENT_METHOD_TYPE = "PSE";
    private static final String ACCEPTANCE_TOKEN_FIELD = "acceptance_token";
    private static final String AMOUNT_IN_CENTS_FIELD = "amount_in_cents";
    private static final String CURRENCY_FIELD = "currency";
    private static final String REFERENCE_FIELD = "reference";

    private String reference;
    private Long amountInCents;
    private String currency;
    private String customerEmail;
    private String phoneNumber;
    private Integer userType;
    private String userLegalIdType;
    private String userLegalId;
    private String financialInstitutionCode;
    private String paymentDescription;
    private String redirectUrl;
    private String acceptanceToken;
    private String acceptPersonalAuth;
    private String signature;

    public static WompiTransactionData validPseTransaction(String acceptanceToken, String personalDataToken) {
        return WompiTransactionData.builder()
                .reference(uniqueReference())
                .amountInCents(150000L)
                .currency("COP")
                .customerEmail("qa.wompi@example.com")
                .phoneNumber("3107654321")
                .userType(0)
                .userLegalIdType("CC")
                .userLegalId("1099888777")
                .financialInstitutionCode("1")
                .paymentDescription("Pago prueba Wompi PSE")
                .redirectUrl("https://comercio.example.com/resumen")
                .acceptanceToken(acceptanceToken)
                .acceptPersonalAuth(personalDataToken)
                .build();
    }

    public WompiTransactionData withInvalidCase(String caseId) {
        return switch (caseId) {
            case "monto_cero" -> toBuilder()
                    .amountInCents(0L)
                    .build();
            case "amount_in_cents_ausente", "currency_ausente", "reference_ausente", "token_aceptacion_ausente",
                 "body_vacio" -> this;
            case "amount_in_cents_negativo" -> toBuilder()
                    .amountInCents(-1L)
                    .build();
            case "amount_in_cents_mayor_maximo" -> toBuilder()
                    .amountInCents(100000000000001L)
                    .build();
            case "moneda_invalida", "currency_invalida" -> toBuilder()
                    .currency("USD")
                    .build();
            case "reference_mayor_255" -> toBuilder()
                    .reference("WOMPI-PSE-" + "A".repeat(256))
                    .build();
            case "firma_invalida" -> toBuilder()
                    .signature("invalid-signature")
                    .build();
            case "documento_invalido" -> toBuilder()
                    .userLegalIdType("PASSPORT")
                    .build();
            default -> throw new IllegalArgumentException("Caso negativo PSE no soportado: " + caseId);
        };
    }

    public static Set<String> omittedFieldsFor(String caseId) {
        if ("token_aceptacion_ausente".equals(caseId)) {
            return Set.of(ACCEPTANCE_TOKEN_FIELD);
        }
        if ("amount_in_cents_ausente".equals(caseId)) {
            return Set.of(AMOUNT_IN_CENTS_FIELD);
        }
        if ("reference_ausente".equals(caseId)) {
            return Set.of(REFERENCE_FIELD);
        }
        if ("currency_ausente".equals(caseId)) {
            return Set.of(CURRENCY_FIELD);
        }
        if ("body_vacio".equals(caseId)) {
            return Set.of(
                    ACCEPTANCE_TOKEN_FIELD,
                    "accept_personal_auth",
                    AMOUNT_IN_CENTS_FIELD,
                    CURRENCY_FIELD,
                    "signature",
                    "customer_email",
                    REFERENCE_FIELD,
                    "payment_method_type",
                    "payment_method",
                    "redirect_url"
            );
        }
        return Set.of();
    }

    public Map<String, Object> toPseBody(Set<String> omittedFields, String integrityKey) {
        Map<String, Object> paymentMethod = new LinkedHashMap<>();
        putIfAllowed(paymentMethod, "type", PSE_PAYMENT_METHOD_TYPE, omittedFields);
        putIfAllowed(paymentMethod, "user_type", userType, omittedFields);
        putIfAllowed(paymentMethod, "user_legal_id_type", userLegalIdType, omittedFields);
        putIfAllowed(paymentMethod, "user_legal_id", userLegalId, omittedFields);
        putIfAllowed(paymentMethod, "financial_institution_code", financialInstitutionCode, omittedFields);
        putIfAllowed(paymentMethod, "payment_description", paymentDescription, omittedFields);
        putIfAllowed(paymentMethod, "phone_number", phoneNumber, omittedFields);

        Map<String, Object> transactionBody = new LinkedHashMap<>();
        putIfAllowed(transactionBody, ACCEPTANCE_TOKEN_FIELD, acceptanceToken, omittedFields);
        putIfAllowed(transactionBody, "accept_personal_auth", acceptPersonalAuth, omittedFields);
        putIfAllowed(transactionBody, AMOUNT_IN_CENTS_FIELD, amountInCents, omittedFields);
        putIfAllowed(transactionBody, CURRENCY_FIELD, currency, omittedFields);
        putIfAllowed(transactionBody, "signature", resolvedSignature(integrityKey), omittedFields);
        putIfAllowed(transactionBody, "customer_email", customerEmail, omittedFields);
        putIfAllowed(transactionBody, REFERENCE_FIELD, reference, omittedFields);
        putIfAllowed(transactionBody, "payment_method_type", PSE_PAYMENT_METHOD_TYPE, omittedFields);
        putIfAllowed(transactionBody, "payment_method", paymentMethod, omittedFields);
        putIfAllowed(transactionBody, "redirect_url", redirectUrl, omittedFields);
        return transactionBody;
    }

    private static String uniqueReference() {
        return "WOMPI-PSE-" + Instant.now().toEpochMilli();
    }

    private void putIfAllowed(Map<String, Object> values, String fieldName, Object value, Set<String> omittedFields) {
        if (!omittedFields.contains(fieldName)) {
            values.put(fieldName, value);
        }
    }

    private String resolvedSignature(String integrityKey) {
        if (signature != null && !signature.isBlank()) {
            return signature;
        }

        return IntegritySignatureGenerator.generate(reference, amountInCents, currency, integrityKey);
    }
}

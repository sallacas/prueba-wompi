package co.com.wompi.automation.models;

import co.com.wompi.automation.utils.IntegritySignatureGenerator;

import java.time.Instant;
import java.util.Map;
import java.util.Set;

import lombok.Getter;
import lombok.experimental.SuperBuilder;

@SuperBuilder(toBuilder = true)
@Getter
public abstract class WompiTransactionData {
    public static final String ACCEPTANCE_TOKEN_FIELD = "acceptance_token";
    public static final String AMOUNT_IN_CENTS_FIELD = "amount_in_cents";
    public static final String CURRENCY_FIELD = "currency";
    public static final String REFERENCE_FIELD = "reference";
    public static final String PHONE_NUMBER_FIELD = "phone_number";

    private String reference;
    private Long amountInCents;
    private String currency;
    private String customerEmail;
    private String phoneNumber;
    private String redirectUrl;
    private String acceptanceToken;
    private String acceptPersonalAuth;
    private String signature;

    public abstract WompiTransactionData withInvalidCase(String caseId);

    public abstract Map<String, Object> toBody(Set<String> omittedFields, String integrityKey);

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
        if ("telefono_nequi_ausente".equals(caseId)) {
            return Set.of(PHONE_NUMBER_FIELD);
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

    protected static String uniqueReference(String paymentMethodType) {
        return "WOMPI-" + paymentMethodType + "-" + Instant.now().toEpochMilli();
    }

    protected void putIfAllowed(Map<String, Object> values, String fieldName, Object value, Set<String> omittedFields) {
        if (!omittedFields.contains(fieldName)) {
            values.put(fieldName, value);
        }
    }

    protected String resolvedSignature(String integrityKey) {
        if (signature != null && !signature.isBlank()) {
            return signature;
        }

        return IntegritySignatureGenerator.generate(reference, amountInCents, currency, integrityKey);
    }

    protected void populateCommonBodyFields(Map<String, Object> transactionBody, Set<String> omittedFields, String integrityKey, String paymentMethodType) {
        putIfAllowed(transactionBody, ACCEPTANCE_TOKEN_FIELD, acceptanceToken, omittedFields);
        putIfAllowed(transactionBody, "accept_personal_auth", acceptPersonalAuth, omittedFields);
        putIfAllowed(transactionBody, AMOUNT_IN_CENTS_FIELD, amountInCents, omittedFields);
        putIfAllowed(transactionBody, CURRENCY_FIELD, currency, omittedFields);
        putIfAllowed(transactionBody, "signature", resolvedSignature(integrityKey), omittedFields);
        putIfAllowed(transactionBody, "customer_email", customerEmail, omittedFields);
        putIfAllowed(transactionBody, REFERENCE_FIELD, reference, omittedFields);
        putIfAllowed(transactionBody, "payment_method_type", paymentMethodType, omittedFields);
        putIfAllowed(transactionBody, "redirect_url", redirectUrl, omittedFields);
    }
}

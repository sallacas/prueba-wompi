package co.com.wompi.automation.models;

import lombok.Getter;
import lombok.experimental.SuperBuilder;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@SuperBuilder(toBuilder = true)
@Getter
public class PseTransactionData extends WompiTransactionData {

    private static final String PSE_PAYMENT_METHOD_TYPE = "PSE";

    private Integer userType;
    private String userLegalIdType;
    private String userLegalId;
    private String financialInstitutionCode;
    private String paymentDescription;

    public static PseTransactionData validPseTransaction(String acceptanceToken, String personalDataToken) {
        return PseTransactionData.builder()
                .reference(uniqueReference(PSE_PAYMENT_METHOD_TYPE))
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

    @Override
    public PseTransactionData withInvalidCase(String caseId) {
        return switch (caseId) {
            case "monto_cero" -> toBuilder().amountInCents(0L).build();
            case "amount_in_cents_ausente", "currency_ausente", "reference_ausente", "token_aceptacion_ausente", "body_vacio" -> this;
            case "amount_in_cents_negativo" -> toBuilder().amountInCents(-1L).build();
            case "amount_in_cents_mayor_maximo" -> toBuilder().amountInCents(100000000000001L).build();
            case "moneda_invalida", "currency_invalida" -> toBuilder().currency("USD").build();
            case "reference_mayor_255" -> toBuilder().reference("WOMPI-REF-" + "A".repeat(256)).build();
            case "firma_invalida" -> toBuilder().signature("invalid-signature").build();
            case "documento_invalido" -> toBuilder().userLegalIdType("PASSPORT").build();
            default -> throw new IllegalArgumentException("Caso negativo Wompi no soportado para PSE: " + caseId);
        };
    }

    @Override
    public Map<String, Object> toBody(Set<String> omittedFields, String integrityKey) {
        Map<String, Object> paymentMethod = new LinkedHashMap<>();
        putIfAllowed(paymentMethod, "type", PSE_PAYMENT_METHOD_TYPE, omittedFields);
        putIfAllowed(paymentMethod, "user_type", userType, omittedFields);
        putIfAllowed(paymentMethod, "user_legal_id_type", userLegalIdType, omittedFields);
        putIfAllowed(paymentMethod, "user_legal_id", userLegalId, omittedFields);
        putIfAllowed(paymentMethod, "financial_institution_code", financialInstitutionCode, omittedFields);
        putIfAllowed(paymentMethod, "payment_description", paymentDescription, omittedFields);
        putIfAllowed(paymentMethod, PHONE_NUMBER_FIELD, getPhoneNumber(), omittedFields);

        Map<String, Object> transactionBody = new LinkedHashMap<>();
        populateCommonBodyFields(transactionBody, omittedFields, integrityKey, PSE_PAYMENT_METHOD_TYPE);
        putIfAllowed(transactionBody, "payment_method", paymentMethod, omittedFields);

        return transactionBody;
    }
}


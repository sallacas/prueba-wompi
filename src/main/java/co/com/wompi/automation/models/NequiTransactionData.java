package co.com.wompi.automation.models;

import lombok.Getter;
import lombok.experimental.SuperBuilder;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@SuperBuilder(toBuilder = true)
@Getter
public class NequiTransactionData extends WompiTransactionData {

    private static final String NEQUI_PAYMENT_METHOD_TYPE = "NEQUI";

    public static NequiTransactionData validNequiTransaction(String acceptanceToken, String personalDataToken) {
        return NequiTransactionData.builder()
                .reference(uniqueReference(NEQUI_PAYMENT_METHOD_TYPE))
                .amountInCents(150000L)
                .currency("COP")
                .customerEmail("qa.nequi.wompi@example.com")
                .phoneNumber("3107654321")
                .redirectUrl("https://comercio.example.com/resumen")
                .acceptanceToken(acceptanceToken)
                .acceptPersonalAuth(personalDataToken)
                .build();
    }

    @Override
    public NequiTransactionData withInvalidCase(String caseId) {
        return switch (caseId) {
            case "monto_cero" -> toBuilder().amountInCents(0L).build();
            case "amount_in_cents_ausente", "currency_ausente", "reference_ausente", "token_aceptacion_ausente", "telefono_nequi_ausente", "body_vacio" -> this;
            case "amount_in_cents_negativo" -> toBuilder().amountInCents(-1L).build();
            case "amount_in_cents_mayor_maximo" -> toBuilder().amountInCents(100000000000001L).build();
            case "moneda_invalida", "currency_invalida" -> toBuilder().currency("USD").build();
            case "reference_mayor_255" -> toBuilder().reference("WOMPI-REF-" + "A".repeat(256)).build();
            case "firma_invalida" -> toBuilder().signature("invalid-signature").build();
            case "telefono_nequi_invalido" -> toBuilder().phoneNumber("300").build();
            default -> throw new IllegalArgumentException("Caso negativo Wompi no soportado para Nequi: " + caseId);
        };
    }

    @Override
    public Map<String, Object> toBody(Set<String> omittedFields, String integrityKey) {
        Map<String, Object> paymentMethod = new LinkedHashMap<>();
        putIfAllowed(paymentMethod, "type", NEQUI_PAYMENT_METHOD_TYPE, omittedFields);
        putIfAllowed(paymentMethod, PHONE_NUMBER_FIELD, getPhoneNumber(), omittedFields);

        Map<String, Object> transactionBody = new LinkedHashMap<>();
        populateCommonBodyFields(transactionBody, omittedFields, integrityKey, NEQUI_PAYMENT_METHOD_TYPE);
        putIfAllowed(transactionBody, "payment_method", paymentMethod, omittedFields);

        return transactionBody;
    }
}


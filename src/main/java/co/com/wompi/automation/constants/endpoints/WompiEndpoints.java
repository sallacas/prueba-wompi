package co.com.wompi.automation.constants.endpoints;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum WompiEndpoints {
    MERCHANTS("/merchants/{publicKey}"),
    PSE_FINANCIAL_INSTITUTIONS("/pse/financial_institutions"),
    TRANSACTIONS("/transactions"),
    TRANSACTION_BY_ID("/transactions/{transactionId}");

    private final String path;
}

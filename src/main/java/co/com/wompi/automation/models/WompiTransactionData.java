package co.com.wompi.automation.models;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class WompiTransactionData {
    private String reference;
    private Integer amountInCents;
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
}

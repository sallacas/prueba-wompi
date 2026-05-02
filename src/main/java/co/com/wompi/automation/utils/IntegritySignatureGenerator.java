package co.com.wompi.automation.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class IntegritySignatureGenerator {

    private IntegritySignatureGenerator() {
    }

    public static String generate(String reference, Integer amountInCents, String currency, String integritySecret) {
        String source = reference + amountInCents + currency + integritySecret;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(source.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexadecimal = new StringBuilder();
            for (byte currentByte : hash) {
                hexadecimal.append(String.format("%02x", currentByte));
            }
            return hexadecimal.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 algorithm is not available", exception);
        }
    }
}

package co.com.wompi.automation.utils;

import net.serenitybdd.model.environment.EnvironmentSpecificConfiguration;
import net.thucydides.model.util.EnvironmentVariables;

public class EnvironmentConfig {

    private EnvironmentConfig() {
    }

    public static String value(EnvironmentVariables environmentVariables, String propertyName) {
        return EnvironmentSpecificConfiguration.from(environmentVariables).getProperty(propertyName);
    }
}

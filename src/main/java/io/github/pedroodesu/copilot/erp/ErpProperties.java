package io.github.pedroodesu.copilot.erp;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Where the ERP is and which user the server signs in as. */
@ConfigurationProperties("orderflow")
public record ErpProperties(String baseUrl, String username, String password) {
}

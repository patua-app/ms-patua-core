package com.patua.core.compliance.adapters.out.external;

import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class BrasilApiCnpjAdapter {

    private static final Pattern ALPHANUMERIC_CNPJ = Pattern.compile("^[A-Z0-9]{14}$");
    private static final Set<String> ALLOWED_CNAES = Set.of("0159802", "4789004");

    private final RestClient restClient;

    public BrasilApiCnpjAdapter(
            @Value("${patua.external.brasil-api.base-url:https://brasilapi.com.br/api}") String baseUrl,
            @Value("${patua.external.brasil-api.connect-timeout-ms:3000}") int connectTimeoutMs,
            @Value("${patua.external.brasil-api.read-timeout-ms:5000}") int readTimeoutMs) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
        requestFactory.setReadTimeout(Duration.ofMillis(readTimeoutMs));
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }

    public static String normalizeCnpj(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT);
    }

    public static boolean isValidCnpjFormat(String raw) {
        return ALPHANUMERIC_CNPJ.matcher(normalizeCnpj(raw)).matches();
    }

    public static boolean hasEligiblePetCnae(CnpjResponse response) {
        if (response == null) {
            return false;
        }
        if (isAllowedCnae(response.cnae_fiscal())) {
            return true;
        }
        if (response.cnaes_secundarios() == null) {
            return false;
        }
        return response.cnaes_secundarios().stream()
                .anyMatch(c -> c != null && isAllowedCnae(c.codigo()));
    }

    private static boolean isAllowedCnae(Object code) {
        if (code == null) {
            return false;
        }
        String digits = code.toString().replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            return false;
        }
        String padded = String.format("%07d", Long.parseLong(digits));
        return ALLOWED_CNAES.contains(padded);
    }

    public CnpjLookupResult lookup(String rawCnpj) {
        String cnpj = normalizeCnpj(rawCnpj);
        if (!ALPHANUMERIC_CNPJ.matcher(cnpj).matches()) {
            return new CnpjLookupResult(LookupStatus.INVALID_FORMAT, null);
        }
        try {
            CnpjResponse body = restClient.get()
                    .uri("/cnpj/v1/{cnpj}", cnpj)
                    .retrieve()
                    .body(CnpjResponse.class);
            if (body == null) {
                return new CnpjLookupResult(LookupStatus.UNAVAILABLE, null);
            }
            boolean active = "ATIVA".equalsIgnoreCase(body.descricao_situacao_cadastral());
            boolean eligibleCnae = hasEligiblePetCnae(body);
            if (active && eligibleCnae) {
                return new CnpjLookupResult(LookupStatus.ELIGIBLE, body);
            }
            return new CnpjLookupResult(LookupStatus.INELIGIBLE, body);
        } catch (RestClientException ex) {
            return new CnpjLookupResult(LookupStatus.UNAVAILABLE, null);
        }
    }

    public record CnpjResponse(
            String cnpj,
            String razao_social,
            String descricao_situacao_cadastral,
            Integer cnae_fiscal,
            List<SecondaryCnae> cnaes_secundarios) {
    }

    public record SecondaryCnae(Integer codigo, String descricao) {
    }

    public record CnpjLookupResult(LookupStatus status, CnpjResponse data) {
    }

    public enum LookupStatus {
        ELIGIBLE,
        INELIGIBLE,
        INVALID_FORMAT,
        UNAVAILABLE
    }
}

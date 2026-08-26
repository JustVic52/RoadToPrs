package com.roadToPrs.main.client;

import com.roadToPrs.main.client.dto.WcifDtos.WcifCompetition;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class WcaApiClient {

    private final RestClient restClient;

    @Value("${wca.client-id}")
    private String clientId;

    @Value("${wca.client-secret}")
    private String clientSecret;

    public WcaApiClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public String fetchAccessToken() {
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "client_credentials");
        body.add("client_id", clientId);
        body.add("client_secret", clientSecret);
        body.add("scope", "public");

        Map<?, ?> response = restClient.post()
                .uri("https://www.worldcubeassociation.org/oauth/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(body)
                .retrieve()
                .body(Map.class);

        if (response != null && response.containsKey("access_token")) {
            return (String) response.get("access_token");
        }
        throw new RuntimeException("No se pudo obtener el token de acceso de la WCA");
    }

    public WcifCompetition getCompetitionWcif(String competitionId, String accessToken) {
        return restClient.get()
                .uri("/competitions/{id}/wcif", competitionId)
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .body(WcifCompetition.class);
    }
}
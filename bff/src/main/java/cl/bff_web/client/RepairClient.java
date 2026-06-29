package cl.bff_web.client;

import cl.bff_web.dto.RepairBffDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class RepairClient {

    private final RestClient restClient;
    private final String repairBaseUrl;

    public RepairClient(RestClient restClient,
                        @Value("${services.reparacion.url}") String repairBaseUrl) {
        this.restClient = restClient;
        this.repairBaseUrl = repairBaseUrl;
    }

    public List<RepairBffDTO> listByRut(String rut, String token) {
        return restClient.get()
                .uri(repairBaseUrl + "/api/reparaciones/cliente/{rut}", rut)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .body(new ParameterizedTypeReference<List<RepairBffDTO>>() {});
    }
}

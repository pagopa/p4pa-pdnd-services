package it.gov.pagopa.payhub.pdnd.connector.pdnd.config;

import it.gov.pagopa.payhub.pdnd.config.rest.HttpClientErrorJsonBodyHandler;
import it.gov.pagopa.pdnd.client.generated.AuthApi;
import it.gov.pagopa.pdnd.dto.generated.ProblemDTO;
import it.gov.pagopa.pdnd.generated.ApiClient;
import lombok.Getter;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

@Getter
@Service
public class PdndApisHolder {

    private final AuthApi authApi;

    public PdndApisHolder(
            PdndApiClientConfig clientConfig,
            RestClient.Builder restClientBuilder,
            JsonMapper jsonMapper
    ) {
        RestClient restClient = clientConfig.buildRestClient(restClientBuilder, new HttpClientErrorJsonBodyHandler<>(jsonMapper, "PDND",
                ProblemDTO.class, ProblemDTO::getTitle, ProblemDTO::getDetail)
        );
        ApiClient apiClient = new ApiClient(restClient);
        apiClient.setBasePath(clientConfig.getBaseUrl());

        this.authApi = new AuthApi(apiClient);
    }

}

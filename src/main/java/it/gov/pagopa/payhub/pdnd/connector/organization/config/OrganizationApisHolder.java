package it.gov.pagopa.payhub.pdnd.connector.organization.config;

import it.gov.pagopa.payhub.pdnd.config.rest.HttpClientErrorJsonBodyHandler;
import it.gov.pagopa.payhub.pdnd.connector.organization.mapper.OrganizationErrorDTOMapper;
import it.gov.pagopa.pu.organization.generated.ApiClient;
import it.gov.pagopa.pu.organization.client.generated.PdndClientApi;
import it.gov.pagopa.pu.organization.client.generated.PdndServiceSearchControllerApi;
import it.gov.pagopa.pu.organization.dto.generated.OrganizationErrorDTO;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

@Service
public class OrganizationApisHolder {

    private final PdndServiceSearchControllerApi pdndServiceSearchControllerApi;
    private final PdndClientApi pdndClientApi;

    private final ThreadLocal<String> bearerTokenHolder = new ThreadLocal<>();

    public OrganizationApisHolder(
        OrganizationApiClientConfig clientConfig,
        RestClient.Builder restClientBuilder,
        JsonMapper jsonMapper
    ) {
        RestClient restClient = clientConfig.buildRestClient(restClientBuilder,
                new HttpClientErrorJsonBodyHandler<>(jsonMapper, "ORGANIZATION", OrganizationErrorDTO.class, OrganizationErrorDTOMapper::map));
        ApiClient apiClient = new ApiClient(restClient);
        apiClient.setBasePath(clientConfig.getBaseUrl());
        apiClient.setBearerToken(bearerTokenHolder::get);

        this.pdndClientApi = new PdndClientApi(apiClient);
        this.pdndServiceSearchControllerApi = new PdndServiceSearchControllerApi(apiClient);
    }

    @PreDestroy
    public void unload(){
        bearerTokenHolder.remove();
    }

    /** It will return a {@link PdndClientApi} instrumented with the provided accessToken. Use null if auth is not required */
    public PdndClientApi getPdndClientApi(String accessToken){
        return getApi(accessToken, pdndClientApi);
    }

    /** It will return a {@link PdndServiceSearchControllerApi} instrumented with the provided accessToken. Use null if auth is not required */
    public PdndServiceSearchControllerApi getPdndServiceSearchControllerApi(String accessToken){
        return getApi(accessToken, pdndServiceSearchControllerApi);
    }

    private <T> T getApi(String accessToken, T api) {
        bearerTokenHolder.set(accessToken);
        return api;
    }
}

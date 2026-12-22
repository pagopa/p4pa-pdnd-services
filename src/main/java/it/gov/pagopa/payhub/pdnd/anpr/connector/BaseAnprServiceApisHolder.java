package it.gov.pagopa.payhub.pdnd.anpr.connector;

import it.gov.pagopa.payhub.pdnd.config.pdnd.PdndServiceIntegratedAuthConfigurer;
import it.gov.pagopa.payhub.pdnd.config.pdnd.PdndServiceIntegratedStaticConfig;
import it.gov.pagopa.payhub.pdnd.config.rest.HttpClientConfig;
import it.gov.pagopa.payhub.pdnd.config.rest.HttpClientErrorJsonBodyHandler;
import it.gov.pagopa.payhub.pdnd.connector.pdnd.config.PdndApiClientConfig;
import it.gov.pagopa.payhub.pdnd.dto.PdndAuthData;
import it.gov.pagopa.payhub.pdnd.utils.SSLUtils;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public abstract class BaseAnprServiceApisHolder <T> {

    protected final T apiClient;

    protected final ThreadLocal<PdndAuthData> pdndAuthDataHolder = new ThreadLocal<>();

    protected BaseAnprServiceApisHolder(
            PdndApiClientConfig.PdndConfig pdndConfig,
            AnprApiClientConfig clientConfig,
            RestClient.Builder restClientBuilder,
            HttpClientConfig httpClientConfig,
            PdndServiceIntegratedStaticConfig pdndServiceIntegratedStaticConfig,
            HttpClientErrorJsonBodyHandler<?> errorHandler
    ) {
        restClientBuilder
                .requestInterceptors(interceptors -> interceptors.add(new PdndServiceIntegratedAuthConfigurer(pdndConfig, pdndAuthDataHolder::get)));

        if(clientConfig.getHttps().isTrustAll()){
            restClientBuilder.requestFactory(SSLUtils.buildTrustAllSSL(httpClientConfig).build());
        }

        RestClient restClient = clientConfig.buildRestClient(restClientBuilder, errorHandler);

        this.apiClient = buildApiClient(restClient);
        setApiClientBasePath(apiClient, clientConfig.getBaseUrl() + pdndServiceIntegratedStaticConfig.getBasePath());
    }

    // Configure openApiGenerator ApiClient
    protected abstract T buildApiClient(RestClient restClient);
    protected abstract void setApiClientBasePath(T apiClient, String basePath);

    @PreDestroy
    public void unload() {
        pdndAuthDataHolder.remove();
    }

    protected <A> A getApi(PdndAuthData pdndAuthData, A api) {
        pdndAuthDataHolder.set(pdndAuthData);
        return api;
    }
}

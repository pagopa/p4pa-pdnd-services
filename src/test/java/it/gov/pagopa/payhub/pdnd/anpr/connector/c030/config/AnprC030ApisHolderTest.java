package it.gov.pagopa.payhub.pdnd.anpr.connector.c030.config;

import it.gov.pagopa.anpr.c030.dto.generated.RichiestaE002;
import it.gov.pagopa.payhub.pdnd.anpr.connector.AnprApiClientConfig;
import it.gov.pagopa.payhub.pdnd.config.json.JsonConfig;
import it.gov.pagopa.payhub.pdnd.config.pdnd.PdndServiceIntegratedStaticConfig;
import it.gov.pagopa.payhub.pdnd.config.rest.HttpClientConfig;
import it.gov.pagopa.payhub.pdnd.config.rest.HttpsClientConfig;
import it.gov.pagopa.payhub.pdnd.connector.BasePdndServiceIntegratedApiHolderTest;
import it.gov.pagopa.payhub.pdnd.connector.pdnd.config.PdndApiClientConfig;
import it.gov.pagopa.payhub.pdnd.dto.PdndAuthData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class AnprC030ApisHolderTest extends BasePdndServiceIntegratedApiHolderTest {

    private final static PdndApiClientConfig pdndApiClientConfig = PdndApiClientConfig.builder()
            .config(PdndApiClientConfig.PdndConfig.builder()
                    .audience("PDNDAUDIENCE")
                    .authExpirationMinutes(100L)
                    .build())
            .maxAttempts(3)
            .printBodyWhenError(true)
            .build();
    private final AnprApiClientConfig anprApiClientConfig = AnprApiClientConfig.builder()
            .baseUrl("http://example.com")
            .maxAttempts(3)
            .printBodyWhenError(true)
            .https(new HttpsClientConfig())
            .services(AnprApiClientConfig.AnprServicesConfig.builder()
                    .c030(PdndServiceIntegratedStaticConfig.builder()
                            .basePath("/anprC030BasePath")
                            .audience("anprC030Audience")
                            .build())
                    .build())
            .build();
    private final HttpClientConfig httpClientConfig = HttpClientConfig.builder()
            .connectionPool(new HttpClientConfig.HttpClientConnectionPoolConfig())
            .timeout(new HttpClientConfig.HttpClientTimeoutConfig())
            .build();

    private AnprC030ApisHolder apisHolder;

    protected AnprC030ApisHolderTest() {
        super(pdndApiClientConfig);
    }

    @BeforeEach
    void setUp() {
        apisHolder = new AnprC030ApisHolder(pdndApiClientConfig, anprApiClientConfig, restClientBuilder, httpClientConfig, new JsonConfig().objectMapperJackson3());

        verifyApplicationNameConfiguration(apisHolder.getE002ServiceApi(mock(PdndAuthData.class)));
    }

    @Test
    void testRetryConfiguration() {
        assertRetryPdndServiceIntegrated(anprApiClientConfig,
                pdndAuthData -> apisHolder.getE002ServiceApi(pdndAuthData)
                        .e002(new RichiestaE002())
        );
    }

    @Test
    void testClientErrorHandling() {
        assertClientErrorTranscodedWithoutRetryPdndServiceIntegrated(
                pdndAuthData -> apisHolder.getE002ServiceApi(pdndAuthData)
                        .e002(new RichiestaE002())
        );
    }

    @Test
    void whenGetE002ServiceApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
        assertAuthenticationShouldBeSetInThreadSafeModePdndServiceIntegrated(
                pdndAuthData -> apisHolder.getE002ServiceApi(pdndAuthData)
                        .e002(new RichiestaE002()),
                apisHolder::unload);
    }

}

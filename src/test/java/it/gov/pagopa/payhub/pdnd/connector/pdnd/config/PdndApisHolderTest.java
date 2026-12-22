package it.gov.pagopa.payhub.pdnd.connector.pdnd.config;

import it.gov.pagopa.payhub.pdnd.config.json.JsonConfig;
import it.gov.pagopa.payhub.pdnd.connector.BaseApiHolderTest;
import it.gov.pagopa.pdnd.client.generated.AuthApi;
import it.gov.pagopa.pdnd.dto.generated.ClientCredentialsResponseDTO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.client.ExpectedCount;
import org.springframework.test.web.client.response.MockRestResponseCreators;
import org.springframework.web.util.DefaultUriBuilderFactory;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;

@ExtendWith(MockitoExtension.class)
class PdndApisHolderTest extends BaseApiHolderTest {

    private PdndApisHolder apisHolder;
    private PdndApiClientConfig apiClientConfig;

    @BeforeEach
    void setUp() {
        apiClientConfig = PdndApiClientConfig.builder()
                .baseUrl("http://example.com")
                .maxAttempts(3)
                .printBodyWhenError(true)
                .build();
        apisHolder = new PdndApisHolder(apiClientConfig, restClientBuilder, new JsonConfig().objectMapperJackson3());

        verifyApplicationNameConfiguration(apisHolder.getAuthApi());
    }

    @Test
    void testRetryConfiguration() {
        assertRetry(apiClientConfig,
                accessToken -> apisHolder.getAuthApi()
                        .createToken("assertion", "assertionType", "grantType", "clientId")
        );
    }

    @Test
    void testClientErrorHandling() {
        assertClientErrorTranscodedWithoutRetry(
                accessToken -> apisHolder.getAuthApi()
                        .createToken("assertion", "assertionType", "grantType", "clientId")
        );
    }

    // PDND is invoked without Authorization header, thus we are not invoking the test to check its configuration thread safe as done on other apiHolder tests
    @Test
    void whenGetBrokerEntityControllerApi() {
        // Given
        ClientCredentialsResponseDTO expectedResult = new ClientCredentialsResponseDTO();
        expectedResult.setAccessToken("accessToken");

        server.expect(ExpectedCount.once(), requestTo(new DefaultUriBuilderFactory(apiClientConfig.getBaseUrl()).builder().path("/token.oauth2").build()))
                .andExpect(method(HttpMethod.POST))
                .andRespond(MockRestResponseCreators.withSuccess(
                        "{\"access_token\":\"accessToken\"}",
                        org.springframework.http.MediaType.APPLICATION_JSON));
        // When
        AuthApi authApi = apisHolder.getAuthApi();
        ClientCredentialsResponseDTO result = authApi.createToken("assertion", "assertionType", "grantType", "clientId");

        // Then
        Assertions.assertEquals(expectedResult, result);
    }

}

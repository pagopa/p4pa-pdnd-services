package it.gov.pagopa.payhub.pdnd.connector;

import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.nimbusds.jwt.util.DateUtils;
import it.gov.pagopa.payhub.pdnd.config.pdnd.PdndServiceIntegratedConfig;
import it.gov.pagopa.payhub.pdnd.config.rest.ApiClientConfig;
import it.gov.pagopa.payhub.pdnd.connector.pdnd.config.PdndApiClientConfig;
import it.gov.pagopa.payhub.pdnd.dto.PdndAuthData;
import it.gov.pagopa.payhub.pdnd.utils.AgidUtils;
import it.gov.pagopa.payhub.pdnd.utils.AgidUtilsTest;
import lombok.SneakyThrows;
import org.junit.jupiter.api.Assertions;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.http.client.MockClientHttpRequest;
import org.springframework.test.web.client.ExpectedCount;
import org.springframework.test.web.client.match.MockRestRequestMatchers;
import org.springframework.test.web.client.response.MockRestResponseCreators;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public abstract class BasePdndServiceIntegratedApiHolderTest extends BaseApiHolderTest {

    protected RSASSASigner jwsSigner = AgidUtilsTest.signer;

    private final PdndApiClientConfig pdndApiClientConfig;

    protected BasePdndServiceIntegratedApiHolderTest(PdndApiClientConfig pdndApiClientConfig) {
        this.pdndApiClientConfig = pdndApiClientConfig;
    }

    @Override
    protected void verifyApplicationNameConfiguration(Object api) {
        expectedRequestInterceptorCounts = 2; // PdndServiceIntegratedApiHolder adds additional interceptor for authentication
        super.verifyApplicationNameConfiguration(api);
    }

    protected final PdndServiceIntegratedConfig pdndServiceIntegratedConfig = PdndServiceIntegratedConfig.builder()
            .clientId("clientId")
            .audience("audience")
            .kid("kid")
            .basePath("basePath")
            .build();

    @Override
    protected void configureServerExpectations(AUTH_TYPE authType, String authHeader, List<String> accessTokens) {
        accessTokens.forEach(accessToken -> {
            PdndAuthData pdndAuthData = createPdndAuthData(accessToken);

            server.expect(ExpectedCount.once(), MockRestRequestMatchers.anything())
                    .andExpect(MockRestRequestMatchers.header(HttpHeaders.CONTENT_ENCODING, "UTF-8"))
                    .andExpect(MockRestRequestMatchers.header("Agid-JWT-TrackingEvidence", pdndAuthData.getAgidJwtTrackingEvidence()))
                    .andExpect(MockRestRequestMatchers.header(HttpHeaders.AUTHORIZATION, "Bearer " + pdndAuthData.getAccessToken()))
                    .andExpect(request -> {
                        byte[] body = ((MockClientHttpRequest) request).getBodyAsBytes();
                        String digest = AgidUtils.buildDigest(new String(body));

                        MockRestRequestMatchers.header("Digest", digest).match(request);

                        String actualSignature = request.getHeaders().getFirst("Agid-JWT-Signature");
                        Assertions.assertNotNull(actualSignature, "Agid-JWT-Signature header should not be null");

                        String expectedSignature = getExpectedAgidJWTSignature(actualSignature, digest, pdndAuthData);
                        MockRestRequestMatchers.header("Agid-JWT-Signature", expectedSignature).match(request);
                    })
                    .andRespond(MockRestResponseCreators.withNoContent());
        });
    }

    @SneakyThrows
    private String getExpectedAgidJWTSignature(String actualSignature, String digest, PdndAuthData pdndAuthData) {
        SignedJWT actualSignedJWT = SignedJWT.parse(actualSignature);
        JWTClaimsSet actualClaims = actualSignedJWT.getJWTClaimsSet();

        Map<String, Object> expectedSignatureClaims = new HashMap<>(SignedJWT.parse(AgidUtils.buildAgidJwtSignature(
                digest,
                pdndApiClientConfig.getConfig().getAuthExpirationMinutes(),
                pdndAuthData.getRsaJwsSigner(),
                pdndAuthData.getPdndServiceIntegratedConfig()
        )).getJWTClaimsSet().getClaims());
        expectedSignatureClaims.put("jti", actualClaims.getJWTID());
        expectedSignatureClaims.put("iat", DateUtils.toSecondsSinceEpoch(actualClaims.getIssueTime()));
        expectedSignatureClaims.put("exp", DateUtils.toSecondsSinceEpoch(actualClaims.getExpirationTime()));

        return AgidUtils.signJwtRSA(
                JWTClaimsSet.parse(expectedSignatureClaims),
                pdndAuthData.getPdndServiceIntegratedConfig().getKid(),
                jwsSigner).serialize();
    }

    private PdndAuthData createPdndAuthData(String accessToken) {
        return new PdndAuthData(
                "AGID_JWT_TRACKING_EVIDENCE_" + accessToken,
                "CLIENT_ASSERTION_" + accessToken,
                accessToken,
                null,
                pdndServiceIntegratedConfig,
                pdndServiceIntegratedConfig.getAudience(),
                jwsSigner
        );
    }

    protected <T> void assertAuthenticationShouldBeSetInThreadSafeModePdndServiceIntegrated(
            Function<PdndAuthData, T> apiInvoke,
            Runnable apiUnloader) throws InterruptedException {
        Function<String, T> apiInvokeExtended = accessToken -> apiInvoke.apply(createPdndAuthData(accessToken));
        super.assertAuthenticationShouldBeSetInThreadSafeMode(apiInvokeExtended, apiUnloader);
    }

    protected <T> void assertRetryPdndServiceIntegrated(ApiClientConfig apiClientConfig, Function<PdndAuthData, T> apiInvoke) {
        super.assertRetry(apiClientConfig, accessToken -> apiInvoke.apply(createPdndAuthData(accessToken)));
    }

    protected <T> void assertClientErrorTranscodedWithoutRetryPdndServiceIntegrated(Function<PdndAuthData, T> apiInvoke) {
        super.assertClientErrorTranscodedWithoutRetry(accessToken -> apiInvoke.apply(createPdndAuthData(accessToken)));
    }
}

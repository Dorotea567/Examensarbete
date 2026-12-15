package se.connectly.keycloak;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.ws.rs.core.UriBuilder;
import org.keycloak.broker.oidc.AbstractOAuth2IdentityProvider;
import org.keycloak.broker.oidc.OAuth2IdentityProviderConfig;
import org.keycloak.broker.provider.AuthenticationRequest;
import org.keycloak.broker.provider.BrokeredIdentityContext;
import org.keycloak.broker.provider.IdentityBrokerException;
import org.keycloak.broker.social.SocialIdentityProvider;
import org.keycloak.http.simple.SimpleHttp;
import org.keycloak.http.simple.SimpleHttpResponse;
import org.keycloak.models.KeycloakSession;

import java.io.IOException;

public class InstagramIdentityProvider extends AbstractOAuth2IdentityProvider<OAuth2IdentityProviderConfig>
        implements SocialIdentityProvider<OAuth2IdentityProviderConfig> {

    private static final String ACCOUNTS_URL =
            "https://graph.facebook.com/v26.0/me/assigned_instagram_accounts?fields=id,username";


    public InstagramIdentityProvider(KeycloakSession session, OAuth2IdentityProviderConfig config) {
        super(session, config);

        config.setAuthorizationUrl("https://www.facebook.com/dialog/oauth");
        config.setTokenUrl("https://graph.facebook.com/v26.0/oauth/access_token");
    }

    @Override
    protected String getDefaultScopes() {
        return "instagram_basic";
    }

    @Override
    protected UriBuilder createAuthorizationUrl(AuthenticationRequest request) {
        return super.createAuthorizationUrl(request)
                .queryParam("config_id", getConfig().getConfig().get("configId"));
    }

    @Override
    protected BrokeredIdentityContext doGetFederatedIdentity(String accessToken) {
        try (SimpleHttpResponse response = SimpleHttp.create(session)
                .doGet(ACCOUNTS_URL)
                .header("Authorization", "Bearer " + accessToken)
                .asResponse()) {

            JsonNode body = response.asJson();
            JsonNode account = body.path("data").path(0);

            if (account.isMissingNode()) {
                throw new IdentityBrokerException("Inget Instagram-konto delades: " + body);
            }

            BrokeredIdentityContext user =
                    new BrokeredIdentityContext(account.path("id").asText(), getConfig());
            user.setUsername(account.path("username").asText());
            user.setIdp(this);
            return user;

        } catch (IOException e) {
            throw new IdentityBrokerException("Kunde inte hämta Instagram-kontot", e);
        }
    }
}

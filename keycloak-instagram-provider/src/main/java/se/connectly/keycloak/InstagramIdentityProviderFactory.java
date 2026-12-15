package se.connectly.keycloak;

import org.keycloak.broker.oidc.OAuth2IdentityProviderConfig;
import org.keycloak.broker.provider.AbstractIdentityProviderFactory;
import org.keycloak.broker.social.SocialIdentityProviderFactory;
import org.keycloak.models.IdentityProviderModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.provider.ProviderConfigProperty;
import org.keycloak.provider.ProviderConfigurationBuilder;

import java.util.List;


public class InstagramIdentityProviderFactory extends AbstractIdentityProviderFactory<InstagramIdentityProvider>
        implements SocialIdentityProviderFactory<InstagramIdentityProvider> {

    public static final String PROVIDER_ID = "instagram_business";

    @Override
    public String getName() {
        return "Instagram";
    }

    @Override
    public InstagramIdentityProvider create(KeycloakSession session, IdentityProviderModel model) {
        return new InstagramIdentityProvider(session, new OAuth2IdentityProviderConfig(model));
    }

    @Override
    public OAuth2IdentityProviderConfig createConfig() {
        return new OAuth2IdentityProviderConfig();
    }

    @Override
    public String getId() {
        return PROVIDER_ID;
    }

    @Override
    public List<ProviderConfigProperty> getConfigProperties() {
        return ProviderConfigurationBuilder.create()
                .property()
                .name("configId")
                .label("Config ID")
                .helpText("Config ID från Metas Facebook Login for Business")
                .type(ProviderConfigProperty.STRING_TYPE)
                .add()
                .build();
    }
}

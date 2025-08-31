package com.demo.pureclient;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.oauth2.client.*;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class PureClientApplication {

    public static void main(String[] args) {
        SpringApplication.run(PureClientApplication.class, args);
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    public OAuth2AuthorizedClientService authorizedClientService(ClientRegistrationRepository clientRegistrationRepository) {
        return new InMemoryOAuth2AuthorizedClientService(clientRegistrationRepository);
    }

    @Bean
    public OAuth2AuthorizedClientManager auth2AuthorizedClientManager(ClientRegistrationRepository repos, OAuth2AuthorizedClientService auth2AuthorizedClientService) {
        var manager = new AuthorizedClientServiceOAuth2AuthorizedClientManager(repos, auth2AuthorizedClientService);
        OAuth2AuthorizedClientProvider oauth2AuthorizedClientProvider = OAuth2AuthorizedClientProviderBuilder.builder().clientCredentials().build();
        manager.setAuthorizedClientProvider(oauth2AuthorizedClientProvider);
        return manager;
    }

    @Bean
    public CommandLineRunner runner(OAuth2AuthorizedClientManager manager, RestTemplate restTemplate, @Value("${service2.url}")  String url, MessageSource messageSource) {
        return args -> {
            var authRequest = OAuth2AuthorizeRequest
                    .withClientRegistrationId("keycloak-client")
                    .principal("machine")
                    .build();
            var client = manager.authorize(authRequest);
            String token = client.getAccessToken().getTokenValue();

            HttpHeaders  headers = new HttpHeaders();
            headers.setBearerAuth(token);

            var response = restTemplate.exchange(url + "/data", HttpMethod.GET, new HttpEntity<>(headers), String.class);
            System.out.println("Response: " + response);
        };
    }
}

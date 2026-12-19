package buralek.site.backend.integration.github.application.config;

import buralek.site.backend.integration.github.application.properties.GithubProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.graphql.client.HttpSyncGraphQlClient;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * Builds the clients every GitHub call goes through: a {@link RestClient} for
 * the REST API, and a GraphQL client on top of it for the GraphQL API.
 */
@Configuration
@EnableConfigurationProperties(GithubProperties.class)
public class GithubConfig {

    @Bean
    public RestClient githubRestClient(GithubProperties properties) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(properties.connectTimeout());
        requestFactory.setReadTimeout(properties.readTimeout());
        return configure(RestClient.builder().requestFactory(requestFactory), properties).build();
    }

    @Bean
    public HttpSyncGraphQlClient githubGraphQlClient(RestClient githubRestClient, GithubProperties properties) {
        return graphQlClient(githubRestClient, properties);
    }

    /**
     * A GraphQL client that sends through the given {@link RestClient}, so it
     * carries the same token, headers and timeouts. Tests pass a client bound
     * to a mock server.
     */
    public static HttpSyncGraphQlClient graphQlClient(RestClient restClient, GithubProperties properties) {
        return HttpSyncGraphQlClient.builder(restClient)
                .url(properties.baseUrl() + "/graphql")
                .build();
    }

    /**
     * Adds the configured base URL and the headers every call carries. Tests call it on
     * a builder bound to a mock server, so they send exactly what production
     * sends.
     */
    public static RestClient.Builder configure(RestClient.Builder builder, GithubProperties properties) {
        return builder
                .baseUrl(properties.baseUrl())
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + properties.token())
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .defaultHeader("X-GitHub-Api-Version", properties.apiVersion());
    }
}

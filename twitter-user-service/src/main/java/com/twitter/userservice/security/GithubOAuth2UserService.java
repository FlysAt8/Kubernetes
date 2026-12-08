
package com.twitter.userservice.security;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GithubOAuth2UserService
        implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private final DefaultOAuth2UserService delegate = new DefaultOAuth2UserService();
    private final RestClient restClient = RestClient.create();

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest)
            throws OAuth2AuthenticationException {

        OAuth2User githubUser = delegate.loadUser(userRequest);

        String email = getVerifiedEmail(
                userRequest.getAccessToken().getTokenValue()
        );

        Map<String, Object> attributes =
                new HashMap<>(githubUser.getAttributes());

        attributes.put("email", email);

        return new DefaultOAuth2User(
                githubUser.getAuthorities(),
                attributes,
                "id"
        );
    }

    private String getVerifiedEmail(String accessToken) {
        try {
            List<Map<String, Object>> emails = restClient.get()
                    .uri("https://api.github.com/user/emails")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .header(HttpHeaders.ACCEPT, "application/vnd.github+json")
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            if (emails == null) {
                throw new IllegalStateException("GitHub не вернул список email");
            }

            return emails.stream()
                    .filter(email -> Boolean.TRUE.equals(email.get("verified")))
                    .filter(email -> Boolean.TRUE.equals(email.get("primary")))
                    .map(email -> (String) email.get("email"))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException(
                            "В GitHub нет подтверждённого основного email"
                    ));

        } catch (RestClientException exception) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("github_email_error"),
                    "Не удалось получить email из GitHub"
            );
        }
    }
}

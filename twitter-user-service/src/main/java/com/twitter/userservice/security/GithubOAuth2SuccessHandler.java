
package com.twitter.userservice.security;

import tools.jackson.databind.ObjectMapper;
import com.twitter.userservice.dto.LoginResponse;
import com.twitter.userservice.service.GithubOAuth2Service;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class GithubOAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private final GithubOAuth2Service githubOAuth2Service;
    private final ObjectMapper objectMapper;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {

        if (!(authentication.getPrincipal() instanceof OAuth2User oauthUser)) {
            throw new IllegalStateException("Не удалось получить данные пользователя GitHub");
        }

        LoginResponse loginResponse =
                githubOAuth2Service.processGithubUser(oauthUser.getAttributes());

        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        objectMapper.writeValue(response.getWriter(), loginResponse);
    }
}

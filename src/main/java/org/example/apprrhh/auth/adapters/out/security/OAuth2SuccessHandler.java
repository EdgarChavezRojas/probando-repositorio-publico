package org.example.apprrhh.auth.adapters.out.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.auth.application.Oauth2Service;
import org.example.apprrhh.auth.application.dto.LoginResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {
    private final Oauth2Service oauth2Service;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
        LoginResponse tokenResponse = oauth2Service.handleOAuth2Login(oauthUser);

        String redirectUrl = String.format(
                "/api/auth/oauth-success?access_token=%s",
                tokenResponse.token()
        );

        response.sendRedirect(redirectUrl);
    }


}

package com.example.secureapi.auth;

import com.example.secureapi.jwt.JwtService;
import com.example.secureapi.user.AppUser;
import com.example.secureapi.user.AppUserRepository;
import com.example.secureapi.user.AuthProvider;
import com.example.secureapi.user.Role;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Set;

@Component
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final AppUserRepository userRepository;
    private final JwtService jwtService;

    public OAuth2LoginSuccessHandler(AppUserRepository userRepository, JwtService jwtService) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {

        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
        String email = oauthUser.getAttribute("email");
        String fullName = oauthUser.getAttribute("name");

        if (email == null || email.isBlank()) {
            response.sendRedirect("/?oauth2Error=email");
            return;
        }

        AppUser user = userRepository.findByEmail(email)
                .orElseGet(() -> createGoogleUser(email, fullName));

        if (!user.isEnabled()) {
            response.sendRedirect("/?oauth2Error=disabled");
            return;
        }

        String token = jwtService.generateToken(user);
        String encodedToken = URLEncoder.encode(token, StandardCharsets.UTF_8);

        response.sendRedirect("/welcome.html?token=" + encodedToken);
    }

    private AppUser createGoogleUser(String email, String fullName) {
        AppUser user = new AppUser();
        user.setEmail(email);
        user.setFullName(fullName == null || fullName.isBlank() ? email : fullName);
        user.setProvider(AuthProvider.GOOGLE);
        user.setEnabled(true);
        user.setRoles(Set.of(Role.ROLE_USER));

        return userRepository.save(user);
    }
}


package com.twitter.userservice.service;

import com.twitter.userservice.dto.LoginResponse;
import com.twitter.userservice.entity.Role;
import com.twitter.userservice.entity.User;
import com.twitter.userservice.exceptions.ConflictException;
import com.twitter.userservice.exceptions.NotFoundException;
import com.twitter.userservice.repository.RoleRepository;
import com.twitter.userservice.repository.UserRepository;
import com.twitter.userservice.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class GithubOAuth2Service {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final SessionService sessionService;

    @Transactional
    public LoginResponse processGithubUser(Map<String, Object> attributes) {
        Object githubIdAttribute = attributes.get("id");

        if (githubIdAttribute == null) {
            throw new IllegalArgumentException("GitHub не вернул ID пользователя");
        }

        Long githubId = Long.valueOf(githubIdAttribute.toString());

        User user = userRepository.findByGithubId(githubId)
                .orElseGet(() -> createGithubUser(attributes, githubId));

        return sessionService.createLoginResponse(user);
    }

    private User createGithubUser(Map<String, Object> attributes, Long githubId) {
        String email = (String) attributes.get("email");

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "У GitHub скрыт email. Укажи публичный email в настройках GitHub и повтори вход."
            );
        }

        if (userRepository.existsByEmail(email)) {
            throw new ConflictException(
                    "Этот email уже зарегистрирован. Войди обычным способом."
            );
        }

        Role guestRole = roleRepository.findByName("guest")
                .orElseThrow(() -> new NotFoundException("Роль guest не найдена"));

        String name = (String) attributes.get("name");
        String login = (String) attributes.get("login");

        String firstname = (name != null && !name.isBlank())
                ? name
                : login;

        User user = User.builder()
                .firstname(firstname != null ? firstname : "GitHub User")
                .lastname(null)
                .email(email)
                .githubId(githubId)
                .phone(null)
                .password(null)
                .createdAt(LocalDateTime.now())
                .build();

        User savedUser = userRepository.save(user);
        userRoleRepository.assignRole(savedUser.getId(), guestRole.getId());

        return savedUser;
    }
}

package com.callagent.auth;

import com.callagent.persistence.entity.TeamMemberEntity;
import com.callagent.persistence.repository.TeamMemberRepository;
import com.callagent.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final TeamMemberRepository teamMemberRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    public Map<String, Object> login(String email, String password) {
        TeamMemberEntity member = teamMemberRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        if (!passwordEncoder.matches(password, member.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        member.setLastActive(LocalDateTime.now());
        teamMemberRepository.save(member);
        String token = jwtTokenProvider.generateToken(member.getId(), member.getEmail(), member.getRole());
        return Map.of(
                "success", true,
                "user", Map.of("id", member.getId(), "email", member.getEmail(), "name", member.getName(), "role", member.getRole()),
                "token", token);
    }

    public Map<String, Object> signup(String firstName, String lastName, String email, String password) {
        if (teamMemberRepository.findByEmail(email).isPresent()) {
            throw new IllegalStateException("Account with this email already exists");
        }
        TeamMemberEntity member = TeamMemberEntity.builder()
                .name(firstName + " " + lastName)
                .email(email)
                .password(passwordEncoder.encode(password))
                .role("viewer")
                .status("active")
                .build();
        member = teamMemberRepository.save(member);
        return Map.of(
                "success", true,
                "message", "Account created successfully",
                "user", Map.of("id", member.getId(), "email", member.getEmail(), "name", member.getName()));
    }
}

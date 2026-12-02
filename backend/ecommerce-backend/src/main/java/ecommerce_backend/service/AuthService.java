package ecommerce_backend.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ecommerce_backend.dto.AuthResponse;
import ecommerce_backend.dto.LoginRequest;
import ecommerce_backend.dto.RegisterRequest;
import ecommerce_backend.entity.Role;
import ecommerce_backend.entity.User;
import ecommerce_backend.repository.RoleRepository;
import ecommerce_backend.repository.UserRepository;

import java.util.List;
import java.util.Set;

@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException(
                "Email already registered"
            );
        }

        Role customerRole = roleRepository
            .findByName("ROLE_CUSTOMER")
            .orElseThrow(() ->
                new IllegalStateException(
                    "ROLE_CUSTOMER is missing from database"
                ));

        User user = new User();

        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setEmail(request.email());
        user.setPassword(
            passwordEncoder.encode(request.password())
        );
        user.setPhone(request.phone());
        user.setRoles(Set.of(customerRole));

        userRepository.save(user);

        return createAuthResponse(user);
    }

    public AuthResponse login(LoginRequest request) {

        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.email(),
                request.password()
            )
        );

        User user = userRepository
            .findByEmail(request.email())
            .orElseThrow();

        return createAuthResponse(user);
    }

    private AuthResponse createAuthResponse(User user) {

        String token = jwtService.generateToken(user);

        List<String> roles = user.getAuthorities()
            .stream()
            .map(authority -> authority.getAuthority())
            .toList();

        return new AuthResponse(
            token,
            "Bearer",
            jwtService.getExpiration() / 1000,
            user.getId(),
            user.getEmail(),
            user.getFirstName(),
            roles
        );
    }
}


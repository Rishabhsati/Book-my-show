package com.rishabh.Bookmyshowbackend.Service;

import com.rishabh.Bookmyshowbackend.DTOs.AuthResponse;
import com.rishabh.Bookmyshowbackend.DTOs.UserProfileDto;
import com.rishabh.Bookmyshowbackend.Enums.AccountStatus;
import com.rishabh.Bookmyshowbackend.Enums.Role;
import com.rishabh.Bookmyshowbackend.Exceptions.BusinessRuleException;
import com.rishabh.Bookmyshowbackend.Exceptions.DuplicateResourceException;
import com.rishabh.Bookmyshowbackend.Exceptions.ResourceNotFoundException;
import com.rishabh.Bookmyshowbackend.Models.User;
import com.rishabh.Bookmyshowbackend.Repository.UserRepository;
import com.rishabh.Bookmyshowbackend.Requests.ChangePasswordRequest;
import com.rishabh.Bookmyshowbackend.Requests.LoginRequest;
import com.rishabh.Bookmyshowbackend.Requests.RefreshTokenRequest;
import com.rishabh.Bookmyshowbackend.Requests.RegisterRequest;
import com.rishabh.Bookmyshowbackend.Security.JwtService;
import com.rishabh.Bookmyshowbackend.Security.SecurityUtils;
import com.rishabh.Bookmyshowbackend.Security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final NotificationService notificationService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        Role requestedRole = request.getRole() != null ? request.getRole() : Role.USER;
        if (requestedRole == Role.ADMIN) {
            throw new BusinessRuleException("Self-registration as ADMIN is not permitted");
        }

        String normalizedEmail = request.getEmailId().trim().toLowerCase();
        if (userRepository.existsByEmailIdIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("An account with this email already exists");
        }
        if (userRepository.existsByMobNo(request.getMobNo().trim())) {
            throw new DuplicateResourceException("An account with this mobile number already exists");
        }

        AccountStatus initialStatus = (requestedRole == Role.AGENT)
                ? AccountStatus.PENDING_APPROVAL
                : AccountStatus.ACTIVE;

        User user = User.builder()
                .name(request.getName().trim())
                .emailId(normalizedEmail)
                .mobNo(request.getMobNo().trim())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(requestedRole)
                .status(initialStatus)
                .build();

        user = userRepository.save(user);

        if (requestedRole == Role.AGENT) {
            notificationService.sendEmail(
                    user.getEmailId(),
                    "BookMyShow Partner Registration Received",
                    "Hello " + user.getName() + ",\n\nYour theater partner (Agent) account is pending admin approval. You will be able to log in once approved."
            );
            return AuthResponse.builder()
                    .message("Agent registration submitted and is pending admin approval")
                    .user(UserProfileDto.from(user))
                    .build();
        }

        notificationService.sendEmail(
                user.getEmailId(),
                "Welcome to BookMyShow!",
                "Hello " + user.getName() + "!\n\nWelcome to BookMyShow! Use promo code START100 on bookings above ₹300 for ₹100 off."
        );

        return issueTokens(user, "Registration successful");
    }

    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmailId().trim().toLowerCase();

        User user = userRepository.findByEmailIdIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }
        if (user.getStatus() == AccountStatus.PENDING_APPROVAL) {
            throw new DisabledException("Your agent account is pending admin approval");
        }
        if (user.getStatus() == AccountStatus.SUSPENDED) {
            throw new LockedException("Your account has been suspended. Please contact support.");
        }

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
        );

        return issueTokens(user, "Login successful");
    }

    public AuthResponse refresh(RefreshTokenRequest request) {
        String token = request.getRefreshToken();
        if (!jwtService.isTokenValid(token, JwtService.TOKEN_TYPE_REFRESH)) {
            throw new BadCredentialsException("Invalid or expired refresh token");
        }

        String email = jwtService.extractEmail(token);
        User user = userRepository.findByEmailIdIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getStatus() != AccountStatus.ACTIVE) {
            throw new DisabledException("Account is not active");
        }

        return issueTokens(user, "Token refreshed");
    }

    public UserProfileDto getCurrentProfile() {
        Integer userId = SecurityUtils.getCurrentUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return UserProfileDto.from(user);
    }

    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        Integer userId = SecurityUtils.getCurrentUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BusinessRuleException("Current password does not match");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        notificationService.sendEmail(
                user.getEmailId(),
                "Security Alert: Password Changed",
                "Hello " + user.getName() + ",\n\nYour BookMyShow password was recently changed. If this wasn't you, contact support immediately."
        );
    }

    private AuthResponse issueTokens(User user, String message) {
        UserPrincipal principal = new UserPrincipal(user);
        return AuthResponse.builder()
                .accessToken(jwtService.generateAccessToken(principal))
                .refreshToken(jwtService.generateRefreshToken(principal))
                .expiresInMs(jwtService.getAccessExpirationMs())
                .message(message)
                .user(UserProfileDto.from(user))
                .build();
    }
}

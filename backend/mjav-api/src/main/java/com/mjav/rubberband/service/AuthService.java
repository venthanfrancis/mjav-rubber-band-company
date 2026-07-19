package com.mjav.rubberband.service;

import com.mjav.rubberband.dto.LoginRequestDto;
import com.mjav.rubberband.dto.LoginResponseDto;
import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.enums.UserAccountStatus;
import com.mjav.rubberband.exception.BadRequestException;
import com.mjav.rubberband.exception.UnauthorizedException;
import com.mjav.rubberband.repository.UserRepository;
import com.mjav.rubberband.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponseDto login(LoginRequestDto requestDto) {
        User user = userRepository.findByEmail(requestDto.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (user.getAccountStatus() == UserAccountStatus.PENDING) {
            throw new BadRequestException("Your account is waiting for admin approval.");
        }

        if (user.getAccountStatus() == UserAccountStatus.REJECTED) {
            throw new BadRequestException("Your account was rejected. Please contact the administrator.");
        }

        boolean passwordMatches = passwordEncoder.matches(
                requestDto.getPassword(),
                user.getPassword());

        if (!passwordMatches) {
            throw new UnauthorizedException("Invalid email or password");
        }

        if (!user.isActive()) {
            throw new BadRequestException("User account is inactive");
        }

        String token = jwtService.generateToken(user);

        return new LoginResponseDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                "Login successful",
                token);
    }
}

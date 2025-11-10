package com.estatecenter.service.user.service;

import com.estatecenter.service.user.dto.CredentialsDto;
import com.estatecenter.service.user.dto.UserCreationDto;
import com.estatecenter.service.user.dto.UserDto;
import com.estatecenter.service.user.entity.User;
import com.estatecenter.service.user.mapper.UserMapper;
import com.estatecenter.service.user.repository.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.CharBuffer;
import java.util.Base64;
import java.util.Date;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       UserMapper userMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
    }

    @Value("${security.jwt.token.secret-key:secret-key}")
    private String secretKey;

    @PostConstruct
    protected void init() {
        secretKey = Base64.getEncoder().encodeToString(secretKey.getBytes());
    }

    public UserDto signIn(CredentialsDto credentialsDto) {
        User user = userRepository.findByLogin(credentialsDto.login())
                .orElseThrow(() -> new BadCredentialsException("User not found"));
        if (passwordEncoder.matches(CharBuffer.wrap(credentialsDto.password()), user.getPassword())) {
            return userMapper.toUserDto(user, createToken(user));
        }
        throw new BadCredentialsException("Invalid password");
    }

    public UserDto validateToken(String token) {
        String login = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(secretKey.getBytes()))
                .build()
                .parseSignedClaims(token).getPayload()
                .getSubject();
        Optional<User> optional = userRepository.findByLogin(login);
        if (optional.isEmpty()) {
            throw new BadCredentialsException("User not found");
        }
        User user = optional.get();
        return userMapper.toUserDto(user, createToken(user));
    }

    private String createToken(User user) {
        Claims claims = Jwts.claims().subject(user.getLogin()).build();
        Date now = new Date();
        Date expiration = new Date(now.getTime() + 3_600_000);
        return Jwts.builder()
                .claims(claims)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(Keys.hmacShaKeyFor(secretKey.getBytes()))
                .compact();
    }

    public UserDto signUp(UserCreationDto userCreationDto) {
        Optional<User> optional = userRepository.findByLogin(userCreationDto.login());
        if (optional.isPresent()) {
            throw new DuplicateKeyException("User already in database");
        }
        User user = userMapper.toUser(userCreationDto, passwordEncoder.encode(CharBuffer.wrap(userCreationDto.password())));
        userRepository.save(user);
        return new UserDto(0L, user.getLogin(), null);
    }
}

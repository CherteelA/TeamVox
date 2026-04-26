package com.teamvox.teamvox.controller;

import com.teamvox.teamvox.DTO.*;
import com.teamvox.teamvox.Exception.BadRequestException;
import com.teamvox.teamvox.Exception.MyException;
import com.teamvox.teamvox.repository.Client;
import com.teamvox.teamvox.repository.ClientRepository;
import com.teamvox.teamvox.repository.RefreshToken;
import com.teamvox.teamvox.service.ClientService;
import com.teamvox.teamvox.service.JwtService;
import com.teamvox.teamvox.service.RefreshTokenService;
import com.teamvox.teamvox.service.StatusService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.beans.Transient;
import java.time.Instant;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final ClientService clientService;
    private final JwtService jwtService;
    private final ClientRepository clientRepository;
    private final RefreshTokenService refreshTokenService;
    private final StatusService statusService;

    private final BCryptPasswordEncoder passwordEncoder;
    public AuthController(ClientService clientService, JwtService jwtService, ClientRepository clientRepository, RefreshTokenService refreshTokenService, StatusService statusService, BCryptPasswordEncoder passwordEncoder) {
        this.clientService = clientService;
        this.jwtService = jwtService;
        this.clientRepository = clientRepository;
        this.refreshTokenService = refreshTokenService;
        this.statusService = statusService;

        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> authenticateUser(@RequestBody LoginRequest loginRequest, HttpServletResponse response) {
        Client client = clientRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new BadRequestException("Bad email"));
        boolean isPasswordCorrect = passwordEncoder.matches(loginRequest.getPassword(), client.getPassword());

        if (!isPasswordCorrect) {
            throw new BadRequestException("Invalid password");
        }

        if(statusService.getStatus(client.getId()) != 0){
            throw new MyException("user already online");
        }

        String jwt = jwtService.generateAccessToken(client.getEmail(), client.getId());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(client.getId());

        ResponseCookie cookie = ResponseCookie.from("refreshToken", refreshToken.getToken())
                .httpOnly(true)
                .path("/")
                .maxAge(30 * 24 * 60 * 60)
                .build();
        return ResponseEntity.ok()
                .header(org.springframework.http.HttpHeaders.SET_COOKIE, cookie.toString())
                .body(new LoginResponse(client.getEmail(), client.getId(), jwt, client.getName(), client.getAvatar()));
    }


    @PostMapping("/refresh/me")
    public ResponseEntity<ClientDTO> getMyData(@CookieValue(name = "refreshToken") String tokenFromCookie) {

        RefreshToken refreshToken = refreshTokenService.findByToken(tokenFromCookie).orElseThrow(() -> new BadRequestException("Bad refresh token"));
        refreshTokenService.verifyExpiration(refreshToken);

        Client client = refreshToken.getClient();
        if(statusService.getStatus(client.getId()) != 0){
            throw new MyException("user already online");
        }
        String newAccessToken = jwtService.generateAccessToken(client.getName(), client.getId());

        ClientDTO clientDTO = ClientDTO.createUserDTO(client);
        clientDTO.setToken(newAccessToken);
        return ResponseEntity.ok(clientDTO);

    }


    @PostMapping(path = "/refresh")
    public ResponseEntity<LoginResponse> refreshToken(@CookieValue(name = "refreshToken") String tokenFromCookie) {

        RefreshToken refreshToken = refreshTokenService.findByToken(tokenFromCookie).orElseThrow(() -> new BadRequestException("Refresh token is missing or expired"));

        refreshTokenService.verifyExpiration(refreshToken);

        int daysLeft = refreshTokenService.checkDateLeftToExpired(refreshToken);

        String accessToken = jwtService.generateAccessToken(refreshToken.getClient().getName(), refreshToken.getClient().getId());
        LoginResponse body = new LoginResponse(
                refreshToken.getClient().getEmail(),
                refreshToken.getClient().getId(),
                accessToken,
                refreshToken.getClient().getName(),
                refreshToken.getClient().getAvatar()

        );

        var responseBuilder = ResponseEntity.ok();

        if (daysLeft < 15) {
            RefreshToken updatedSecret = refreshTokenService.updateRefreshToken(refreshToken, refreshToken.getClient().getId());
            ResponseCookie cookie = ResponseCookie.from("refreshToken", updatedSecret.getToken())
                    .httpOnly(true)
                    .path("/")
                    .maxAge(30 * 24 * 60 * 60)
                    .build();
            responseBuilder.header(HttpHeaders.SET_COOKIE, cookie.toString());
        }

        return responseBuilder.body(body);

    }


    @Transactional
    @PostMapping(path = "/registre")
    public ResponseEntity<LoginResponse> registre(@RequestBody NewClientDTO clientDTO){
        Client client = clientService.createClient(clientDTO);

        String jwt = jwtService.generateAccessToken(client.getName(), client.getId());


        RefreshToken refreshToken = refreshTokenService.createRefreshToken(client.getId());


        ResponseCookie cookie = ResponseCookie.from("refreshToken", refreshToken.getToken())
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(30 * 24 * 60 * 60)
                .sameSite("Lax")
                .build();

        return ResponseEntity.ok()
                .header(org.springframework.http.HttpHeaders.SET_COOKIE, cookie.toString())
                .body(new LoginResponse(client.getEmail(), client.getId(), jwt, client.getName(), client.getAvatar()));
    }


    @Transactional
    @PostMapping("logout")
    public ResponseEntity<Void> logout(@CookieValue(name = "refreshToken", required = false) String refreshToken){
        refreshTokenService.logout(refreshToken);
        return ResponseEntity.noContent().build();
    }

}

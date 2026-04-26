package com.teamvox.teamvox.service;

import com.teamvox.teamvox.DTO.ClientDTO;
import com.teamvox.teamvox.Exception.MyException;
import com.teamvox.teamvox.repository.ClientRepository;
import com.teamvox.teamvox.repository.RefreshToken;
import com.teamvox.teamvox.repository.RefreshTokenRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

@Service
public class RefreshTokenService {


    private Long refreshTokenDurationMs = 2592000000L; // Например, 30 дней


    private RefreshTokenRepository refreshTokenRepository;


    private ClientRepository clientRepository;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, ClientRepository clientRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.clientRepository = clientRepository;
    }

    public RefreshToken createRefreshToken(UUID userId) {
        RefreshToken refreshToken = new RefreshToken();

        refreshToken.setClient(clientRepository.findById(userId).get());
        refreshToken.setExpiryDate(Instant.now().plusMillis(refreshTokenDurationMs));
        refreshToken.setToken(UUID.randomUUID().toString());

        return refreshTokenRepository.save(refreshToken);
    }

    public RefreshToken updateRefreshToken(RefreshToken oldToken, UUID userId){

        refreshTokenRepository.deleteByToken(oldToken.getToken());

        return createRefreshToken(userId);


    }


    public void verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().compareTo(Instant.now()) < 0) {
            refreshTokenRepository.delete(token);
            throw new MyException("Refresh token was expired");
        }
    }

    public Optional<RefreshToken> findByToken(String tokenFromCookie){
        return refreshTokenRepository.findByToken(tokenFromCookie);
    }


    public void logout(String refreshToken) {
        Optional<RefreshToken> refreshTokenOptional = refreshTokenRepository.findByToken(refreshToken);
        if(refreshTokenOptional.isEmpty()){
            return;
        }
        refreshTokenRepository.deleteByToken(refreshToken);
    }

    public int checkDateLeftToExpired(RefreshToken refreshToken){
        Instant expiryDate = refreshToken.getExpiryDate();
        Instant now = Instant.now();
        long daysLeft = ChronoUnit.DAYS.between(now, expiryDate);
        return (int) daysLeft;
    }

}

package com.teamvox.teamvox.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {


    @Query(value = "SELECT * FROM refresh_token WHERE token=:token", nativeQuery = true)
    Optional<RefreshToken> findByToken(String token);

    @Modifying
    @Query(value = "DELETE FROM refresh_token WHERE token=:token", nativeQuery = true)
    void deleteByToken(String token);
}

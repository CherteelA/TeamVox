package com.teamvox.invitationgenerator.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ClientRepository extends JpaRepository<Client, UUID> {

    @Query(value = "SELECT * FROM client WHERE name=:name", nativeQuery = true )
    Optional<Client> findByName(String name);

    @Query(value = "SELECT * FROM client WHERE email=:email", nativeQuery = true )
    Optional<Client> findByEmail(String email);
}

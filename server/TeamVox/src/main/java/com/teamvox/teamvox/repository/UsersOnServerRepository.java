package com.teamvox.teamvox.repository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UsersOnServerRepository extends JpaRepository<UsersOnServer, UUID> {

    @Query(value = "SELECT * FROM server_users WHERE server_id=:server_id AND client_id=:client_id", nativeQuery = true)
    Optional<UsersOnServer> getUserOnServerByServerIdAndClientId(UUID server_id, UUID client_id);


    @Query("SELECT u.client FROM UsersOnServer u WHERE u.server.id = :id")
    List<Client> getClientsByServerId(@Param("id") UUID id);

    @Query("SELECT u.server FROM UsersOnServer u WHERE u.client.id = :id")
    List<Server> getServersByUserId(@Param("id") UUID id);

}

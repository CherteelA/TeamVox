package com.teamvox.statusserver.repository;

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

    @Query(value = "select server_id from server_users where client_id=:user_id", nativeQuery = true)
    List<UUID> getServerIdsByUserId(UUID user_id);

    @Query(value = "select client_id from server_users where server_id=:server_id", nativeQuery = true)
    List<UUID> getUsersIdsByServerId(UUID server_id);

}

package com.teamvox.teamvox.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface UserStatusRepository extends MongoRepository<UserStatus, UUID> {
    int countByServerAndStatusGreaterThan(UUID server, short status);
}

package com.teamvox.teamvox.service;

import com.teamvox.teamvox.DTO.ServerClientDTO;
import com.teamvox.teamvox.Exception.BadRequestException;
import com.teamvox.teamvox.Exception.MyException;
import com.teamvox.teamvox.repository.Client;
import com.teamvox.teamvox.repository.UserStatus;
import com.teamvox.teamvox.repository.UserStatusRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class StatusService {

    private final UserStatusRepository userStatusRepository;

    public StatusService(UserStatusRepository userStatusRepository) {
        this.userStatusRepository = userStatusRepository;
    }



    public List<UserStatus> getAllUsersById(List<UUID> ids){
        return userStatusRepository.findAllById(ids);
    }


    public int getStatus(UUID clientId){
        UserStatus userStatus = userStatusRepository.findById(clientId).orElseThrow(() -> new MyException("User not found"));
        return userStatus.getStatus();
    }


}

package com.teamvox.statusserver.service;

import com.teamvox.statusserver.DTO.UserVoiceDTO;
import com.teamvox.statusserver.repository.UserStatus;
import com.teamvox.statusserver.repository.UserStatusRepository;
import com.teamvox.statusserver.repository.UsersOnServerRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class StatusService {

    private final UsersOnServerRepository usersOnServerRepository;
    private final UserStatusRepository userStatusRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final RestTemplate restTemplate;

    @Value("${app.voiceServerUrl}")
    String url;

    @Value("${app.voiceServerKey}")
    private String voiceKey;

    public StatusService(UsersOnServerRepository usersOnServerRepository, UserStatusRepository userStatusRepository, SimpMessagingTemplate messagingTemplate, RestTemplate restTemplate) {
        this.usersOnServerRepository = usersOnServerRepository;
        this.userStatusRepository = userStatusRepository;
        this.messagingTemplate = messagingTemplate;
        this.restTemplate = restTemplate;
    }

    public void disconnect(UUID userId) {
        Optional<UserStatus> userStatusOptional = userStatusRepository.findById(userId);
        if(userStatusOptional.isPresent()){
            UserStatus userStatus = userStatusOptional.get();
            userStatus.setStatus((short) 0);
            userStatusRepository.save(userStatus);
            List<UUID> serverIds = usersOnServerRepository.getServerIdsByUserId(userId);
            UserStatus update = new UserStatus(userId, (short) 0, null);
            for(UUID i : serverIds){
                messagingTemplate.convertAndSend("/topic/server." + i, update);
            }
            UserVoiceDTO userVoiceDTO = new UserVoiceDTO();
            userVoiceDTO.setUserId(userId);

            HttpHeaders headers = new HttpHeaders();
            headers.set("X-Internal-Secret", voiceKey);
            HttpEntity<UserVoiceDTO> entity = new HttpEntity<>(userVoiceDTO, headers);
            restTemplate.postForObject(
                    url + "/exit",
                    entity,
                    Void.class
            );
        }
    }

    public void updateUserStatus(UserStatus userStatus) {
        if(userStatus.getId() == null){
            log.error("id is null");
        }
        UserStatus update = new UserStatus(userStatus.getId(), userStatus.getStatus(), userStatus.getServer());
        List<UUID> serverIds = usersOnServerRepository.getServerIdsByUserId(userStatus.getId());
        setStatus(userStatus);
        for(UUID i : serverIds){
            messagingTemplate.convertAndSend("/topic/server." + i, update);
        }
    }




    public void setStatus(UserStatus userStatus){
        userStatusRepository.save(userStatus);
    }

    public void updateServer(UUID id, int flag) {
        UserStatus userStatus = new UserStatus(null, (short) flag, id);

        List<UUID> ids = usersOnServerRepository.getUsersIdsByServerId(id);

        for(var u : ids){
            messagingTemplate.convertAndSend("/topic/user." + u, userStatus);
        }





    }
}

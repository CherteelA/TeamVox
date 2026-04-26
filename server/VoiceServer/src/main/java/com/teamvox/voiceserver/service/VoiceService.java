package com.teamvox.voiceserver.service;

import com.teamvox.voiceserver.DTO.UserVoiceDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class VoiceService {

    private final VoiceRegistry registry;


    private final int UDP_PORT = 9999;

    public VoiceService(VoiceRegistry registry) {
        this.registry = registry;
    }

    public ResponseEntity<UserVoiceDTO> enterOnServer(UserVoiceDTO userVoiceDTO) {

        String secretKey = UUID.randomUUID().toString();


        userVoiceDTO.setSecretKey(secretKey);
        userVoiceDTO.setUdpPort(UDP_PORT);

        registry.registerPending(secretKey, userVoiceDTO);

        System.out.println("User " + userVoiceDTO.getUserId() + " is authorized. Waiting for UDP on port " + UDP_PORT);

        return ResponseEntity.ok(userVoiceDTO);
    }

    public ResponseEntity<UserVoiceDTO> exit(UserVoiceDTO userVoiceDTO) {
        registry.removeSession(userVoiceDTO.getUserId());
        return ResponseEntity.ok(userVoiceDTO);
    }
}

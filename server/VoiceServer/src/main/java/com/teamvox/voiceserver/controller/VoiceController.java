package com.teamvox.voiceserver.controller;

import ch.qos.logback.classic.Logger;
import com.teamvox.voiceserver.DTO.UserVoiceDTO;
import com.teamvox.voiceserver.service.VoiceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("api/")
public class VoiceController {

    @Value("${app.statusKey}")
    private String internalKey;

    private final VoiceService voiceService;

    public VoiceController(VoiceService voiceService) {
        this.voiceService = voiceService;
    }

    @PostMapping("enter")
    public ResponseEntity<UserVoiceDTO> enterOnServer(@RequestBody UserVoiceDTO userVoiceDTO){
        return voiceService.enterOnServer(userVoiceDTO);
    }

    @PostMapping("exit")
    public ResponseEntity<UserVoiceDTO> exitFromServer(@RequestBody UserVoiceDTO userVoiceDTO, @RequestHeader("X-Internal-Secret") String secret){

        if (!internalKey.equals(secret)) {
            log.warn("Попытка неавторизованного доступа к API exit!");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return voiceService.exit(userVoiceDTO);
    }


}

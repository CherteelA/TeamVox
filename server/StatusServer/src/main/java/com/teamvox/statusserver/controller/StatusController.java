package com.teamvox.statusserver.controller;

import com.teamvox.statusserver.repository.UserStatus;
import com.teamvox.statusserver.service.StatusService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("api/")
public class StatusController {

    private final StatusService statusService;

    public StatusController(StatusService statusService) {
        this.statusService = statusService;
    }

    @PostMapping("status")
    public ResponseEntity<UserStatus> newStatus(@RequestBody UserStatus userStatus){
        statusService.updateUserStatus(userStatus);
        return ResponseEntity.ok(userStatus);
    }

    @PostMapping("server")
    public void updateServer(@RequestParam UUID id, @RequestParam int flag){
        statusService.updateServer(id, flag);
    }

}

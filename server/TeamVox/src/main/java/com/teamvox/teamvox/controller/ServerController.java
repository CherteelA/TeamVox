package com.teamvox.teamvox.controller;

import com.teamvox.teamvox.DTO.*;
import com.teamvox.teamvox.repository.Server;
import com.teamvox.teamvox.service.JwtService;
import com.teamvox.teamvox.service.ServerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("api/")
public class ServerController {

    private final ServerService serverService;

    private final JwtService jwtService;

    public ServerController(ServerService serverService, JwtService jwtService) {
        this.serverService = serverService;

        this.jwtService = jwtService;
    }

    @PostMapping("server")
    public ResponseEntity<ServerDTO> createServer(@RequestHeader("Authorization") String authHeader, @RequestBody CreateServerDTO createServerDTO){
        String token = authHeader.startsWith("Bearer ") ? authHeader.substring(7) : authHeader;

        UUID userId = jwtService.extractId(token);
        return serverService.createServer(createServerDTO, userId);
    }

    @PutMapping("server")
    public ResponseEntity<ServerDTO> changeNameOrAvatar(@RequestBody ChangeNameDTO changeNameDTO,@RequestHeader("Authorization") String authHeader){
        String token = authHeader.startsWith("Bearer ") ? authHeader.substring(7) : authHeader;

        UUID userId = jwtService.extractId(token);
        return serverService.changeNameOrAvatar(changeNameDTO, userId);
    }

    @GetMapping("servers/{id}")
    public ResponseEntity<ServerDTO> getServer(@PathVariable UUID id, @RequestHeader("Authorization") String authHeader){
        String token = authHeader.startsWith("Bearer ") ? authHeader.substring(7) : authHeader;

        UUID userId = jwtService.extractId(token);
        return serverService.getServer(id, userId);
    }

    @GetMapping("servers")
    public ResponseEntity<List<ServerDTO>> getServers(@RequestParam UUID id){
        return serverService.getServers(id);
    }

    @DeleteMapping("servers/{id}")
    public ResponseEntity<Void> deleteServer(@PathVariable UUID id, @RequestHeader("Authorization") String authHeader){
        String token = authHeader.startsWith("Bearer ") ? authHeader.substring(7) : authHeader;

        UUID userId = jwtService.extractId(token);
        serverService.deleteServer(id, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("userOnServer")
    public ResponseEntity<List<ClientDTO>> getUsersOnServer(@RequestParam UUID id){
        return serverService.getUsersOnServer(id);
    }

}

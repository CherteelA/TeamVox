package com.teamvox.invitationgenerator.service;

import com.teamvox.invitationgenerator.Exception.BadRequestException;
import com.teamvox.invitationgenerator.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

@Service
public class LinkService {

    private final ServerRepository serverRepository;

    private final UsersOnServerRepository usersOnServerRepository;

    private final ClientRepository clientRepository;

    private final JwtService jwtService;

    public LinkService(ServerRepository serverRepository, UsersOnServerRepository usersOnServerRepository, ClientRepository clientRepository, JwtService jwtService) {
        this.serverRepository = serverRepository;
        this.usersOnServerRepository = usersOnServerRepository;
        this.clientRepository = clientRepository;
        this.jwtService = jwtService;
    }


    public ResponseEntity<String> createLink(UUID serverId, UUID userId){

        Optional<Server> optionalServer = serverRepository.findById(serverId);
        if(optionalServer.isEmpty()){
            throw new BadRequestException("Server not found");
        }
        if(!optionalServer.get().getClient().getId().equals(userId)){
            throw new BadRequestException("Access denied");
        }

        return ResponseEntity.ok(jwtService.generateInviteToken(serverId));
    }


    public ResponseEntity<String> inviteOnServer(String link, UUID userId) {

        if (!jwtService.isTokenValid(link)) {
            return ResponseEntity.status(HttpStatus.GONE).body("Token expired");
        }

        UUID serverId = jwtService.extractServerId(link);

        if(usersOnServerRepository.getUserOnServerByServerIdAndClientId(serverId, userId).isPresent()){
            throw new BadRequestException("Already on the server");
        }

        Optional<Server> s = serverRepository.findById(serverId);
        if(s.isEmpty()) {
            throw new BadRequestException("Server not found");
        }
        Server server = s.get();

        server.setCountUsers(server.getCountUsers() + 1);
        serverRepository.save(server);

        Client clientProxy = clientRepository.getReferenceById(userId);

        UsersOnServer linkage = new UsersOnServer();
        linkage.setServer(server);
        linkage.setClient(clientProxy);

        usersOnServerRepository.save(linkage);

        return ResponseEntity.ok(server.getId().toString());
    }

    public ResponseEntity<Server> logout(UUID userId, UUID serverId){
        Optional<UsersOnServer> usersOnServerOptional = usersOnServerRepository.getUserOnServerByServerIdAndClientId(serverId, userId);
        if(usersOnServerOptional.isEmpty()){
            throw new BadRequestException("User is not on the server");
        }

        UsersOnServer usersOnServer = usersOnServerOptional.get();
        usersOnServerRepository.delete(usersOnServer);

        Server server = serverRepository.findById(serverId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Server not found"));
        server.setCountUsers(server.getCountUsers() - 1);

        return ResponseEntity.ok(serverRepository.save(server));
    }

}

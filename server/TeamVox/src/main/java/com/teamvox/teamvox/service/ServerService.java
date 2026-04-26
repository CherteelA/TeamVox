package com.teamvox.teamvox.service;

import com.teamvox.teamvox.DTO.*;
import com.teamvox.teamvox.Exception.MyException;
import com.teamvox.teamvox.repository.*;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ServerService {
    private final ServerRepository serverRepository;
    private final ClientRepository clientRepository;
    private final UsersOnServerRepository usersOnServerRepository;
    private final StatusService statusService;
    private final UserStatusRepository userStatusRepository;
    public ServerService(ServerRepository serverRepository, ClientRepository clientRepository, UsersOnServerRepository usersOnServerRepository, StatusService statusService, UserStatusRepository userStatusRepository) {
        this.serverRepository = serverRepository;
        this.clientRepository = clientRepository;
        this.usersOnServerRepository = usersOnServerRepository;
        this.statusService = statusService;
        this.userStatusRepository = userStatusRepository;
    }

    public ResponseEntity<ServerDTO> createServer(CreateServerDTO createServerDTO, UUID id) {

        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        Server server = new Server();
        server.setName(createServerDTO.getName());
        server.setAvatar(createServerDTO.getAvatar());
        server.setClient(client);
        server.setCountUsers(1);
        Server savedServer = serverRepository.save(server);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .replacePath("/api/servers/{id}")
                .buildAndExpand(savedServer.getId())
                .toUri();
        UsersOnServer usersOnServer = new UsersOnServer();
        usersOnServer.setClient(client);
        usersOnServer.setServer(savedServer);
        usersOnServerRepository.save(usersOnServer);


        return ResponseEntity.created(location).body(ServerDTO.createServerDTO(savedServer, 0));
    }


    public ResponseEntity<ServerDTO> changeNameOrAvatar(ChangeNameDTO changeNameDTO, UUID id){

        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        Optional<Server> serverOptional = serverRepository.findById(changeNameDTO.getId());

        if(serverOptional.isEmpty()){
            throw new MyException("Server isn`t exists");
        }

        Server server = serverOptional.get();
        if(client.getId() != server.getClient().getId()){
            throw new MyException("Access denied");
        }

        if(!changeNameDTO.getNewName().isEmpty()) {
            server.setName(changeNameDTO.getNewName());
        }
        if(!changeNameDTO.getNewAvatar().isEmpty()){
            server.setAvatar(changeNameDTO.getNewAvatar());
        }
        server = serverRepository.save(server);

        return ResponseEntity.ok(ServerDTO.createServerDTO(server, getUserOnline(server.getId())));
    }




    public ResponseEntity<ServerDTO> getServer(UUID id,  UUID userId) {




        Client client = clientRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if(usersOnServerRepository.getUserOnServerByServerIdAndClientId(id, client.getId()).isEmpty()){
            throw new MyException("The user is not on the server");
        }


        Optional<Server> serverOptional = serverRepository.findById(id);



        if(serverOptional.isEmpty()){
            throw new MyException("Server isn`t exists");
        }
        Server server = serverOptional.get();
        return ResponseEntity.ok(ServerDTO.createServerDTO(server, getUserOnline(server.getId())));
    }

    public ResponseEntity<List<ServerDTO>> getServers(UUID id) {

        List<Server> servers = usersOnServerRepository.getServersByUserId(id);
        List<ServerDTO> serverDTOs = new ArrayList<>();
        for(Server s : servers){
            serverDTOs.add(ServerDTO.createServerDTO(s, getUserOnline(s.getId())));
        }

        return ResponseEntity.ok(serverDTOs);


    }

    public void deleteServer(UUID id, UUID userId) {

        Optional<Server> serverOptional = serverRepository.findById(id);

        Server server = serverOptional
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Server not found"));

        if(!server.getClient().getId().equals(userId)){
            throw new MyException("Access denied");
        }

        serverRepository.delete(server);

    }


    public ResponseEntity<List<ClientDTO>> getUsersOnServer(UUID id){
        List<Client> clients = usersOnServerRepository.getClientsByServerId(id);
        Map<UUID,ClientDTO> clientsDTO = new HashMap<>();
        List<UUID> ids = new ArrayList<>();
        for(var i : clients){
            ids.add(i.getId());
            clientsDTO.put(i.getId() ,ClientDTO.createUserDTO(i));
        }
        List<ClientDTO> ans = new ArrayList<>();

        List<UserStatus> users = statusService.getAllUsersById(ids);

        for(UserStatus i : users){
            ClientDTO clientDTO = clientsDTO.get(i.getId());
            clientDTO.setStatus(i.getStatus());
            clientDTO.setServer(i.getServer());
            ans.add(clientDTO);
        }

        return ResponseEntity.ok(ans);
    }

    private int getUserOnline(UUID serverId){
        return userStatusRepository.countByServerAndStatusGreaterThan(serverId, (short) 1);
    }


}

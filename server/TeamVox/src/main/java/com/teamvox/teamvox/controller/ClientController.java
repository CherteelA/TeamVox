package com.teamvox.teamvox.controller;

import com.teamvox.teamvox.DTO.ChangeClientData;
import com.teamvox.teamvox.DTO.ClientData;
import com.teamvox.teamvox.repository.Client;
import com.teamvox.teamvox.service.ClientService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @PutMapping("/client")
    public ResponseEntity<Client> changeNameOrAvatar(@RequestBody ChangeClientData changeClientData){
        return clientService.changeNameOrAvatar(changeClientData);
    }

    @GetMapping("/clients/server/{id}")
    public ResponseEntity<List<ClientData>> getClientOnServer(@PathVariable UUID id){
        return clientService.getClientsOnServer(id);
    }


}

package com.teamvox.teamvox.service;

import com.teamvox.teamvox.DTO.ChangeClientData;
import com.teamvox.teamvox.DTO.ClientData;
import com.teamvox.teamvox.DTO.NewClientDTO;
import com.teamvox.teamvox.Exception.MyException;
import com.teamvox.teamvox.repository.Client;
import com.teamvox.teamvox.repository.ClientRepository;
import com.teamvox.teamvox.repository.UsersOnServerRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ClientService {
    private String baseAvatarUrl = "https://www.perunica.ru/uploads/posts/2011-10/1319832745_0_6065c_b70de565_l.jpg";
    private final ClientRepository clientRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final UsersOnServerRepository usersOnServerRepository;
    public ClientService(ClientRepository clientRepository, BCryptPasswordEncoder passwordEncoder, UsersOnServerRepository usersOnServerRepository) {
        this.clientRepository = clientRepository;
        this.passwordEncoder = passwordEncoder;
        this.usersOnServerRepository = usersOnServerRepository;
    }


    public Client createClient(NewClientDTO clientDTO){

        Optional<Client> optionalClient = clientRepository.findByEmail(clientDTO.getEmail());
        if(optionalClient.isPresent()){
            throw new MyException("Email exists");
        }



        Client client = new Client();
        client.setEmail(clientDTO.getEmail());
        client.setName(clientDTO.getName());
        String encodedPassword = passwordEncoder.encode(clientDTO.getPassword());
        client.setPassword(encodedPassword);
        client.setAvatar(baseAvatarUrl);

        clientRepository.save(client);

        optionalClient = clientRepository.findByEmail(clientDTO.getEmail());
        if(optionalClient.isEmpty()){
            throw new MyException("Registration successful but login failed");
        }

        return optionalClient.get();
    }


    public ResponseEntity<Client> changeNameOrAvatar(ChangeClientData changeClientData){
        //todo проверка на авторизацию и id в токен
        Optional<Client> optionalClient = clientRepository.findById(changeClientData.getId());
        if(optionalClient.isEmpty()){
            throw new MyException("Client isn`t exist");
        }

        Client client = optionalClient.get();
        if(!changeClientData.getNewAvatar().isEmpty()){
            client.setAvatar(changeClientData.getNewAvatar());
        }
        if(!changeClientData.getNewName().isEmpty()){
            client.setName(changeClientData.getNewName());
        }
        return ResponseEntity.ok(clientRepository.save(client));
    }


    public ResponseEntity<List<ClientData>> getClientsOnServer(UUID id){
        List<Client> clients = usersOnServerRepository.getClientsByServerId(id);
        List<ClientData> clientsDTO = new ArrayList<>();

        for(Client i : clients){
            ClientData clientData = new ClientData(i.getName(), i.getAvatar());
            clientsDTO.add(clientData);
        }

        return ResponseEntity.ok(clientsDTO);
    }

}

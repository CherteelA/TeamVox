package com.teamvox.invitationgenerator.Controller;


import com.teamvox.invitationgenerator.DTO.UserServerDTO;
import com.teamvox.invitationgenerator.repository.Server;
import com.teamvox.invitationgenerator.service.JwtService;
import com.teamvox.invitationgenerator.service.LinkService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("api/")
public class LinkController {

    private final JwtService jwtService;

    private final LinkService linkService;

    public LinkController(JwtService jwtService, LinkService linkService) {
        this.jwtService = jwtService;
        this.linkService = linkService;
    }

    @GetMapping("link")
    public ResponseEntity<String> getLink(@RequestParam UUID id, @RequestHeader("Authorization") String authHeader){
        String token = authHeader.startsWith("Bearer ") ? authHeader.substring(7) : authHeader;

        UUID userId = jwtService.extractId(token);

        return linkService.createLink(id, userId);
    }

    @PostMapping("link")
    public ResponseEntity<String> invite(@RequestBody String link, @RequestHeader("Authorization") String authHeader){
        String token = authHeader.startsWith("Bearer ") ? authHeader.substring(7) : authHeader;

        UUID userId = jwtService.extractId(token);

        return linkService.inviteOnServer(link, userId);
    }

    @PostMapping("out")
    public ResponseEntity<Server> logOutOfTheServer(@RequestBody UserServerDTO userServerDTO){
        return linkService.logout(userServerDTO.getUserId(), userServerDTO.getServerId());

    }

}

package com.teamvox.teamvoxclient.service;

import com.teamvox.teamvoxclient.DTO.*;
import com.teamvox.teamvoxclient.exceptions.AccessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class ClientService {
    private final RestClient restClient;

    @Value("${app.inviteService}")
    private String inviteServerBaseUrl;

    @Value("${app.statusService}")
    private String statusServerBaseUrl;

    @Value("${app.voiceService}")
    private String voiceServerBaseUrl;
    public ClientService(RestClient restClient) {
        this.restClient = restClient;
    }

    public ResponseEntity<ChangeClientData> changeData(String accessToken, ChangeClientData changeClientData){
        return restClient.put()
                .uri("/api/client")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + accessToken)
                .body(changeClientData)
                .retrieve()
                .onStatus(status -> status.isError() && status != HttpStatusCode.valueOf(401), (req, resp) -> {
                    String errorMessage = new String(resp.getBody().readAllBytes());
                    log.error(errorMessage);

                    if (resp.getStatusCode().value() == 403) {
                        log.error("Доступ запрещен. Возможно, нужно обновить токен.");
                    }
                    throw new RuntimeException("Ошибка авторизации: " + resp.getStatusCode());
                })
                .toEntity(ChangeClientData.class);
    }

    public ResponseEntity<CreateServerDTO> createServer(String accessToken, CreateServerDTO createServerDTO){
        return restClient.post()
                .uri("/api/server")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + accessToken)
                .body(createServerDTO)
                .retrieve()
                .onStatus(status -> status.isError() && status != HttpStatusCode.valueOf(401), (req, resp) -> {
                    String errorMessage = new String(resp.getBody().readAllBytes());
                    log.error(errorMessage);

                    if (resp.getStatusCode().value() == 403) {
                        log.error("Доступ запрещен. Возможно, нужно обновить токен.");
                    }
                    throw new RuntimeException("Ошибка авторизации: " + resp.getStatusCode());
                })
                .toEntity(CreateServerDTO.class);
    }

    public ResponseEntity<List<ServerDTO>> loadServers(UUID id, String accessToken){
        return restClient.get()
                .uri("/api/servers?id=" + id.toString())
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .onStatus(status -> status.isError() && status != HttpStatusCode.valueOf(401), (req, resp) -> {
                    String errorMessage = new String(resp.getBody().readAllBytes());
                    log.error(errorMessage);

                    if (resp.getStatusCode().value() == 403) {
                        log.error("Доступ запрещен. Возможно, нужно обновить токен.");
                    }
                    throw new RuntimeException("Ошибка авторизации: " + resp.getStatusCode());
                })
                .toEntity(new ParameterizedTypeReference<List<ServerDTO>>() {});
    }

    public ResponseEntity<List<UserDTO>> loadUsers(UUID id, String accessToken){
        return restClient.get()
                .uri("/api/userOnServer?id=" + id.toString())
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .onStatus(status -> status.isError() && status != HttpStatusCode.valueOf(401), (req, resp) -> {
                    String errorMessage = new String(resp.getBody().readAllBytes());
                    log.error(errorMessage);
                    if (resp.getStatusCode().value() == 403) {
                        log.error("Доступ запрещен. Возможно, нужно обновить токен.");
                    }
                    throw new RuntimeException("Ошибка авторизации: " + resp.getStatusCode());
                })
                .toEntity(new ParameterizedTypeReference<List<UserDTO>>() {});
    }

    public void deleteServer(UUID serverId, String accessToken){
        restClient.delete()
                .uri("/api/servers/" + serverId)
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .onStatus(status -> status.isError() && status != HttpStatusCode.valueOf(401), (req, resp) -> {
                    String errorMessage = new String(resp.getBody().readAllBytes());
                    if(errorMessage.equals("Access denied")){
                        throw new AccessException("Access denied");
                    }
                    throw new RuntimeException(resp.getStatusCode().toString());
                })
                .toBodilessEntity();
    }

    public String getInviteLink(UUID serverId, String accessToken){
        return restClient.get()
                .uri(inviteServerBaseUrl + "link?id=" + serverId)
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .onStatus(status -> status.isError() && status != HttpStatusCode.valueOf(401), (req, resp) -> {
                    String errorMessage = new String(resp.getBody().readAllBytes());
                    if(errorMessage.equals("Access denied")){
                        throw new AccessException("Access denied");
                    }
                    throw new RuntimeException(resp.getStatusCode().toString());
                })
                .body(String.class);
    }

    public String enterToServer(String link, String accessToken){
        return restClient.post()
                .uri(inviteServerBaseUrl + "link")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(link)
                .retrieve()
                .onStatus(status -> status.isError() && status != HttpStatusCode.valueOf(401), (req, resp) -> {
                    String errorMessage = new String(resp.getBody().readAllBytes());
                    throw new RuntimeException("Ошибка: " + resp.getStatusCode());
                })
                .body(String.class);
    }

    public void logOutFromServer(String accessToken, UserServerDTO userServerDTO){
        restClient.post()
                .uri(inviteServerBaseUrl + "out")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(userServerDTO)
                .retrieve()
                .onStatus(status -> status.isError() && status != HttpStatusCode.valueOf(401), (req, resp) ->{
                    String errorMessage = new String(resp.getBody().readAllBytes());
                    throw new RuntimeException(resp.getStatusCode().toString());
                })
                .toEntity(ServerDTO.class);
    }
    public void logout(String accessToken, String refreshToken){
        restClient.post()
                .uri("/api/auth/logout")
                .header("Authorization", "Bearer " + accessToken)
                .cookie("refreshToken", refreshToken)
                .retrieve()
                .onStatus(status -> status.isError() && status != HttpStatusCode.valueOf(401), (req, resp) -> {
                    String errorMessage = new String(resp.getBody().readAllBytes());
                    log.error(errorMessage);
                    throw new RuntimeException("Ошибка авторизации: " + resp.getStatusCode());
                })
                .toBodilessEntity();
    }

    public void status(UserStatus userStatus, String accessToken){
        restClient.post()
                .uri(statusServerBaseUrl + "status")
                .contentType(MediaType.APPLICATION_JSON)
                .body(userStatus)
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .onStatus(status -> status.isError() && status != HttpStatusCode.valueOf(401), (req, resp) ->{
                    String errorMessage = new String(resp.getBody().readAllBytes());
                    log.error(errorMessage);
                    throw new RuntimeException("Ошибка авторизации: " + resp.getStatusCode());
                })
                .toBodilessEntity();
    }

    public void logOutFromServerStatus(UUID id, int flag, String accessToken){
        restClient.delete()
                .uri(statusServerBaseUrl + "server?id=" + id + "&flag=" + flag)
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .onStatus(status -> status.isError() && status != HttpStatusCode.valueOf(401), (req, resp) -> {
                    String errorMessage = new String(resp.getBody().readAllBytes());
                    log.error(errorMessage);
                    throw new RuntimeException("Ошибка авторизации: " + resp.getStatusCode());
                })
                .toBodilessEntity();
    }

    public void addServerStatus(UUID id, int flag, String accessToken){
        restClient.post()
                .uri(statusServerBaseUrl + "server?id=" + id + "&flag=" + flag)
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .onStatus(status -> status.isError() && status != HttpStatusCode.valueOf(401), (req, resp) -> {
                    String errorMessage = new String(resp.getBody().readAllBytes());
                    log.error(errorMessage);
                    throw new RuntimeException("Ошибка авторизации: " + resp.getStatusCode());
                })
                .toBodilessEntity();
    }

    public UserVoiceDTO enterOnVoiceServer(UserVoiceDTO userVoiceDTO ,String accessToken){
        return restClient.post()
                .uri(voiceServerBaseUrl + "enter")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(userVoiceDTO)
                .retrieve()
                .onStatus(status -> status.isError() && status != HttpStatusCode.valueOf(401), (req, resp) -> {
                    String errorMessage = new String(resp.getBody().readAllBytes());
                    log.error(errorMessage);
                    throw new RuntimeException("Ошибка : " + resp.getStatusCode());
                })
                .toEntity(UserVoiceDTO.class).getBody();
    }

    public void exitFromVoiceServer(UserVoiceDTO userVoiceDTO, String accessToken) {

        restClient.post()
                .uri(voiceServerBaseUrl + "exit")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(userVoiceDTO)
                .retrieve()
                .onStatus(status -> status.isError() && status != HttpStatusCode.valueOf(401), (req, resp) -> {
                    String errorMessage = new String(resp.getBody().readAllBytes());
                    log.error(errorMessage);
                    throw new RuntimeException("Ошибка : " + resp.getStatusCode());
                })
                .toBodilessEntity();

    }
}

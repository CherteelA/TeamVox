package com.teamvox.teamvoxclient.controller;

import com.teamvox.teamvoxclient.DTO.*;
import com.teamvox.teamvoxclient.Entity.User;
import com.teamvox.teamvoxclient.events.ChangeScene;
import com.teamvox.teamvoxclient.events.UserStatusEvent;
import com.teamvox.teamvoxclient.exceptions.AccessException;
import com.teamvox.teamvoxclient.exceptions.EmailException;
import com.teamvox.teamvoxclient.exceptions.PasswordException;
import com.teamvox.teamvoxclient.service.ClientService;
import com.teamvox.teamvoxclient.service.LocalCacheService;
import javafx.application.Platform;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NullMarked;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.messaging.simp.stomp.*;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;

import org.springframework.web.socket.messaging.WebSocketStompClient;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;


import java.lang.reflect.Type;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@Data
public class MyClient {


    public String accessToken;
    private String refreshToken;

    private final AlertWindowController alertWindow;

    private final RestClient restClient;
    private final LocalCacheService localCacheService;

    private final ApplicationEventPublisher eventPublisher;
    private final User user;

    private final ClientService clientService;
    private StompSession webSession;
    private StompSession.Subscription subscription;

    @Value("${app.webSocketUrl}")
    private String webSocketUrl;

    public MyClient(AlertWindowController alertWindow, RestClient restClient, LocalCacheService localCacheService, ApplicationEventPublisher eventPublisher, User user, ClientService clientService) {
        this.alertWindow = alertWindow;
        this.restClient = restClient;
        this.localCacheService = localCacheService;
        this.eventPublisher = eventPublisher;
        this.user = user;

        this.clientService = clientService;
    }


    public boolean login(String email, char[] password, ApplicationContext context) {
        try {

            ResponseEntity<LoginResponse> response = restClient.post()
                    .uri("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new LoginRequest(email, password))
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (request, resp) -> {

                        String errorMessage = new String(resp.getBody().readAllBytes());
                        log.error(errorMessage);
                        if(errorMessage.equals("Invalid password")){
                            throw new PasswordException("Invalid password");
                        }
                        else if(errorMessage.equals("user already online")){
                            throw new AccessException("User already online");
                        }
                        throw new RuntimeException("Ошибка авторизации: " + resp.getStatusCode());
                    })
                    .toEntity(LoginResponse.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return setUser(response, context);
            }


        }
        catch (PasswordException | AccessException e){
            alertWindow.showAlert(e.getMessage(), context, "Warning");
        }
        catch (Exception e) {
            alertWindow.showAlert("Failed to login", context, "Warning");
            System.err.println("Не удалось войти: " + e.getMessage());
        }

        return false;
    }
    private String extractTokenFromCookie(String cookieHeader) {
        if (cookieHeader == null) return null;

        return cookieHeader.split(";")[0]
                .split("=", 2)[1]
                .trim();
    }

    public boolean signUp(NewClientRequest newClientRequest, ApplicationContext context) {
        try {
            // 1. Делаем запрос
            ResponseEntity<LoginResponse> response = restClient.post()
                    .uri("/api/auth/registre")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(newClientRequest)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (request, resp) -> {
                        String errorMessage = new String(resp.getBody().readAllBytes());
                        log.error(errorMessage);
                        if(errorMessage.equals("Email exists")){
                            throw new EmailException("Email exists");
                        }
                        throw new RuntimeException("Ошибка авторизации: " + resp.getStatusCode());
                    })
                    .toEntity(LoginResponse.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return setUser(response, context);
            }
        } catch (EmailException e) {
            alertWindow.showAlert("Email exists", context, "Warning");
        }catch (Exception e){
            alertWindow.showAlert("something's wrong", context, "Warning");
            System.err.println("Не удалось войти: " + e.getMessage());
        }

        return false;
    }


    public boolean refreshData(String refToken){
        try {
        ResponseEntity<UserDTO> response = restClient.post()
                .uri("/api/auth/refresh/me")
                .cookie("refreshToken", refToken)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, resp) -> {
                    String errorMessage = new String(resp.getBody().readAllBytes());
                    log.error(errorMessage);
                    if(errorMessage.equals("user already online")){
                        throw new AccessException("User already online");
                    }
                    throw new RuntimeException("Ошибка авторизации: " + resp.getStatusCode());
                })
                .toEntity(UserDTO.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                user.setUser(response.getBody().getId(), response.getBody().getName(), response.getBody().getEmail(), response.getBody().getAvatar(), (short) 1);
                user.setSelectedHeadphone(localCacheService.getHeadphone());
                user.setSelectedMicrophone(localCacheService.getMicro());
                user.setMicroHotkey(localCacheService.getBindMicro());
                user.setHeadphoneHotkey(localCacheService.getBindHeadphone());
                user.setStatus((short) 1);
                this.accessToken = response.getBody().getToken();
                this.refreshToken = refToken;
                connectWebSocket(response.getBody().getId());
                status(new UserStatus(user.getId(), user.getStatus(), null), null);
                return true;
            }
        } catch (PasswordException | AccessException e){
            accessToken = null;
            refreshToken = null;
            localCacheService.clear();
            user.freeData();
            Platform.runLater(() -> {
                if (getWebSession() != null && getWebSession().isConnected()) {
                    getWebSession().disconnect();
                }
                eventPublisher.publishEvent(new ChangeScene());
            });
        }catch (Exception e){
            System.err.println("Не удалось войти: " + e.getMessage());
        }

        return false;
    }



    private boolean setUser(ResponseEntity<LoginResponse> response, ApplicationContext context){
        LoginResponse body = response.getBody();

        this.accessToken = body.getToken();

        List<String> cookies = response.getHeaders().get(HttpHeaders.SET_COOKIE);
        if (cookies != null && !cookies.isEmpty()) {
            this.refreshToken = extractTokenFromCookie(cookies.get(0));
        }
        connectWebSocket(response.getBody().getId());

        user.setUser(response.getBody().getId(), response.getBody().getUsername(), response.getBody().getEmail(), response.getBody().getAvatar(), (short) 1);

        if(localCacheService.getBindHeadphone() != null){
            user.setHeadphoneHotkey(localCacheService.getBindHeadphone());
        }
        if(localCacheService.getBindMicro() != null){
            user.setMicroHotkey(localCacheService.getBindMicro());
        }
        if(localCacheService.getMicro() != null){
            user.setSelectedMicrophone(localCacheService.getMicro());
        }
        if(localCacheService.getHeadphone() != null){
            user.setSelectedHeadphone(localCacheService.getHeadphone());
        }


        status(new UserStatus(user.getId(), (short) 1, null), context);
        localCacheService.saveToken(this.refreshToken);
        return true;
    }

    public boolean changeEmail(ChangeClientData changeClientData, ApplicationContext context){
        try {

            ResponseEntity<ChangeClientData> response = clientService.changeData(accessToken, changeClientData);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return true;
            }
        } catch (EmailException e) {
            alertWindow.showAlert("Email exists", context, "Warning");
        }catch (HttpClientErrorException.Unauthorized e){
            updateToken(context);
            ResponseEntity<ChangeClientData> response = clientService.changeData(accessToken, changeClientData);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return true;
            }
        }
        catch (Exception e){
            alertWindow.showAlert("something's wrong", context, "Warning");
            System.err.println("Не удалось войти: " + e.getMessage());
        }
        return false;
    }


    public boolean updateToken(ApplicationContext context){
        try {


            ResponseEntity<LoginResponse> response = restClient.post()
                    .uri("/api/auth/refresh")
                    .cookie("refreshToken", refreshToken)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (request, resp) -> {

                        String errorMessage = new String(resp.getBody().readAllBytes());
                        throw new RuntimeException(errorMessage);
                    }).toEntity(LoginResponse.class);

            List<String> cookies = response.getHeaders().get(HttpHeaders.SET_COOKIE);
            if (cookies != null && !cookies.isEmpty()) {
                this.refreshToken = extractTokenFromCookie(cookies.get(0));
                log.info("refresh token is update");
            }

            accessToken = response.getBody().getToken();
            log.info("Token is update");
            return true;
        }
        catch (Exception e){
            accessToken = null;
            refreshToken = null;
            localCacheService.clear();
            user.freeData();
            Platform.runLater(() -> {
                if (getWebSession() != null && getWebSession().isConnected()) {
                    getWebSession().disconnect();
                }
                eventPublisher.publishEvent(new ChangeScene());
                if(context!=null)
                    alertWindow.showAlert("Sign in again", context, "Warning");
            });
            log.error(e.getMessage());
        }
        return false;
    }


    public boolean changeAvatar(ChangeClientData changeClientData, ApplicationContext context){
        try {

            ResponseEntity<ChangeClientData> response = clientService.changeData(accessToken, changeClientData);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return true;
            }
        } catch (EmailException e) {
            alertWindow.showAlert("Email exists", context, "Warning");
        }catch (HttpClientErrorException.Unauthorized e){
            updateToken(context);
            ResponseEntity<ChangeClientData> response = clientService.changeData(accessToken, changeClientData);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return true;
            }
        }
        catch (Exception e){
            alertWindow.showAlert("something's wrong", context, "Warning");
            System.err.println("Не удалось войти: " + e.getMessage());
        }
        return false;
    }


    public boolean createServer(CreateServerDTO createServerDTO, ApplicationContext context){
        try {

            ResponseEntity<CreateServerDTO> response = clientService.createServer(accessToken, createServerDTO);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return true;
            }
        } catch (HttpClientErrorException.Unauthorized e){
            updateToken(context);
            ResponseEntity<CreateServerDTO> response = clientService.createServer(accessToken, createServerDTO);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return true;
            }
        }
        catch (Exception e){
            alertWindow.showAlert("something's wrong", context, "Warning");
            log.info(e.getMessage());
        }
        return false;
    }

    public List<ServerDTO> loadServers(UUID id, ApplicationContext context){
        try {

            ResponseEntity<List<ServerDTO>> response = clientService.loadServers(id, accessToken);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
        }catch (HttpClientErrorException.Unauthorized e){
            updateToken(context);
            return clientService.loadServers(id, accessToken).getBody();
        }
        catch (Exception e){
            alertWindow.showAlert("something's wrong", context, "Warning");
        }
        return List.of();
    }

    public List<UserDTO> loadUsers(UUID id, ApplicationContext context){
        try {

            ResponseEntity<List<UserDTO>> response = clientService.loadUsers(id, accessToken);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
        }catch (HttpClientErrorException.Unauthorized e){
            updateToken(context);
            ResponseEntity<List<UserDTO>> response = clientService.loadUsers(id, accessToken);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
        }
        catch (Exception e){
            alertWindow.showAlert("something's wrong", context, "Warning");
        }
        return List.of();
    }


    public void deleteServer(UUID serverId, ApplicationContext context) {
        try {
            clientService.deleteServer(serverId, accessToken);

        } catch (AccessException e){
            alertWindow.showAlert("Access denied", context, "Warning");
        }catch (HttpClientErrorException.Unauthorized e){
            updateToken(context);
            clientService.deleteServer(serverId, accessToken);
        }
        catch (Exception e) {
            alertWindow.showAlert("something's wrong", context, "Warning");
        }
    }

    public String getInviteLink(UUID serverId, ApplicationContext context) {
        try {
            return clientService.getInviteLink(serverId, accessToken);

        } catch (AccessException e){
            alertWindow.showAlert("Access denied", context, "Warning");
        }catch (HttpClientErrorException.Unauthorized e){
            updateToken(context);
            return clientService.getInviteLink(serverId, accessToken);
        }
        catch (Exception e) {
            log.error(e.getMessage());
            alertWindow.showAlert("something's wrong", context, "Warning");
        }
        return "";
    }

    public void enterToServer(String link, ApplicationContext context) {

        try {
            String response = clientService.enterToServer(link, accessToken);
            alertWindow.showAlert("Success", context, "TeamVox");
            addServerStatus(UUID.fromString(response), 0, context);
        }catch (HttpClientErrorException.Unauthorized e){
            updateToken(context);
            String response = clientService.enterToServer(link, accessToken);
            alertWindow.showAlert("Success", context, "TeamVox");
            addServerStatus(UUID.fromString(response),0, context);
        }
        catch (Exception e) {
            alertWindow.showAlert("Fail", context, "Warning");
            System.out.println(e.getMessage());
        }
    }

    public void logOutFromServer(UserServerDTO userServerDTO, ApplicationContext context){
        try {
            clientService.logOutFromServer(accessToken, userServerDTO);

        }catch (HttpClientErrorException.Unauthorized e){
            updateToken(context);
            clientService.logOutFromServer(accessToken, userServerDTO);
        }
        catch (Exception e) {
            alertWindow.showAlert("something's wrong", context, "Warning");
        }
    }

    public void logout(ApplicationContext context) {
        try {
            clientService.logout(accessToken, refreshToken);
            if(user.getId() != null)
                status(new UserStatus(user.getId(), (short) 0, null), context);
        }
        catch (Exception e) {
            alertWindow.showAlert("Failed to logout", context, "Warning");
            System.err.println("Не удалось войти: " + e.getMessage());
        }

    }

    public void status(UserStatus userStatus, ApplicationContext context) {

        try {
            clientService.status(userStatus, accessToken);
        }catch (HttpClientErrorException.Unauthorized e){
            updateToken(context);
            clientService.status(userStatus, accessToken);
        }
        catch (Exception e) {

            System.err.println("Не удалось войти: " + e.getMessage());
        }

    }



    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    public void connectWebSocket(UUID userId) {



        StandardWebSocketClient webSocketClient = new StandardWebSocketClient();
        WebSocketStompClient stompClient = new WebSocketStompClient(webSocketClient);
        stompClient.setMessageConverter(new MappingJackson2MessageConverter());

        WebSocketHttpHeaders handshakeHeaders = new WebSocketHttpHeaders();
        handshakeHeaders.add("Authorization", "Bearer " + accessToken);

        ThreadPoolTaskScheduler taskScheduler = new ThreadPoolTaskScheduler();
        taskScheduler.initialize();
        stompClient.setTaskScheduler(taskScheduler);


        StompHeaders connectHeaders = new StompHeaders();
        connectHeaders.add("userId", userId.toString());
        connectHeaders.setHeartbeat(new long[]{10000, 10000});



        log.info("Попытка подключения к WS с userId: {}", userId);


        stompClient.connectAsync(
                webSocketUrl,
                handshakeHeaders,
                connectHeaders,
                new StompSessionHandlerAdapter() {
                    @Override
                    public void handleTransportError(StompSession session, Throwable exception) {
                        log.error("ОШИБКА СЕТИ: " + exception.getMessage());


                        if (exception.getMessage() != null && exception.getMessage().contains("401")) {
                            log.warn("WS ошибка авторизации. Пробую обновить токен...");

                            if(updateToken(null)){
                                scheduler.schedule(() -> connectWebSocket(userId), 5, TimeUnit.SECONDS);
                            }
                        }
                    }


                    @Override
                    public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                        log.info("УСПЕХ: Подключено к серверу событий. Сессия: " + session.getSessionId());
                        webSession = session;
                        subscribeToUserTopic(userId);
                    }


                    @Override
                    public void handleException(StompSession session, StompCommand command, StompHeaders headers, byte[] payload, Throwable exception) {
                        log.error("STOMP Error: {}", exception.getMessage());
                        exception.printStackTrace();
                    }
                }
        );
    }


    public void subscribeToStoreUpdates(UUID serverId) {
        subscription = webSession.subscribe("/topic/server." + serverId, new StompFrameHandler() {

            @NullMarked
            @Override
            public Type getPayloadType(StompHeaders headers) {

                return UserStatus.class;
            }

            @NullMarked
            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                UserStatus update = (UserStatus) payload;
                Platform.runLater(() -> {
                    eventPublisher.publishEvent(new UserStatusEvent(update));
                });
            }
        });
    }

    public void subscribeToUserTopic(UUID userId) {
        subscription = webSession.subscribe("/topic/user." + userId, new StompFrameHandler() {

            @NullMarked
            @Override
            public Type getPayloadType(StompHeaders headers) {
                // Говорим клиенту, в какой класс превращать пришедший JSON
                return UserStatus.class;
            }

            @NullMarked
            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                UserStatus update = (UserStatus) payload;
                Platform.runLater(() -> {
                    eventPublisher.publishEvent(new UserStatusEvent(update));
                });
            }
        });
    }

    public void leaveServer(){
        if (subscription != null) {
            subscription.unsubscribe();
            subscription = null;
        }
    }


    public void logOutFromServerStatus(UUID id, int flag, ApplicationContext context) {
            try {
                clientService.logOutFromServerStatus(id, flag, accessToken);
            }catch (HttpClientErrorException.Unauthorized e){
                updateToken(context);
                clientService.logOutFromServerStatus(id, flag, accessToken);
            }
            catch (Exception e) {

                System.err.println("Не удалось войти: " + e.getMessage());
            }
    }
    public void addServerStatus(UUID id, int flag, ApplicationContext context) {
        try {
            clientService.addServerStatus(id, flag,  accessToken);
        }catch (HttpClientErrorException.Unauthorized e){
            updateToken(context);
            clientService.addServerStatus(id, flag, accessToken);
        }

        catch (Exception e) {

            System.err.println("Не удалось войти: " + e.getMessage());
        }
    }

    public UserVoiceDTO enterOnVoiceServer(UUID serverId, ApplicationContext context){
        UserVoiceDTO userVoiceDTO = new UserVoiceDTO();
        userVoiceDTO.setServerId(serverId);
        userVoiceDTO.setUserId(user.getId());
        try{
            return clientService.enterOnVoiceServer(userVoiceDTO, accessToken);
        }
        catch (HttpClientErrorException.Unauthorized e){
            updateToken(context);
            return clientService.enterOnVoiceServer(userVoiceDTO, accessToken);
        }
        catch (Exception e) {
            System.err.println("Не удалось войти: " + e.getMessage());
        }
        return null;
    }

    public void exitFromVoiceServer(ApplicationContext context){
        UserVoiceDTO userVoiceDTO = new UserVoiceDTO();
        userVoiceDTO.setUserId(user.getId());
        try{
            clientService.exitFromVoiceServer(userVoiceDTO, accessToken);
        }
        catch (HttpClientErrorException.Unauthorized e){
            updateToken(context);
            clientService.exitFromVoiceServer(userVoiceDTO, accessToken);
        }
        catch (Exception e) {
            System.err.println("Не удалось войти: " + e.getMessage());
        }
    }


}
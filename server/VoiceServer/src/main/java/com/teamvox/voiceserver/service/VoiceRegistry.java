package com.teamvox.voiceserver.service;

import com.teamvox.voiceserver.DTO.UserVoiceDTO;
import lombok.Getter;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.net.InetSocketAddress;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class VoiceRegistry {

    private final Map<String, UserVoiceDTO> pendingConnections = new ConcurrentHashMap<>();

    private final Map<UUID, Map<InetSocketAddress, UserVoiceDTO>> channels = new ConcurrentHashMap<>();


    private final Map<InetSocketAddress, UUID> addressToChannel = new ConcurrentHashMap<>();
    // Активные сессии (Ключ: IP+Port -> Значение: Данные пользователя)
    @Getter
    private final Map<InetSocketAddress, UserVoiceDTO> activeSessions = new ConcurrentHashMap<>();

    public void registerPending(String secretKey, UserVoiceDTO data) {
        pendingConnections.put(secretKey, data);
    }

    public UserVoiceDTO activateSession(String secretKey, InetSocketAddress address) {
        UserVoiceDTO data = pendingConnections.remove(secretKey);
        if (data != null) {

            channels.computeIfAbsent(data.getServerId(), k -> new ConcurrentHashMap<>())
                    .put(address, data);


            addressToChannel.put(address, data.getServerId());
        }
        return data;
    }

    public void removeSession(UUID userId) {
        // Проходим по всем каналам
        channels.entrySet().removeIf(channelEntry -> {
            Map<InetSocketAddress, UserVoiceDTO> usersInChannel = channelEntry.getValue();

            // Удаляем юзера из этого канала по userId
            usersInChannel.entrySet().removeIf(userEntry -> {
                if (userEntry.getValue().getUserId().equals(userId)) {
                    addressToChannel.remove(userEntry.getKey()); // Удаляем из индексной мапы
                    return true;
                }
                return false;
            });

            return usersInChannel.isEmpty();
        });


        pendingConnections.values().removeIf(dto -> dto.getUserId().equals(userId));
    }

    // Получаем только тех, кто в том же канале
    public Map<InetSocketAddress, UserVoiceDTO> getChannelNeighbors(UUID serverId) {
        return channels.getOrDefault(serverId, Map.of());
    }

    public UUID getChannelByAddress(InetSocketAddress address) {
        return addressToChannel.get(address);
    }


    public UserVoiceDTO getSessionByAddress(InetSocketAddress address) {
        UUID channelId = addressToChannel.get(address);
        if (channelId != null) {
            Map<InetSocketAddress, UserVoiceDTO> channel = channels.get(channelId);
            if (channel != null) {
                return channel.get(address);
            }
        }
        return null;
    }

}
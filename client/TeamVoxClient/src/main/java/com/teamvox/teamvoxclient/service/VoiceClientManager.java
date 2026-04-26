package com.teamvox.teamvoxclient.service;

import com.teamvox.teamvoxclient.Entity.User;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.sound.sampled.*;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;

@Slf4j
@Service
public class VoiceClientManager {
    private DatagramSocket udpSocket;
    private Thread captureThread;
    private Thread receiveThread;
    private ScheduledExecutorService cleanerExecutor;
    private volatile boolean isRunning = false;
    private float volume = 0.0f;

    @Setter
    private float micSensitivity = 1.0f;

    private final User user;

    private final Map<UUID, RemoteParticipant> participants = new ConcurrentHashMap<>();

    private final AudioFormat audioFormat = new AudioFormat(44100.0f, 16, 1, true, false);

    private String currentSpeakerName;
    private TargetDataLine activeMic;

    public VoiceClientManager(LocalCacheService localCacheService, User user) {
        this.user = user;
        double val = localCacheService.getHeadphoneVolume();
        volume = (val <= 0) ? -80.0f : (float) (20 * Math.log10(val / 100.0));

        val = localCacheService.getMicroSensitive();
        micSensitivity = (float) (val / 50.0);
    }


    private static class RemoteParticipant {
        SourceDataLine line;
        long lastSeen;

        RemoteParticipant(SourceDataLine line) {
            this.line = line;
            this.lastSeen = System.currentTimeMillis();
        }
    }

    public synchronized void startVoice(String host, int port, String secretKey, String microName, String speakerName) {
        if (isRunning) {
            stop();
        }

        try {
            this.udpSocket = new DatagramSocket();
            InetAddress address = InetAddress.getByName(host);
            this.currentSpeakerName = speakerName;
            this.isRunning = true;


            byte[] keyBytes = secretKey.getBytes(StandardCharsets.UTF_8);
            udpSocket.send(new DatagramPacket(keyBytes, keyBytes.length, address, port));


            startCaptureThread(address, port, microName);


            startReceiveThread();


            cleanerExecutor = Executors.newSingleThreadScheduledExecutor();
            cleanerExecutor.scheduleAtFixedRate(this::cleanupIdleParticipants, 2, 2, TimeUnit.SECONDS);

            log.info("Голосовая связь запущена. Подключение к {}:{}", host, port);
        } catch (Exception e) {
            log.error("Ошибка при запуске голосового клиента", e);
        }
    }

    public void setVolume(float newVolume) {
        this.volume = newVolume;
        participants.values().forEach(p -> applyVolume(p.line, newVolume));
    }
    private void applyVolume(SourceDataLine line, float volumeValue) {
        try {
            if (line.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl volumeControl = (FloatControl) line.getControl(FloatControl.Type.MASTER_GAIN);
                // Ограничиваем значения, чтобы не выйти за пределы допустимых в Java
                float min = volumeControl.getMinimum();
                float max = volumeControl.getMaximum();
                float target = Math.max(min, Math.min(max, volumeValue));
                volumeControl.setValue(target);
            }
        } catch (Exception e) {
            log.error("Не удалось изменить громкость: {}", e.getMessage());
        }
    }



    private void applyMicGain(byte[] buffer, int bytesRead) {
        if (micSensitivity == 1.0f) return; // Если усиление не нужно, выходим

        for (int i = 0; i < bytesRead; i += 2) {
            // Собираем 2 байта в одно 16-битное число (Short)
            short sample = (short) ((buffer[i + 1] << 8) | (buffer[i] & 0xff));

            // Умножаем на чувствительность
            float adjustedSample = sample * micSensitivity;

            // Ограничиваем (клиппинг), чтобы не выйти за пределы short
            if (adjustedSample > Short.MAX_VALUE) adjustedSample = Short.MAX_VALUE;
            if (adjustedSample < Short.MIN_VALUE) adjustedSample = Short.MIN_VALUE;

            sample = (short) adjustedSample;

            // Разбираем обратно в массив байтов
            buffer[i] = (byte) (sample & 0xff);
            buffer[i + 1] = (byte) ((sample >> 8) & 0xff);
        }
    }

    private void startCaptureThread(InetAddress address, int port, String microName) {
        captureThread = new Thread(() -> {
            try {
                activeMic = openMic(microName);
                activeMic.open(audioFormat);
                activeMic.start();

                byte[] buffer = new byte[1024]; // Небольшой буфер для низкой задержки
                while (isRunning) {
                    int read = activeMic.read(buffer, 0, buffer.length);
                    if (isRunning && read > 0 && user.isMicroIsActive()) {
                        applyMicGain(buffer, read);
                        udpSocket.send(new DatagramPacket(buffer, read, address, port));
                    }
                }
            } catch (Exception e) {
                if (isRunning) log.error("Ошибка микрофона: {}", e.getMessage());
            } finally {
                cleanupMic();
            }
        });
        captureThread.start();
    }

    private void startReceiveThread() {
        receiveThread = new Thread(() -> {
            byte[] buffer = new byte[4096];
            while (isRunning) {
                try {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    udpSocket.receive(packet);

                    if (packet.getLength() < 16) continue;


                    ByteBuffer bb = ByteBuffer.wrap(packet.getData(), 0, 16);
                    UUID senderId = new UUID(bb.getLong(), bb.getLong());


                    int audioLen = packet.getLength() - 16;
                    byte[] audioData = new byte[audioLen];
                    System.arraycopy(packet.getData(), 16, audioData, 0, audioLen);

                    if (user.isHeadphoneIsActive()) {
                        playAudioForUser(senderId, audioData);
                    }
                } catch (Exception e) {
                    if (isRunning) log.debug("UDP receive interrupted or error: {}", e.getMessage());
                }
            }
        });
        receiveThread.start();
    }

    private void playAudioForUser(UUID userId, byte[] audioData) {
        // Если для этого юзера еще нет линии — создаем её.
        // Если есть — берем существующую.
        RemoteParticipant participant = participants.computeIfAbsent(userId, id -> {
            try {
                SourceDataLine line = openSpeakers(currentSpeakerName);
                line.open(audioFormat);
                line.start();

                applyVolume(line, this.volume);

                log.info("Создана аудио-линия для участника {}", id);
                return new RemoteParticipant(line);
            } catch (LineUnavailableException e) {
                log.error("Не удалось открыть динамики для участника {}", id);
                return null;
            }
        });

        if (participant != null) {
            participant.line.write(audioData, 0, audioData.length);
            participant.lastSeen = System.currentTimeMillis();
        }
    }


    private void cleanupIdleParticipants() {
        long now = System.currentTimeMillis();
        participants.entrySet().removeIf(entry -> {
            if (now - entry.getValue().lastSeen > 2000) {
                entry.getValue().line.stop();
                entry.getValue().line.close();
                log.info("Линия участника {} закрыта (таймаут)", entry.getKey());
                return true;
            }
            return false;
        });
    }

    public synchronized void stop() {
        isRunning = false;

        if (udpSocket != null) {
            udpSocket.close();
        }

        if (cleanerExecutor != null) {
            cleanerExecutor.shutdownNow();
        }

        cleanupMic();

        participants.values().forEach(p -> {
            p.line.stop();
            p.line.close();
        });
        participants.clear();

        try {
            if (captureThread != null) captureThread.join(500);
            if (receiveThread != null) receiveThread.join(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        log.info("Голосовая связь остановлена.");
    }

    private synchronized void cleanupMic() {
        TargetDataLine line = this.activeMic;
        if (line != null) {
            try {
                if (line.isOpen()) {
                    line.stop();
                    line.close();
                }
            } catch (Exception e) {
                log.error("Ошибка при закрытии микрофона: {}", e.getMessage());
            } finally {
                this.activeMic = null;
            }
        }
    }

    private TargetDataLine openMic(String name) throws LineUnavailableException {
        Mixer.Info info = getMixerInfoByName(name);
        return (info != null) ? AudioSystem.getTargetDataLine(audioFormat, info)
                : AudioSystem.getTargetDataLine(audioFormat);
    }

    private SourceDataLine openSpeakers(String name) throws LineUnavailableException {
        Mixer.Info info = getMixerInfoByName(name);
        return (info != null) ? AudioSystem.getSourceDataLine(audioFormat, info)
                : AudioSystem.getSourceDataLine(audioFormat);
    }

    private Mixer.Info getMixerInfoByName(String name) {
        if (name == null || name.isEmpty()) return null;
        for (Mixer.Info info : AudioSystem.getMixerInfo()) {
            if (info.getName().equals(name)) return info;
        }
        return null;
    }
}
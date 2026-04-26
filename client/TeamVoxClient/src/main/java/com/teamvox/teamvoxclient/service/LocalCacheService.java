package com.teamvox.teamvoxclient.service;

import com.teamvox.teamvoxclient.Entity.User;
import org.springframework.stereotype.Service;

import java.util.prefs.Preferences;

@Service
public class LocalCacheService {

    private static final String REFRESH_TOKEN = "refresh_token";
    private static final String BIND_MICRO = "bind_micro";
    private static final String BIND_HEADPHONE = "bind_headphone";
    private static final String MICRO = "micro";
    private static final String HEADPHONE = "headphone";

    private static final String HEADPHONE_VOLUME = "headphone_volume";
    private static final String MICRO_SENSITIVE = "micro_sensitive";

    private final Preferences prefs = Preferences.userNodeForPackage(LocalCacheService.class);
    public void saveToken(String refresh) {
        if (refresh != null) {
            prefs.put(REFRESH_TOKEN, refresh);
        }
    }


    public String getRefreshToken() {
        return prefs.get(REFRESH_TOKEN, null);
    }

    public String getBindMicro(){
        return prefs.get(BIND_MICRO, null);
    }

    public String getBindHeadphone(){
        return prefs.get(BIND_HEADPHONE, null);
    }
    public String getMicro(){
        return prefs.get(MICRO, null);
    }
    public String getHeadphone(){
        return prefs.get(HEADPHONE, null);
    }



    public void setBindMicro(User user){
        prefs.put(BIND_MICRO, user.getMicroHotkey());
    }

    public void setBindHeadphone(User user){
        prefs.put(BIND_HEADPHONE, user.getHeadphoneHotkey());
    }

    public void setMicro(User user){
        prefs.put(MICRO, user.getSelectedMicrophone());
    }

    public void setHeadphone(User user){
        prefs.put(HEADPHONE, user.getSelectedHeadphone());
    }


    public void setMicroSensitive(Double sens){
        if (sens != null) {
            prefs.put(MICRO_SENSITIVE, String.valueOf(sens));
        }
    }

    public void setHeadphoneVolume(Double volume){
        if (volume != null) {
            prefs.put(HEADPHONE_VOLUME, String.valueOf(volume));
        }
    }

    public double getMicroSensitive(){
        String value = prefs.get(MICRO_SENSITIVE, null);
        return value != null ? Double.parseDouble(value) : 50.f;
    }

    public double getHeadphoneVolume(){
        String value = prefs.get(HEADPHONE_VOLUME, null);
        return value != null ? Double.parseDouble(value) : 100.f;
    }

    public void clear() {

        prefs.remove(REFRESH_TOKEN);
        prefs.remove(HEADPHONE);
        prefs.remove(MICRO);
        prefs.remove(BIND_HEADPHONE);
        prefs.remove(BIND_MICRO);
        prefs.remove(MICRO_SENSITIVE);
        prefs.remove(HEADPHONE_VOLUME);
    }
}

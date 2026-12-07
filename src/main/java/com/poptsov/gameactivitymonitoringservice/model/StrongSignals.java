package com.poptsov.gameactivitymonitoringservice.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Сущность Strong Signals - GPS координаты сигнала со списком игроков
 */
public class StrongSignals {

    private Long id;
    private String gpsCoordinates;
    private List<String> players;

    public StrongSignals() {
        this.players = new ArrayList<>();
    }

    public StrongSignals(Long id, String gpsCoordinates, List<String> players) {
        this.id = id;
        this.gpsCoordinates = gpsCoordinates;
        this.players = players != null ? players : new ArrayList<>();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getGpsCoordinates() {
        return gpsCoordinates;
    }

    public void setGpsCoordinates(String gpsCoordinates) {
        this.gpsCoordinates = gpsCoordinates;
    }

    public List<String> getPlayers() {
        return players;
    }

    public void setPlayers(List<String> players) {
        this.players = players;
    }

    public void addPlayer(String player) {
        if (this.players == null) {
            this.players = new ArrayList<>();
        }
        this.players.add(player);
    }
}

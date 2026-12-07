package com.poptsov.gameactivitymonitoringservice.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "strong_signals")
public class StrongSignals {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "gps_coordinates", nullable = false, columnDefinition = "TEXT")
    private String gpsCoordinates;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "strong_signals_players", joinColumns = @JoinColumn(name = "signal_id"))
    @Column(name = "player_name", nullable = false)
    private List<String> players = new ArrayList<>();

    protected StrongSignals() {
    }

    public StrongSignals(String gpsCoordinates) {
        this.gpsCoordinates = gpsCoordinates;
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
        this.players.add(player);
    }
}

package com.poptsov.gameactivitymonitoringservice.config;

import com.poptsov.gameactivitymonitoringservice.core.PlayerActivityTracker;
import com.poptsov.gameactivitymonitoringservice.repository.ActivityEventRepository;
import com.poptsov.gameactivitymonitoringservice.service.AnalyticsService;
import com.poptsov.gameactivitymonitoringservice.service.WatchlistService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class MonitorConfig {

    @Bean
    public WatchlistService watchlistService(
            @Value("${watchlist.state-file}") String stateFile
    ) {
        return new WatchlistService(stateFile, Clock.systemUTC());
    }

    @Bean
    public PlayerActivityTracker seTracker(
            @Value("${se.monitor.server-ip}") String ip,
            @Value("${se.monitor.query-port}") int port,
            ActivityEventRepository repository,
            WatchlistService watchlistService
    ) {
        return new PlayerActivityTracker(
                "engineers",
                ip,
                port,
                repository,
                watchlistService
        );
    }

    @Bean
    public PlayerActivityTracker rustTracker(
            @Value("${rust.monitor.server-ip}") String ip,
            @Value("${rust.monitor.query-port}") int port,
            ActivityEventRepository repository,
            WatchlistService watchlistService
    ) {
        return new PlayerActivityTracker(
                "rust",
                ip,
                port,
                repository,
                watchlistService
        );
    }

    @Bean
    public AnalyticsService seAnalyticService(
            ActivityEventRepository repository
    ) {
        return new AnalyticsService(repository, "engineers");
    }

    @Bean
    public AnalyticsService rustAnalyticService(
            ActivityEventRepository repository
    ) {
        return new AnalyticsService(repository, "rust");
    }
}
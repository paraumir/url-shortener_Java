package ru.paraumir.service;

import ru.paraumir.config.AppConfig;
import ru.paraumir.model.ShortLink;
import ru.paraumir.storage.LinkRepository;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ExpirationService implements AutoCloseable {

    private final LinkRepository linkRepository;
    private final int cleanupIntervalSeconds;
    private final Clock clock;

    private ScheduledExecutorService scheduler;

    public ExpirationService(
            LinkRepository linkRepository,
            AppConfig config,
            Clock clock
    ) {
        this.linkRepository = Objects.requireNonNull(linkRepository);
        this.cleanupIntervalSeconds = config.getCleanupIntervalSeconds();
        this.clock = Objects.requireNonNull(clock);
    }

    public int cleanupExpiredLinks() {
        Instant now = clock.instant();

        List<ShortLink> expiredLinks = linkRepository.findAll()
                .stream()
                .filter(link -> link.isExpired(now))
                .toList();

        for (ShortLink link : expiredLinks) {
            linkRepository.deleteByCode(link.getCode());
        }

        return expiredLinks.size();
    }

    public synchronized void start() {
        if (scheduler != null && !scheduler.isShutdown()) {
            return;
        }

        scheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "link-expiration-cleanup");
            thread.setDaemon(true);
            return thread;
        });

        scheduler.scheduleAtFixedRate(
                this::runCleanupSafely,
                cleanupIntervalSeconds,
                cleanupIntervalSeconds,
                TimeUnit.SECONDS
        );
    }

    
    private void runCleanupSafely() {
        try {
            int deletedCount = cleanupExpiredLinks();

            if (deletedCount > 0) {
                System.out.println();
                System.out.println("================================");
                System.out.println("УВЕДОМЛЕНИЕ О ССЫЛКАХ");
                System.out.println("================================");
                System.out.println(
                        "Срок действия истёк у ссылок: " + deletedCount
                );
                System.out.println(
                        "Просроченные ссылки автоматически удалены."
                );
                System.out.println("================================");
                System.out.println();
            }

        } catch (RuntimeException e) {
            System.err.println(
                    "Ошибка автоматической очистки ссылок: " + e.getMessage()
            );
        }
    }


    public synchronized void stop() {
        if (scheduler != null) {
            scheduler.shutdownNow();
            scheduler = null;
        }
    }

    @Override
    public void close() {
        stop();
    }
}
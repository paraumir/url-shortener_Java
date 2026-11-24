package ru.paraumir.service;

import ru.paraumir.config.AppConfig;
import ru.paraumir.exception.AccessDeniedException;
import ru.paraumir.exception.ClickLimitReachedException;
import ru.paraumir.exception.InvalidUrlException;
import ru.paraumir.exception.LinkExpiredException;
import ru.paraumir.exception.LinkNotFoundException;
import ru.paraumir.model.ShortLink;
import ru.paraumir.model.User;
import ru.paraumir.storage.LinkRepository;
import ru.paraumir.util.ShortCodeGenerator;
import ru.paraumir.util.UrlValidator;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class LinkService {

    private static final int MAX_CODE_GENERATION_ATTEMPTS = 1000;

    private final LinkRepository linkRepository;
    private final ShortCodeGenerator codeGenerator;
    private final UrlValidator urlValidator;
    private final AppConfig config;
    private final Clock clock;

    public LinkService(
            LinkRepository linkRepository,
            ShortCodeGenerator codeGenerator,
            UrlValidator urlValidator,
            AppConfig config,
            Clock clock
    ) {
        this.linkRepository = Objects.requireNonNull(linkRepository);
        this.codeGenerator = Objects.requireNonNull(codeGenerator);
        this.urlValidator = Objects.requireNonNull(urlValidator);
        this.config = Objects.requireNonNull(config);
        this.clock = Objects.requireNonNull(clock);
    }

    public ShortLink createLink(String originalUrl, User owner) {
        return createLink(
                originalUrl,
                owner,
                config.getDefaultClickLimit()
        );
    }

    public ShortLink createLink(
            String originalUrl,
            User owner,
            int clickLimit
    ) {
        if (originalUrl == null || !urlValidator.isValid(originalUrl)) {
            throw new InvalidUrlException("Invalid URL: " + originalUrl);
        }

        if (owner == null || owner.getId() == null) {
            throw new IllegalArgumentException("Owner must have an ID");
        }

        if (clickLimit <= 0) {
            throw new IllegalArgumentException(
                    "Click limit must be greater than zero"
            );
        }

        String normalizedUrl = originalUrl.trim();
        String code = generateUniqueCode();

        Instant now = clock.instant();
        Instant expiresAt = now.plusSeconds(
                config.getLinkTtlHours() * 3600L
        );

        ShortLink link = new ShortLink(
                code,
                normalizedUrl,
                owner.getId(),
                now,
                expiresAt,
                clickLimit,
                0
        );

        linkRepository.save(link);

        return link;
    }

    private String generateUniqueCode() {
        for (int attempt = 0;
             attempt < MAX_CODE_GENERATION_ATTEMPTS;
             attempt++) {

            String code = codeGenerator.generate();

            if (!linkRepository.existsByCode(code)) {
                return code;
            }
        }

        throw new IllegalStateException(
                "Could not generate a unique short code"
        );
    }

    public String registerClickAndGetUrl(String code) {
        ShortLink link = findLinkOrThrow(code);

        Instant now = clock.instant();

        if (link.isExpired(now)) {
            linkRepository.deleteByCode(code);
            throw new LinkExpiredException(
                    "Link has expired: " + code
            );
        }

        if (link.isClickLimitReached()) {
            throw new ClickLimitReachedException(
                    "Click limit reached: " + code
            );
        }

        link.setClickCount(link.getClickCount() + 1);
        linkRepository.save(link);

        return link.getOriginalUrl();
    }

    public List<ShortLink> getUserLinks(UUID ownerId) {
        return linkRepository.findByOwnerId(ownerId);
    }

    public void deleteLink(String code, UUID ownerId) {
        ShortLink link = findLinkOrThrow(code);
        checkOwnership(link, ownerId);

        linkRepository.deleteByCode(code);
    }

    public void updateClickLimit(
            String code,
            UUID ownerId,
            int newClickLimit
    ) {
        if (newClickLimit <= 0) {
            throw new IllegalArgumentException(
                    "Click limit must be greater than zero"
            );
        }

        ShortLink link = findLinkOrThrow(code);
        checkOwnership(link, ownerId);

        link.setClickLimit(newClickLimit);
        linkRepository.save(link);
    }

    private ShortLink findLinkOrThrow(String code) {
        return linkRepository.findByCode(code)
                .orElseThrow(() -> new LinkNotFoundException(
                        "Link not found: " + code
                ));
    }

    private void checkOwnership(ShortLink link, UUID ownerId) {
        if (ownerId == null || !link.getOwnerId().equals(ownerId)) {
            throw new AccessDeniedException(
                    "You are not allowed to modify this link"
            );
        }
    }
}
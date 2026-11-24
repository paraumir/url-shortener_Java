package ru.paraumir.storage;

import ru.paraumir.model.ShortLink;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LinkRepository {

    void save(ShortLink link);

    Optional<ShortLink> findByCode(String code);

    List<ShortLink> findAll();

    List<ShortLink> findByOwnerId(UUID ownerId);

    boolean existsByCode(String code);

    void deleteByCode(String code);
}
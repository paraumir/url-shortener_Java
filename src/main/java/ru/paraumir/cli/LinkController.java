package ru.paraumir.cli;

import ru.paraumir.exception.AccessDeniedException;
import ru.paraumir.exception.ClickLimitReachedException;
import ru.paraumir.exception.InvalidUrlException;
import ru.paraumir.exception.LinkExpiredException;
import ru.paraumir.exception.LinkNotFoundException;
import ru.paraumir.model.ShortLink;
import ru.paraumir.model.User;
import ru.paraumir.service.BrowserService;
import ru.paraumir.service.LinkService;
import ru.paraumir.service.UserService;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class LinkController {

    private final ConsoleIO console;
    private final LinkService linkService;
    private final BrowserService browserService;
    private final UserService userService;

    private User currentUser;

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
                    .withZone(ZoneId.systemDefault());

    public LinkController(
            ConsoleIO console,
            LinkService linkService,
            BrowserService browserService,
            UserService userService
    ) {
        this.console = console;
        this.linkService = linkService;
        this.browserService = browserService;
        this.userService = userService;
    }

    public void handleChoice(int choice) {
        switch (choice) {
            case 1 -> createLink();
            case 2 -> openLink();
            case 3 -> showMyLinks();
            case 4 -> updateClickLimit();
            case 5 -> deleteLink();
            case 0 -> console.println("Завершение работы...");
            default -> console.println("Неизвестная команда. Попробуйте ещё раз.");
        }
    }

    private User getCurrentUser() {
        if (currentUser == null) {
            currentUser = userService.getCurrentUser();
        }

        return currentUser;
    }

    private void createLink() {
        console.println("\n--- Создание короткой ссылки ---");

        String url = console.readString("Введите исходный URL: ");

        String limitInput = console.readString(
                "Лимит переходов (Enter — значение по умолчанию): "
        );

        try {
            User user = getCurrentUser();

            ShortLink link;

            if (limitInput.isBlank()) {
                link = linkService.createLink(url, user);
            } else {
                int clickLimit = Integer.parseInt(limitInput);

                link = linkService.createLink(
                        url,
                        user,
                        clickLimit
                );
            }

            console.println("\nКороткая ссылка успешно создана!");
            console.println("Код: " + link.getCode());
            console.println("Исходный URL: " + link.getOriginalUrl());
            console.println("Лимит переходов: " + link.getClickLimit());
            console.println(
                    "Действительна до: "
                            + dateFormatter.format(link.getExpiresAt())
            );
            console.println(
                    "Для открытия выберите пункт 2 и введите этот код."
            );

        } catch (InvalidUrlException e) {
            console.println("Ошибка: введён некорректный URL.");
        } catch (IllegalArgumentException e) {
            console.println("Ошибка: лимит должен быть целым положительным числом.");
        } catch (RuntimeException e) {
            console.println("Не удалось создать ссылку: " + e.getMessage());
        }
    }

    private void openLink() {
        console.println("\n--- Открытие короткой ссылки ---");

        String code = console.readString("Введите короткий код: ");

        try {
            String originalUrl =
                    linkService.registerClickAndGetUrl(code);

            console.println("Открывается: " + originalUrl);

            try {
                browserService.openUrl(originalUrl);
            } catch (RuntimeException e) {
                console.println(
                        "Не удалось открыть браузер: " + e.getMessage()
                );
            }

        } catch (LinkNotFoundException
                 | LinkExpiredException
                 | ClickLimitReachedException e) {
            console.println("Ошибка: " + e.getMessage());
        } catch (RuntimeException e) {
            console.println("Не удалось открыть ссылку: " + e.getMessage());
        }
    }

    private void showMyLinks() {
        console.println("\n--- Мои ссылки ---");

        try {
            User user = getCurrentUser();

            List<ShortLink> links =
                    linkService.getUserLinks(user.getId());

            if (links.isEmpty()) {
                console.println("У вас пока нет созданных ссылок.");
                return;
            }

            for (ShortLink link : links) {
                console.printSeparator();

                console.println("Код: " + link.getCode());
                console.println("URL: " + link.getOriginalUrl());

                console.println(
                        "Переходы: "
                                + link.getClickCount()
                                + " / "
                                + link.getClickLimit()
                );

                console.println(
                        "Истекает: "
                                + dateFormatter.format(link.getExpiresAt())
                );

                if (link.isClickLimitReached()) {
                    console.println("Статус: лимит переходов исчерпан");
                } else if (link.isExpired(Instant.now())) {
                    console.println("Статус: срок действия истёк");
                } else {
                    console.println("Статус: активна");
                }
            }

            console.printSeparator();

        } catch (RuntimeException e) {
            console.println("Не удалось получить список ссылок: " + e.getMessage());
        }
    }

    private void updateClickLimit() {
        console.println("\n--- Изменение лимита переходов ---");

        String code = console.readString("Введите короткий код: ");
        int newLimit = console.readInt("Введите новый лимит: ");

        try {
            User user = getCurrentUser();

            linkService.updateClickLimit(
                    code,
                    user.getId(),
                    newLimit
            );

            console.println("Лимит переходов успешно изменён.");

        } catch (AccessDeniedException
                 | LinkNotFoundException e) {
            console.println("Ошибка: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            console.println("Ошибка: лимит должен быть больше нуля.");
        } catch (RuntimeException e) {
            console.println("Не удалось изменить лимит: " + e.getMessage());
        }
    }

    private void deleteLink() {
        console.println("\n--- Удаление ссылки ---");

        String code = console.readString("Введите короткий код: ");

        try {
            User user = getCurrentUser();

            linkService.deleteLink(code, user.getId());

            console.println("Ссылка успешно удалена.");

        } catch (AccessDeniedException
                 | LinkNotFoundException e) {
            console.println("Ошибка: " + e.getMessage());
        } catch (RuntimeException e) {
            console.println("Не удалось удалить ссылку: " + e.getMessage());
        }
    }
}
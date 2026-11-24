package ru.paraumir;

import ru.paraumir.cli.ConsoleIO;
import ru.paraumir.cli.ConsoleMenu;
import ru.paraumir.cli.LinkController;
import ru.paraumir.config.AppConfig;
import ru.paraumir.service.BrowserService;
import ru.paraumir.service.ExpirationService;
import ru.paraumir.service.LinkService;
import ru.paraumir.service.UserService;
import ru.paraumir.storage.JsonLinkRepository;
import ru.paraumir.storage.JsonUserRepository;
import ru.paraumir.storage.LinkRepository;
import ru.paraumir.storage.UserRepository;
import ru.paraumir.util.ShortCodeGenerator;
import ru.paraumir.util.UrlValidator;

import java.time.Clock;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        ExpirationService expirationService = null;

        try {
            AppConfig config = AppConfig.load();

            LinkRepository linkRepository =
                    new JsonLinkRepository(config.getStorageFile());

            UserRepository userRepository =
                    new JsonUserRepository(config.getUserStorageFile());

            UserService userService = new UserService(userRepository);

            LinkService linkService = new LinkService(
                    linkRepository,
                    new ShortCodeGenerator(config.getCodeLength()),
                    new UrlValidator(),
                    config,
                    Clock.systemUTC()
            );

            expirationService = new ExpirationService(
                    linkRepository,
                    config,
                    Clock.systemUTC()
            );

            int deletedLinks = expirationService.cleanupExpiredLinks();

            if (deletedLinks > 0) {
                System.out.println(
                        "Удалено просроченных ссылок: " + deletedLinks
                );
            }

            expirationService.start();

            Scanner scanner = new Scanner(System.in);
            ConsoleIO console = new ConsoleIO(scanner);
            ConsoleMenu menu = new ConsoleMenu(console);

            LinkController controller = new LinkController(
                    console,
                    linkService,
                    new BrowserService(),
                    userService
            );

            console.println("Добро пожаловать в URL Shortener!");

            boolean running = true;

            while (running) {
                menu.show();

                int choice = menu.readChoice();

                if (choice == 0) {
                    running = false;
                } else {
                    controller.handleChoice(choice);
                }
            }

            console.println("До свидания!");

        } catch (RuntimeException e) {
            System.err.println(
                    "Ошибка запуска приложения: " + e.getMessage()
            );
            e.printStackTrace();

        } finally {
            if (expirationService != null) {
                expirationService.stop();
            }
        }
    }
}
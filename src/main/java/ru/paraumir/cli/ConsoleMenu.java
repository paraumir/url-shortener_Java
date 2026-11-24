package ru.paraumir.cli;

public class ConsoleMenu {

    private final ConsoleIO console;

    public ConsoleMenu(ConsoleIO console) {
        this.console = console;
    }

    public void show() {
        console.println("");
        console.println("================================");
        console.println("          URL SHORTENER");
        console.println("================================");
        console.println("1. Создать короткую ссылку");
        console.println("2. Открыть короткую ссылку");
        console.println("3. Мои ссылки");
        console.println("4. Изменить лимит переходов");
        console.println("5. Удалить ссылку");
        console.println("0. Выход");
        console.println("================================");
    }

    public int readChoice() {
        return console.readInt("Выберите действие: ");
    }
}
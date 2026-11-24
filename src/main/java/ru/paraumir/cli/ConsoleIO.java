package ru.paraumir.cli;

import java.util.Scanner;

public class ConsoleIO {

    private final Scanner scanner;

    public ConsoleIO(Scanner scanner) {
        this.scanner = scanner;
    }

    public void print(String message) {
        System.out.print(message);
    }

    public void println(String message) {
        System.out.println(message);
    }

    public String readLine() {
        return scanner.nextLine().trim();
    }

    public String readString(String prompt) {
        print(prompt);
        return readLine();
    }

    public int readInt(String prompt) {
        while (true) {
            print(prompt);

            String input = readLine();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                println("Ошибка: введите целое число.");
            }
        }
    }

    public void printSeparator() {
        println("--------------------------------");
    }
}
package com.team.console;
import java.util.Scanner;
import java.math.BigDecimal;

public class ConsoleInput {
    private final Scanner scanner;

    public ConsoleInput() {
        this.scanner = new Scanner(System.in);
    }
    //reads a line of text from the user
    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    //reads an integer and keeps asking until a valid input is entered
    public int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println(
                        "Invalid input. Please enter a whole number."
                );
            }
        }
    }
    //reads a positive integer
    public int readPositiveInt(String prompt) {
        while (true) {
            int number = readInt(prompt);

            if (number > 0) {
                return number;
            }
            System.out.println(
                    "Please enter a number greater than zero."
            );
        }
    }
    public BigDecimal readBigDecimal(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            try {
                return new BigDecimal(value);
            } catch (NumberFormatException e) {
                System.out.println(
                        "Invalid amount. Example: 100.00"
                );
            }
        }
    }
}

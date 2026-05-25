package za.ac.iie.quickchat;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public final class QuickChatApp {
    private static final Path STORED_MESSAGES_FILE = Path.of("stored_messages.json");

    private QuickChatApp() {
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Login login = new Login();
        List<Message> messages = new ArrayList<>();

        runRegistration(scanner, login);
        String registrationMessage = login.registerUser();
        if (!"User has been registered successfully.".equals(registrationMessage)) {
            System.out.println(registrationMessage);
            return;
        }

        System.out.println(registrationMessage);
        if (!runLogin(scanner, login)) {
            return;
        }

        System.out.println("Welcome to QuickChat.");
        int messageLimit = promptForInt(scanner, "How many messages would you like to enter? ");
        int createdMessages = 0;

        while (true) {
            System.out.println();
            System.out.println("Menu");
            System.out.println("1. Send Messages");
            System.out.println("2. Show recently sent messages");
            System.out.println("3. Quit");

            int choice = promptForInt(scanner, "Choose an option: ");

            if (choice == 1) {
                if (createdMessages >= messageLimit) {
                    System.out.println("You have already entered the maximum number of messages.");
                    continue;
                }

                Message message = createMessage(scanner, createdMessages);
                messages.add(message);
                createdMessages++;

                System.out.println(message.validateMessageLength());
                System.out.println(message.checkRecipientCell());
                System.out.println("Message ID generated: " + message.getMessageId());
                System.out.println("Message hash: " + message.getMessageHash());

                System.out.println("Choose message action:");
                System.out.println("1. Send Message");
                System.out.println("2. Disregard Message");
                System.out.println("3. Store Message");
                int action = promptForInt(scanner, "Select action: ");
                System.out.println(message.sentMessage(action));

                if ("stored".equals(message.getActionStatus())) {
                    try {
                        Message.storeMessage(STORED_MESSAGES_FILE, messages);
                    } catch (IOException exception) {
                        System.out.println("Unable to store message in JSON file: " + exception.getMessage());
                    }
                }

                if ("sent".equals(message.getActionStatus())) {
                    System.out.println(Message.printMessages(List.of(message)));
                }
            } else if (choice == 2) {
                System.out.println("Coming Soon.");
            } else if (choice == 3) {
                System.out.println("Total messages sent: " + Message.returnTotalMessages(messages));
                break;
            } else {
                System.out.println("Invalid menu option.");
            }
        }
    }

    private static void runRegistration(Scanner scanner, Login login) {
        System.out.println("QuickChat Registration");
        System.out.print("Enter first name: ");
        login.setFirstName(scanner.nextLine().trim());

        System.out.print("Enter last name: ");
        login.setLastName(scanner.nextLine().trim());

        System.out.print("Create username: ");
        login.setUsername(scanner.nextLine().trim());
        System.out.println(login.getUsernameValidationMessage());

        System.out.print("Create password: ");
        login.setPassword(scanner.nextLine());
        System.out.println(login.getPasswordValidationMessage());

        System.out.print("Enter South African cell phone number: ");
        login.setCellPhoneNumber(scanner.nextLine().trim());
        System.out.println(login.getCellPhoneValidationMessage());
    }

    private static boolean runLogin(Scanner scanner, Login login) {
        System.out.println();
        System.out.println("Login");
        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        boolean loggedIn = login.loginUser(username, password);
        System.out.println(login.returnLoginStatus());
        return loggedIn;
    }

    private static Message createMessage(Scanner scanner, int messageNumber) {
        System.out.print("Enter recipient number: ");
        String recipient = scanner.nextLine().trim();

        System.out.print("Enter message: ");
        String messageText = scanner.nextLine();

        return new Message(recipient, messageText, messageNumber);
    }

    private static int promptForInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}

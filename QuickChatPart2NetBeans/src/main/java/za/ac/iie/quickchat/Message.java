package za.ac.iie.quickchat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.regex.Pattern;

public class Message {
    private static final int MAX_MESSAGE_LENGTH = 250;
    private static final Pattern INTERNATIONAL_NUMBER = Pattern.compile("^\\+27\\d{9}$");
    private static final Random RANDOM = new Random();

    private final String messageId;
    private final int messageNumber;
    private final String recipient;
    private final String messageText;
    private String messageHash;
    private String actionStatus;

    public Message(String recipient, String messageText, int messageNumber) {
        this(generateMessageId(), recipient, messageText, messageNumber);
    }

    public Message(String messageId, String recipient, String messageText, int messageNumber) {
        this.messageId = messageId;
        this.recipient = recipient;
        this.messageText = messageText;
        this.messageNumber = messageNumber;
        this.messageHash = createMessageHash();
    }

    public static String generateMessageId() {
        long value = Math.abs(RANDOM.nextLong()) % 10_000_000_000L;
        return String.format("%010d", value);
    }

    public boolean checkMessageID() {
        return messageId != null && messageId.length() <= 10;
    }

    public String checkRecipientCell() {
        if (recipient != null && INTERNATIONAL_NUMBER.matcher(recipient).matches()) {
            return "Cell phone number successfully captured.";
        }
        return "Cell phone number is incorrectly formatted or does not contain an international code. "
                + "Please correct the number and try again.";
    }

    public String validateMessageLength() {
        int extraCharacters = getExceededCharacterCount();
        if (extraCharacters <= 0) {
            return "Message ready to send.";
        }
        return "Message exceeds 250 characters by " + extraCharacters + ", please reduce the size.";
    }

    public int getExceededCharacterCount() {
        int length = messageText == null ? 0 : messageText.length();
        return Math.max(0, length - MAX_MESSAGE_LENGTH);
    }

    public String createMessageHash() {
        String firstTwoDigits = messageId.length() >= 2 ? messageId.substring(0, 2) : messageId;
        String[] words = extractWords();
        String firstWord = words.length == 0 ? "" : words[0].toUpperCase(Locale.ROOT);
        String lastWord = words.length == 0 ? "" : words[words.length - 1].toUpperCase(Locale.ROOT);
        messageHash = firstTwoDigits + ":" + messageNumber + ":" + firstWord + lastWord;
        return messageHash;
    }

    public String sentMessage(int actionChoice) {
        if (actionChoice == 1) {
            actionStatus = "sent";
            return "Message successfully sent.";
        }
        if (actionChoice == 2) {
            actionStatus = "discarded";
            return "Press 0 to delete the message.";
        }
        if (actionChoice == 3) {
            actionStatus = "stored";
            return "Message successfully stored.";
        }
        actionStatus = "unknown";
        return "Invalid option selected.";
    }

    public static String printMessages(List<Message> messages) {
        StringBuilder builder = new StringBuilder();
        for (Message message : messages) {
            if (!"sent".equals(message.actionStatus)) {
                continue;
            }

            if (builder.length() > 0) {
                builder.append(System.lineSeparator()).append(System.lineSeparator());
            }

            builder.append("Message ID: ").append(message.messageId).append(System.lineSeparator());
            builder.append("Message Hash: ").append(message.messageHash).append(System.lineSeparator());
            builder.append("Recipient: ").append(message.recipient).append(System.lineSeparator());
            builder.append("Message: ").append(message.messageText);
        }
        return builder.toString();
    }

    public static int returnTotalMessages(List<Message> messages) {
        int total = 0;
        for (Message message : messages) {
            if ("sent".equals(message.actionStatus)) {
                total++;
            }
        }
        return total;
    }

    public static void storeMessage(Path filePath, List<Message> messages) throws IOException {
        List<String> jsonEntries = new ArrayList<>();
        for (Message message : messages) {
            if (!"stored".equals(message.actionStatus)) {
                continue;
            }

            jsonEntries.add(
                    "  {" + System.lineSeparator()
                            + "    \"messageId\": \"" + escapeJson(message.messageId) + "\"," + System.lineSeparator()
                            + "    \"messageHash\": \"" + escapeJson(message.messageHash) + "\"," + System.lineSeparator()
                            + "    \"recipient\": \"" + escapeJson(message.recipient) + "\"," + System.lineSeparator()
                            + "    \"message\": \"" + escapeJson(message.messageText) + "\"" + System.lineSeparator()
                            + "  }"
            );
        }

        String json = "[" + System.lineSeparator()
                + String.join("," + System.lineSeparator(), jsonEntries)
                + System.lineSeparator() + "]";

        Files.writeString(
                filePath,
                json,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE
        );
    }

    public String getMessageId() {
        return messageId;
    }

    public String getMessageHash() {
        return messageHash;
    }

    public String getRecipient() {
        return recipient;
    }

    public String getMessageText() {
        return messageText;
    }

    public int getMessageNumber() {
        return messageNumber;
    }

    public String getActionStatus() {
        return actionStatus;
    }

    private String[] extractWords() {
        if (messageText == null) {
            return new String[0];
        }

        String normalized = messageText.replaceAll("[^A-Za-z0-9 ]", " ").trim();
        if (normalized.isEmpty()) {
            return new String[0];
        }

        return normalized.split("\\s+");
    }

    private static String escapeJson(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"");
    }
}

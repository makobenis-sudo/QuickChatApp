package za.ac.iie.quickchat;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MessageTest {

    @Test
    void messageUnder250CharactersIsReadyToSend() {
        Message message = new Message("0023456789", "+27718693002", "Hi Mike, can you join us for dinner tonight?", 0);
        assertEquals("Message ready to send.", message.validateMessageLength());
    }

    @Test
    void messageOver250CharactersReturnsOverflowAmount() {
        String longMessage = "a".repeat(255);
        Message message = new Message("0023456789", "+27718693002", longMessage, 0);
        assertEquals("Message exceeds 250 characters by 5, please reduce the size.", message.validateMessageLength());
    }

    @Test
    void recipientNumberCorrectlyFormattedReturnsSuccessMessage() {
        Message message = new Message("0023456789", "+27718693002", "Hi Mike, can you join us for dinner tonight?", 0);
        assertEquals("Cell phone number successfully captured.", message.checkRecipientCell());
    }

    @Test
    void recipientNumberIncorrectlyFormattedReturnsFailureMessage() {
        Message message = new Message("0023456789", "08575975889", "Hi Keegan, did you receive the payment?", 1);
        assertEquals(
                "Cell phone number is incorrectly formatted or does not contain an international code. "
                        + "Please correct the number and try again.",
                message.checkRecipientCell()
        );
    }

    @Test
    void messageHashMatchesExpectedFormatForTestCaseOne() {
        Message message = new Message("0023456789", "+27718693002", "Hi Mike, can you join us for dinner tonight?", 0);
        assertEquals("00:0:HITONIGHT", message.createMessageHash());
    }

    @Test
    void messageIdIsCreatedAndLimitedToTenCharacters() {
        Message message = new Message("0023456789", "+27718693002", "Hi Mike, can you join us for dinner tonight?", 0);
        assertTrue(message.checkMessageID());
        assertEquals(10, message.getMessageId().length());
    }

    @Test
    void sentMessageOptionReturnsExpectedResponse() {
        Message message = new Message("0023456789", "+27718693002", "Hi Mike, can you join us for dinner tonight?", 0);
        assertEquals("Message successfully sent.", message.sentMessage(1));
    }

    @Test
    void disregardMessageOptionReturnsExpectedResponse() {
        Message message = new Message("0023456789", "08575975889", "Hi Keegan, did you receive the payment?", 1);
        assertEquals("Press 0 to delete the message.", message.sentMessage(2));
    }

    @Test
    void storeMessageOptionReturnsExpectedResponse() {
        Message message = new Message("0023456789", "+27718693002", "See you tomorrow.", 2);
        assertEquals("Message successfully stored.", message.sentMessage(3));
    }

    @Test
    void totalMessagesReturnsOnlySentMessages() {
        Message sent = new Message("0023456789", "+27718693002", "Hi Mike, can you join us for dinner tonight?", 0);
        Message discarded = new Message("1123456789", "08575975889", "Hi Keegan, did you receive the payment?", 1);
        sent.sentMessage(1);
        discarded.sentMessage(2);

        assertEquals(1, Message.returnTotalMessages(List.of(sent, discarded)));
    }

    @Test
    void printMessagesReturnsSentMessageDetails() {
        Message sent = new Message("0023456789", "+27718693002", "Hi Mike, can you join us for dinner tonight?", 0);
        sent.sentMessage(1);

        String expected = String.join(System.lineSeparator(),
                "Message ID: 0023456789",
                "Message Hash: 00:0:HITONIGHT",
                "Recipient: +27718693002",
                "Message: Hi Mike, can you join us for dinner tonight?");

        assertEquals(expected, Message.printMessages(List.of(sent)));
    }

    @Test
    void storeMessageWritesJsonFile() throws IOException {
        Message stored = new Message("0023456789", "+27718693002", "See you tomorrow.", 0);
        stored.sentMessage(3);
        Path tempFile = Files.createTempFile("quickchat-messages", ".json");

        Message.storeMessage(tempFile, List.of(stored));

        String json = Files.readString(tempFile);
        assertTrue(json.contains("\"messageId\": \"0023456789\""));
        assertTrue(json.contains("\"recipient\": \"+27718693002\""));
        Files.deleteIfExists(tempFile);
    }
}

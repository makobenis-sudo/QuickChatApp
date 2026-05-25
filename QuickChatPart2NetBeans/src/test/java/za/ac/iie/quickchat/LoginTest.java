package za.ac.iie.quickchat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginTest {

    @Test
    void usernameCorrectlyFormattedReturnsExpectedMessage() {
        Login login = new Login("Kyle", "Smith", "kyl_1", "Ch&&sec@ke99!", "+27838968976");
        assertEquals("Username successfully captured.", login.getUsernameValidationMessage());
    }

    @Test
    void usernameIncorrectlyFormattedReturnsExpectedMessage() {
        Login login = new Login("Kyle", "Smith", "kyle!!!!!!", "Ch&&sec@ke99!", "+27838968976");
        assertEquals(
                "Username is not correctly formatted; please ensure that your username contains an underscore "
                        + "and is no more than five characters in length.",
                login.getUsernameValidationMessage()
        );
    }

    @Test
    void successfulLoginReturnsTrue() {
        Login login = new Login("Kyle", "Smith", "kyl_1", "Ch&&sec@ke99!", "+27838968976");
        login.registerUser();
        assertTrue(login.loginUser("kyl_1", "Ch&&sec@ke99!"));
    }

    @Test
    void failedLoginReturnsFalse() {
        Login login = new Login("Kyle", "Smith", "kyl_1", "Ch&&sec@ke99!", "+27838968976");
        login.registerUser();
        assertFalse(login.loginUser("kyl_1", "wrongPassword1!"));
    }
}

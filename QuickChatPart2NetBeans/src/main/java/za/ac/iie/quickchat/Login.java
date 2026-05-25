package za.ac.iie.quickchat;

import java.util.Objects;
import java.util.regex.Pattern;

public class Login {
    private static final String USERNAME_SUCCESS = "Username successfully captured.";
    private static final String USERNAME_FAILURE =
            "Username is not correctly formatted; please ensure that your username contains an underscore "
                    + "and is no more than five characters in length.";
    private static final String PASSWORD_SUCCESS = "Password successfully captured.";
    private static final String PASSWORD_FAILURE =
            "Password is not correctly formatted; please ensure that the password contains at least eight "
                    + "characters, a capital letter, a number, and a special character.";
    private static final String CELL_SUCCESS = "Cell number successfully captured.";
    private static final String CELL_FAILURE =
            "Cell number is incorrectly formatted or does not contain an international code; please correct "
                    + "the number and try again.";
    private static final String REGISTRATION_SUCCESS = "User has been registered successfully.";
    private static final String LOGIN_FAILURE = "Username or password incorrect, please try again.";

    private String firstName;
    private String lastName;
    private String username;
    private String password;
    private String cellPhoneNumber;
    private boolean registered;
    private boolean lastLoginSuccessful;

    public Login() {
    }

    public Login(String firstName, String lastName, String username, String password, String cellPhoneNumber) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.password = password;
        this.cellPhoneNumber = cellPhoneNumber;
    }

    public boolean checkUserName() {
        return username != null && username.contains("_") && username.length() <= 5;
    }

    public boolean checkPasswordComplexity() {
        return password != null
                && password.matches("^(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}$");
    }

    public boolean checkCellPhoneNumber() {
        return cellPhoneNumber != null && Pattern.matches("^\\+27\\d{9}$", cellPhoneNumber);
    }

    public String getUsernameValidationMessage() {
        return checkUserName() ? USERNAME_SUCCESS : USERNAME_FAILURE;
    }

    public String getPasswordValidationMessage() {
        return checkPasswordComplexity() ? PASSWORD_SUCCESS : PASSWORD_FAILURE;
    }

    public String getCellPhoneValidationMessage() {
        return checkCellPhoneNumber() ? CELL_SUCCESS : CELL_FAILURE;
    }

    public String registerUser() {
        if (!checkUserName()) {
            registered = false;
            return USERNAME_FAILURE;
        }

        if (!checkPasswordComplexity()) {
            registered = false;
            return PASSWORD_FAILURE;
        }

        if (!checkCellPhoneNumber()) {
            registered = false;
            return CELL_FAILURE;
        }

        registered = true;
        return REGISTRATION_SUCCESS;
    }

    public boolean loginUser(String enteredUsername, String enteredPassword) {
        lastLoginSuccessful = registered
                && Objects.equals(username, enteredUsername)
                && Objects.equals(password, enteredPassword);
        return lastLoginSuccessful;
    }

    public String returnLoginStatus() {
        if (lastLoginSuccessful) {
            return "Welcome " + firstName + ", " + lastName + " it is great to see you.";
        }
        return LOGIN_FAILURE;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setCellPhoneNumber(String cellPhoneNumber) {
        this.cellPhoneNumber = cellPhoneNumber;
    }
}

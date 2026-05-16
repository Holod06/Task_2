package user;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import client.UserClient;
import data.UserGenerator;
import model.User;

import static org.hamcrest.Matchers.*;

@Epic("Пользователи")
@Feature("Логин пользователя")
public class LoginUserTest {

    private final UserClient userClient = new UserClient();
    private User user;
    private String accessToken;

    @BeforeEach
    public void setUp() {
        user = UserGenerator.randomUser();
        ValidatableResponse response = registerUser(user);
        accessToken = response.extract().path("accessToken");
    }

    @AfterEach
    public void tearDown() {
        if (accessToken != null) {
            userClient.delete(accessToken);
        }
    }

    @Test
    @Description("Логин под существующим пользователем — успешный вход")
    public void loginExistingUserReturns200() {
        ValidatableResponse response = loginUser(user);

        checkStatusCode(response, 200);
        checkSuccessTrue(response);
        checkTokenPresent(response);
    }

    @Test
    @Description("Логин с неверным email — ошибка 401")
    public void loginWithWrongEmailReturns401() {
        User wrongUser = new User("wrong_email@no.ru", user.getPassword(), null);

        ValidatableResponse response = loginUser(wrongUser);

        checkStatusCode(response, 401);
        checkSuccessFalse(response);
        checkErrorMessage(response, "email or password are incorrect");
    }

    @Test
    @Description("Логин с неверным паролем — ошибка 401")
    public void loginWithWrongPasswordReturns401() {
        User wrongUser = new User(user.getEmail(), "wrongPassword999", null);

        ValidatableResponse response = loginUser(wrongUser);

        checkStatusCode(response, 401);
        checkSuccessFalse(response);
        checkErrorMessage(response, "email or password are incorrect");
    }

    // ---- Steps ----

    @Step("Зарегистрировать пользователя для теста")
    private ValidatableResponse registerUser(User user) {
        return userClient.create(user);
    }

    @Step("Отправить запрос на логин пользователя")
    private ValidatableResponse loginUser(User user) {
        return userClient.login(user);
    }

    @Step("Проверить статус код: {expectedCode}")
    private void checkStatusCode(ValidatableResponse response, int expectedCode) {
        response.statusCode(expectedCode);
    }

    @Step("Проверить success: true в теле ответа")
    private void checkSuccessTrue(ValidatableResponse response) {
        response.body("success", equalTo(true));
    }

    @Step("Проверить success: false в теле ответа")
    private void checkSuccessFalse(ValidatableResponse response) {
        response.body("success", equalTo(false));
    }

    @Step("Проверить наличие accessToken в ответе")
    private void checkTokenPresent(ValidatableResponse response) {
        response.body("accessToken", notNullValue());
    }

    @Step("Проверить сообщение об ошибке: {message}")
    private void checkErrorMessage(ValidatableResponse response, String message) {
        response.body("message", equalTo(message));
    }
}

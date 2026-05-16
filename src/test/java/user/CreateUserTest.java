package user;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import client.UserClient;
import data.UserGenerator;
import model.User;

import static org.hamcrest.Matchers.*;

@Epic("Пользователи")
@Feature("Создание пользователя")
public class CreateUserTest {

    private final UserClient userClient = new UserClient();
    private String accessToken;
    private String refreshToken;

    @AfterEach
    public void tearDown() {
        if (accessToken != null) {
            userClient.delete(accessToken);
        }
    }

    @Test
    @Description("Создание уникального пользователя — успешная регистрация")
    public void createUniqueUserReturns200() {
        User user = UserGenerator.randomUser();

        ValidatableResponse response = createUser(user);

        checkStatusCode(response, 200);
        checkSuccessTrue(response);
        checkTokenPresent(response);

        accessToken = extractAccessToken(response);
    }

    @Test
    @Description("Создание пользователя, который уже зарегистрирован — ошибка 403")
    public void createDuplicateUserReturns403() {
        User user = UserGenerator.randomUser();

        ValidatableResponse firstResponse = createUser(user);
        accessToken = extractAccessToken(firstResponse);

        ValidatableResponse secondResponse = createDuplicateUser(user);

        checkStatusCode(secondResponse, 403);
        checkSuccessFalse(secondResponse);
        checkErrorMessage(secondResponse, "User already exists");
    }

    @Test
    @Description("Создание пользователя без поля email — ошибка 403")
    public void createUserWithoutEmailReturns403() {
        User user = new User(null, "somePassword1", "SomeName");

        ValidatableResponse response = createUser(user);

        checkStatusCode(response, 403);
        checkSuccessFalse(response);
        checkErrorMessage(response, "Email, password and name are required fields");
    }

    @Test
    @Description("Создание пользователя без поля password — ошибка 403")
    public void createUserWithoutPasswordReturns403() {
        User user = new User("no_pass@test.ru", null, "SomeName");

        ValidatableResponse response = createUser(user);

        checkStatusCode(response, 403);
        checkSuccessFalse(response);
        checkErrorMessage(response, "Email, password and name are required fields");
    }

    @Test
    @Description("Создание пользователя без поля name — ошибка 403")
    public void createUserWithoutNameReturns403() {
        User user = new User("no_name@test.ru", "somePassword1", null);

        ValidatableResponse response = createUser(user);

        checkStatusCode(response, 403);
        checkSuccessFalse(response);
        checkErrorMessage(response, "Email, password and name are required fields");
    }

    // ---- Steps ----

    @Step("Отправить запрос на создание пользователя")
    private ValidatableResponse createUser(User user) {
        return userClient.create(user);
    }

    @Step("Отправить повторный запрос на создание того же пользователя")
    private ValidatableResponse createDuplicateUser(User user) {
        return userClient.create(user);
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

    @Step("Извлечь accessToken из ответа")
    private String extractAccessToken(ValidatableResponse response) {
        return response.extract().path("accessToken");
    }
}

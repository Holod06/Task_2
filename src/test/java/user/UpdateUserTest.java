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

import java.util.UUID;

import static org.hamcrest.Matchers.*;

@Epic("Пользователи")
@Feature("Изменение данных пользователя")
public class UpdateUserTest {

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

    // ---- С авторизацией ----

    @Test
    @Description("Изменение email авторизованного пользователя — успех")
    public void updateEmailWithAuthReturns200() {
        String newEmail = "updated_" + UUID.randomUUID().toString().substring(0, 6) + "@test.ru";
        User update = new User(newEmail, null, null);

        ValidatableResponse response = updateWithAuth(update, accessToken);

        checkStatusCode(response, 200);
        checkSuccessTrue(response);
        checkFieldValue(response, "user.email", newEmail.toLowerCase());
    }

    @Test
    @Description("Изменение name авторизованного пользователя — успех")
    public void updateNameWithAuthReturns200() {
        String newName = "NewName_" + UUID.randomUUID().toString().substring(0, 6);
        User update = new User(null, null, newName);

        ValidatableResponse response = updateWithAuth(update, accessToken);

        checkStatusCode(response, 200);
        checkSuccessTrue(response);
        checkFieldValue(response, "user.name", newName);
    }

    @Test
    @Description("Изменение password авторизованного пользователя — успех")
    public void updatePasswordWithAuthReturns200() {
        String newPassword = "NewPass_" + UUID.randomUUID().toString().substring(0, 6);
        User update = new User(null, newPassword, null);

        ValidatableResponse response = updateWithAuth(update, accessToken);

        checkStatusCode(response, 200);
        checkSuccessTrue(response);
    }

    // ---- Без авторизации ----

    @Test
    @Description("Изменение email без авторизации — ошибка 401")
    public void updateEmailWithoutAuthReturns401() {
        String newEmail = "unauth_" + UUID.randomUUID().toString().substring(0, 6) + "@test.ru";
        User update = new User(newEmail, null, null);

        ValidatableResponse response = updateWithoutAuth(update);

        checkStatusCode(response, 401);
        checkSuccessFalse(response);
        checkErrorMessage(response, "You should be authorised");
    }

    @Test
    @Description("Изменение name без авторизации — ошибка 401")
    public void updateNameWithoutAuthReturns401() {
        User update = new User(null, null, "UnauthorizedName");

        ValidatableResponse response = updateWithoutAuth(update);

        checkStatusCode(response, 401);
        checkSuccessFalse(response);
        checkErrorMessage(response, "You should be authorised");
    }

    @Test
    @Description("Изменение password без авторизации — ошибка 401")
    public void updatePasswordWithoutAuthReturns401() {
        User update = new User(null, "UnauthorizedPass1", null);

        ValidatableResponse response = updateWithoutAuth(update);

        checkStatusCode(response, 401);
        checkSuccessFalse(response);
        checkErrorMessage(response, "You should be authorised");
    }

    // ---- Steps ----

    @Step("Зарегистрировать пользователя для теста")
    private ValidatableResponse registerUser(User user) {
        return userClient.create(user);
    }

    @Step("Обновить данные пользователя с авторизацией")
    private ValidatableResponse updateWithAuth(User update, String token) {
        return userClient.updateWithAuth(update, token);
    }

    @Step("Обновить данные пользователя без авторизации")
    private ValidatableResponse updateWithoutAuth(User update) {
        return userClient.updateWithoutAuth(update);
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

    @Step("Проверить значение поля {field}: {expected}")
    private void checkFieldValue(ValidatableResponse response, String field, String expected) {
        response.body(field, equalTo(expected));
    }

    @Step("Проверить сообщение об ошибке: {message}")
    private void checkErrorMessage(ValidatableResponse response, String message) {
        response.body("message", equalTo(message));
    }
}

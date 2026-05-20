package client;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import model.User;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static client.ApiConfig.*;

public class UserClient extends BaseClient {

    @Step("Создание нового пользователя")
    public ValidatableResponse create(User user) {
        return given()
                .spec(requestSpec())
                .body(user)
                .when()
                .post(REGISTER_PATH)
                .then();
    }

    @Step("Логин пользователя")
    public ValidatableResponse login(User user) {
        return given()
                .spec(requestSpec())
                .body(user)
                .when()
                .post(LOGIN_PATH)
                .then();
    }

    // Клиент только выполняет запрос — проверка statusCode(202) в tearDown теста
    @Step("Удаление пользователя (cleanup)")
    public ValidatableResponse delete(String accessToken) {
        return given()
                .spec(requestSpec())
                .header("Authorization", accessToken)
                .when()
                .delete(USER_PATH)
                .then();
    }

    @Step("Выход из системы (logout)")
    public ValidatableResponse logout(String refreshToken) {
        return given()
                .spec(requestSpec())
                .body(Map.of("token", refreshToken))
                .when()
                .post(LOGOUT_PATH)
                .then();
    }

    @Step("Обновление данных пользователя с авторизацией")
    public ValidatableResponse updateWithAuth(User user, String accessToken) {
        return given()
                .spec(requestSpec())
                .header("Authorization", accessToken)
                .body(user)
                .when()
                .patch(USER_PATH)
                .then();
    }

    @Step("Обновление данных пользователя без авторизации")
    public ValidatableResponse updateWithoutAuth(User user) {
        return given()
                .spec(requestSpec())
                .body(user)
                .when()
                .patch(USER_PATH)
                .then();
    }
}

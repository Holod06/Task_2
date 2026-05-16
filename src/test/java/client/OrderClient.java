package client;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import model.Order;

import static io.restassured.RestAssured.given;
import static client.ApiConfig.*;

public class OrderClient extends client.BaseClient {

    @Step("Создание заказа с авторизацией")
    public ValidatableResponse createWithAuth(Order order, String accessToken) {
        return given()
                .spec(requestSpec())
                .header("Authorization", accessToken)
                .body(order)
                .when()
                .post(ORDERS_PATH)
                .then();
    }

    @Step("Создание заказа без авторизации")
    public ValidatableResponse createWithoutAuth(Order order) {
        return given()
                .spec(requestSpec())
                .body(order)
                .when()
                .post(ORDERS_PATH)
                .then();
    }

    @Step("Получение заказов авторизованного пользователя")
    public ValidatableResponse getOrdersWithAuth(String accessToken) {
        return given()
                .spec(requestSpec())
                .header("Authorization", accessToken)
                .when()
                .get(ORDERS_PATH)
                .then();
    }

    @Step("Получение заказов без авторизации")
    public ValidatableResponse getOrdersWithoutAuth() {
        return given()
                .spec(requestSpec())
                .when()
                .get(ORDERS_PATH)
                .then();
    }

    @Step("Получение списка ингредиентов")
    public ValidatableResponse getIngredients() {
        return given()
                .spec(requestSpec())
                .when()
                .get(INGREDIENTS_PATH)
                .then();
    }
}

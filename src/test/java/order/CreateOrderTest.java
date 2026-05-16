package order;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import client.OrderClient;
import client.UserClient;
import data.UserGenerator;
import model.Order;
import model.User;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;

@Epic("Заказы")
@Feature("Создание заказа")
public class CreateOrderTest {

    private final UserClient userClient   = new UserClient();
    private final OrderClient orderClient = new OrderClient();
    private String accessToken;

    // Реальные хеши ингредиентов из API
    private List<String> validIngredients;

    @BeforeEach
    public void setUp() {
        User user = UserGenerator.randomUser();
        ValidatableResponse reg = registerUser(user);
        accessToken = reg.extract().path("accessToken");

        // Получаем реальные ингредиенты
        ValidatableResponse ingredientsResponse = orderClient.getIngredients();
        String bunId = ingredientsResponse.extract().path("data[0]._id");
        String fillingId = ingredientsResponse.extract().path("data[1]._id");
        validIngredients = List.of(bunId, fillingId);
    }

    @AfterEach
    public void tearDown() {
        if (accessToken != null) {
            userClient.delete(accessToken);
        }
    }

    @Test
    @Description("Создание заказа с авторизацией и ингредиентами — успех")
    public void createOrderWithAuthAndIngredientsReturns200() {
        Order order = new Order(validIngredients);

        ValidatableResponse response = createOrderWithAuth(order, accessToken);

        checkStatusCode(response, 200);
        checkSuccessTrue(response);
        checkOrderNumberPresent(response);
    }

    @Test
    @Description("Создание заказа без авторизации — успех (200)")
    public void createOrderWithoutAuthReturns200() {
        Order order = new Order(validIngredients);

        ValidatableResponse response = createOrderWithoutAuth(order);

        checkStatusCode(response, 200);
        checkSuccessTrue(response);
    }

    @Test
    @Description("Создание заказа без ингредиентов с авторизацией — ошибка 400")
    public void createOrderWithAuthAndNoIngredientsReturns400() {
        Order order = new Order(Collections.emptyList());

        ValidatableResponse response = createOrderWithAuth(order, accessToken);

        checkStatusCode(response, 400);
        checkSuccessFalse(response);
        checkErrorMessage(response, "Ingredient ids must be provided");
    }

    @Test
    @Description("Создание заказа без ингредиентов без авторизации — ошибка 400")
    public void createOrderWithoutAuthAndNoIngredientsReturns400() {
        Order order = new Order(Collections.emptyList());

        ValidatableResponse response = createOrderWithoutAuth(order);

        checkStatusCode(response, 400);
        checkSuccessFalse(response);
        checkErrorMessage(response, "Ingredient ids must be provided");
    }

    @Test
    @Description("Создание заказа с неверным хешем ингредиентов — ошибка 500")
    public void createOrderWithInvalidIngredientHashReturns500() {
        Order order = new Order(List.of("invalidhash000000000000000000001",
                "invalidhash000000000000000000002"));

        ValidatableResponse response = createOrderWithAuth(order, accessToken);

        checkStatusCode(response, 500);
    }

    // ---- Steps ----

    @Step("Зарегистрировать пользователя для теста")
    private ValidatableResponse registerUser(User user) {
        return userClient.create(user);
    }

    @Step("Создать заказ с авторизацией")
    private ValidatableResponse createOrderWithAuth(Order order, String token) {
        return orderClient.createWithAuth(order, token);
    }

    @Step("Создать заказ без авторизации")
    private ValidatableResponse createOrderWithoutAuth(Order order) {
        return orderClient.createWithoutAuth(order);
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

    @Step("Проверить наличие номера заказа в ответе")
    private void checkOrderNumberPresent(ValidatableResponse response) {
        response.body("order.number", notNullValue());
    }

    @Step("Проверить сообщение об ошибке: {message}")
    private void checkErrorMessage(ValidatableResponse response, String message) {
        response.body("message", equalTo(message));
    }
}
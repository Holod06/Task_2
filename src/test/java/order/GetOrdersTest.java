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

import java.util.List;

import static org.hamcrest.Matchers.*;

@Epic("Заказы")
@Feature("Получение заказов пользователя")
public class GetOrdersTest {

    private final UserClient userClient   = new UserClient();
    private final OrderClient orderClient = new OrderClient();
    private String accessToken;

    @BeforeEach
    public void setUp() {
        User user = UserGenerator.randomUser();
        ValidatableResponse reg = registerUser(user);
        accessToken = reg.extract().path("accessToken");

        // Создаём хотя бы один заказ, чтобы список не был пустым
        ValidatableResponse ingredientsResponse = orderClient.getIngredients();
        String bunId     = ingredientsResponse.extract().path("data[0]._id");
        String fillingId = ingredientsResponse.extract().path("data[2]._id");

        Order order = new Order(List.of(bunId, fillingId));
        createOrderWithAuth(order, accessToken);
    }

    @AfterEach
    public void tearDown() {
        if (accessToken != null) {
            userClient.delete(accessToken);
        }
    }

    @Test
    @Description("Получение заказов авторизованного пользователя — успех")
    public void getOrdersAuthorizedUserReturns200() {
        ValidatableResponse response = getOrdersWithAuth(accessToken);

        checkStatusCode(response, 200);
        checkSuccessTrue(response);
        checkOrdersPresent(response);
    }

    @Test
    @Description("Получение заказов неавторизованного пользователя — ошибка 401")
    public void getOrdersUnauthorizedUserReturns401() {
        ValidatableResponse response = getOrdersWithoutAuth();

        checkStatusCode(response, 401);
        checkSuccessFalse(response);
        checkErrorMessage(response, "You should be authorised");
    }

    // ---- Steps ----

    @Step("Зарегистрировать пользователя для теста")
    private ValidatableResponse registerUser(User user) {
        return userClient.create(user);
    }

    @Step("Создать заказ с авторизацией (подготовка данных)")
    private ValidatableResponse createOrderWithAuth(Order order, String token) {
        return orderClient.createWithAuth(order, token);
    }

    @Step("Получить заказы авторизованного пользователя")
    private ValidatableResponse getOrdersWithAuth(String token) {
        return orderClient.getOrdersWithAuth(token);
    }

    @Step("Получить заказы без авторизации")
    private ValidatableResponse getOrdersWithoutAuth() {
        return orderClient.getOrdersWithoutAuth();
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

    @Step("Проверить наличие массива заказов в ответе")
    private void checkOrdersPresent(ValidatableResponse response) {
        response.body("orders", notNullValue());
        response.body("orders", not(empty()));
    }

    @Step("Проверить сообщение об ошибке: {message}")
    private void checkErrorMessage(ValidatableResponse response, String message) {
        response.body("message", equalTo(message));
    }
}

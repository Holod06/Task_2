package order;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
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

    private final UserClient  userClient  = new UserClient();
    private final OrderClient orderClient = new OrderClient();
    private String accessToken;
    private List<String> validIngredients;

    @BeforeEach
    @Step("Создать пользователя и получить реальные ингредиенты")
    public void setUp() {
        User user = UserGenerator.randomUser();
        accessToken = userClient.create(user).extract().path("accessToken");

        String bunId     = orderClient.getIngredients().extract().path("data[0]._id");
        String fillingId = orderClient.getIngredients().extract().path("data[1]._id");
        validIngredients = List.of(bunId, fillingId);
    }

    @AfterEach
    @Step("Удалить тестового пользователя через API")
    public void tearDown() {
        if (accessToken != null) {
            userClient.delete(accessToken)
                    .statusCode(202);
        }
    }

    @Test
    @Description("Создание заказа с авторизацией и ингредиентами — успех")
    public void createOrderWithAuthAndIngredientsReturns200() {
        orderClient.createWithAuth(new Order(validIngredients), accessToken)
                .statusCode(200)
                .body("success", equalTo(true))
                .body("order.number", notNullValue());
    }

    @Test
    @Description("Создание заказа без авторизации — успех (200)")
    public void createOrderWithoutAuthReturns200() {
        orderClient.createWithoutAuth(new Order(validIngredients))
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test
    @Description("Создание заказа без ингредиентов с авторизацией — ошибка 400")
    public void createOrderWithAuthAndNoIngredientsReturns400() {
        orderClient.createWithAuth(new Order(Collections.emptyList()), accessToken)
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @Description("Создание заказа без ингредиентов без авторизации — ошибка 400")
    public void createOrderWithoutAuthAndNoIngredientsReturns400() {
        orderClient.createWithoutAuth(new Order(Collections.emptyList()))
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @Description("Создание заказа с неверным хешем ингредиентов — ошибка 500")
    public void createOrderWithInvalidIngredientHashReturns500() {
        orderClient.createWithAuth(
                        new Order(List.of("invalidhash000000000000000000001",
                                "invalidhash000000000000000000002")),
                        accessToken)
                .statusCode(500);
    }
}

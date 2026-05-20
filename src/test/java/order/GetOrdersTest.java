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

import java.util.List;

import static org.hamcrest.Matchers.*;

@Epic("Заказы")
@Feature("Получение заказов пользователя")
public class GetOrdersTest {

    private final UserClient  userClient  = new UserClient();
    private final OrderClient orderClient = new OrderClient();
    private String accessToken;

    @BeforeEach
    @Step("Создать пользователя и оформить заказ")
    public void setUp() {
        User user = UserGenerator.randomUser();
        accessToken = userClient.create(user).extract().path("accessToken");

        String bunId     = orderClient.getIngredients().extract().path("data[0]._id");
        String fillingId = orderClient.getIngredients().extract().path("data[2]._id");
        orderClient.createWithAuth(new Order(List.of(bunId, fillingId)), accessToken);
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
    @Description("Получение заказов авторизованного пользователя — успех")
    public void getOrdersAuthorizedUserReturns200() {
        orderClient.getOrdersWithAuth(accessToken)
                .statusCode(200)
                .body("success", equalTo(true))
                .body("orders", notNullValue())
                .body("orders", not(empty()));
    }

    @Test
    @Description("Получение заказов неавторизованного пользователя — ошибка 401")
    public void getOrdersUnauthorizedUserReturns401() {
        orderClient.getOrdersWithoutAuth()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }
}

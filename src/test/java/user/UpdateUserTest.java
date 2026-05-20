package user;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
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
    @Step("Создать тестового пользователя через API")
    public void setUp() {
        user = UserGenerator.randomUser();
        accessToken = userClient.create(user).extract().path("accessToken");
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
    @Description("Изменение email авторизованного пользователя — успех")
    public void updateEmailWithAuthReturns200() {
        String newEmail = "updated_" + UUID.randomUUID().toString().substring(0, 6) + "@test.ru";

        userClient.updateWithAuth(new User(newEmail, null, null), accessToken)
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(newEmail.toLowerCase()));
    }

    @Test
    @Description("Изменение name авторизованного пользователя — успех")
    public void updateNameWithAuthReturns200() {
        String newName = "NewName_" + UUID.randomUUID().toString().substring(0, 6);

        userClient.updateWithAuth(new User(null, null, newName), accessToken)
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.name", equalTo(newName));
    }

    @Test
    @Description("Изменение password авторизованного пользователя — успех")
    public void updatePasswordWithAuthReturns200() {
        String newPassword = "NewPass_" + UUID.randomUUID().toString().substring(0, 6);

        userClient.updateWithAuth(new User(null, newPassword, null), accessToken)
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test
    @Description("Изменение email без авторизации — ошибка 401")
    public void updateEmailWithoutAuthReturns401() {
        String newEmail = "unauth_" + UUID.randomUUID().toString().substring(0, 6) + "@test.ru";

        userClient.updateWithoutAuth(new User(newEmail, null, null))
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }

    @Test
    @Description("Изменение name без авторизации — ошибка 401")
    public void updateNameWithoutAuthReturns401() {
        userClient.updateWithoutAuth(new User(null, null, "UnauthorizedName"))
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }

    @Test
    @Description("Изменение password без авторизации — ошибка 401")
    public void updatePasswordWithoutAuthReturns401() {
        userClient.updateWithoutAuth(new User(null, "UnauthorizedPass1", null))
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }
}

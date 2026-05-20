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

import static org.hamcrest.Matchers.*;

@Epic("Пользователи")
@Feature("Логин пользователя")
public class LoginUserTest {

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
    @Description("Логин под существующим пользователем — успешный вход")
    public void loginExistingUserReturns200() {
        userClient.login(user)
                .statusCode(200)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue());
    }

    @Test
    @Description("Логин с неверным email — ошибка 401")
    public void loginWithWrongEmailReturns401() {
        userClient.login(new User("wrong_email@no.ru", user.getPassword(), null))
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }

    @Test
    @Description("Логин с неверным паролем — ошибка 401")
    public void loginWithWrongPasswordReturns401() {
        userClient.login(new User(user.getEmail(), "wrongPassword999", null))
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }
}

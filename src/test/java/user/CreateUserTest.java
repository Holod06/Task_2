package user;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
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

    @AfterEach
    @Step("Удалить тестового пользователя через API")
    public void tearDown() {
        if (accessToken != null) {
            userClient.delete(accessToken)
                    .statusCode(202);
        }
    }

    @Test
    @Description("Создание уникального пользователя — успешная регистрация")
    public void createUniqueUserReturns200() {
        User user = UserGenerator.randomUser();

        accessToken = userClient.create(user)
                .statusCode(200)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue())
                .extract().path("accessToken");
    }

    @Test
    @Description("Создание пользователя, который уже зарегистрирован — ошибка 403")
    public void createDuplicateUserReturns403() {
        User user = UserGenerator.randomUser();
        accessToken = userClient.create(user).extract().path("accessToken");

        userClient.create(user)
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"));
    }

    @Test
    @Description("Создание пользователя без поля email — ошибка 403")
    public void createUserWithoutEmailReturns403() {
        userClient.create(new User(null, "somePassword1", "SomeName"))
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @Description("Создание пользователя без поля password — ошибка 403")
    public void createUserWithoutPasswordReturns403() {
        userClient.create(new User("no_pass@test.ru", null, "SomeName"))
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @Description("Создание пользователя без поля name — ошибка 403")
    public void createUserWithoutNameReturns403() {
        userClient.create(new User("no_name@test.ru", "somePassword1", null))
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }
}

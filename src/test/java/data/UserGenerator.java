package data;

import model.User;
import java.util.UUID;

public class UserGenerator {

    public static User randomUser() {
        String uid = UUID.randomUUID().toString().substring(0, 8);
        return new User(
                "test_" + uid + "@stellartest.ru",
                "Password_" + uid,
                "User_" + uid
        );
    }
}

import methods.RequestSpec;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import com.github.javafaker.Faker;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import models.User;
import methods.UserRequests;

import static org.hamcrest.Matchers.equalTo;


public class CreateUserTest {

    private User user;
    private UserRequests userRequests;
    private String accessToken;
    private Faker faker;

    @Before
    public void setUp() {
        RestAssured.requestSpecification = RequestSpec.requestSpecification();
        userRequests = new UserRequests();
        faker = new Faker();
    }

    @Test
    @DisplayName("Создание уникального пользователя")
    public void createUniqueUser() {

        user = new User(
                faker.internet().emailAddress(),
                faker.internet().password(6, 10),
                faker.name().firstName()
        );

        Response responseCreate = userRequests.createUser(user);

        responseCreate.then()
                .log().all()
                .statusCode(200)
                .body("success", equalTo(true));

        accessToken = responseCreate.jsonPath()
                .getString("accessToken");
    }

    @After
    public void deleteUser() {
        if (accessToken != null && !accessToken.isEmpty()) {
            userRequests.deleteUser(accessToken);
        }
    }
}
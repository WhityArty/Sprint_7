package tests;

import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import models.Courier;
import models.CourierCredentials;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.fail;

public class CourierLoginTest extends BaseTest {

    private Courier courier;
    private int courierId;

    @Before
    @Step("Подготовка тестовых данных - создание курьера")
    public void setUp() {
        // Создаем курьера для тестов логина
        courier = new Courier("loginTest_" + System.currentTimeMillis(),
                "password123", "Login Test Courier");
        createCourier(courier);

        // Получаем ID для удаления
        CourierCredentials creds = new CourierCredentials(courier.getLogin(), courier.getPassword());
        Response loginResponse = loginCourier(creds);

        if (loginResponse.getStatusCode() == 200) {
            courierId = loginResponse.jsonPath().getInt("id");
        }
    }

    @After
    @Step("Очистка тестовых данных - удаление курьера")
    public void tearDown() {
        if (courierId != 0) {
            deleteCourier(courierId);
        }
    }

    @Test
    @DisplayName("Курьер может авторизоваться")
    public void canLoginCourier() {
        CourierCredentials credentials = new CourierCredentials(courier.getLogin(), courier.getPassword());
        Response response = loginCourier(credentials);
        response.then()
                .statusCode(200)
                .body("id", notNullValue());
    }

    @Test
    @DisplayName("Логин с неправильным паролем возвращает ошибку 404")
    public void cannotLoginWithWrongPassword() {
        CourierCredentials credentials = new CourierCredentials(courier.getLogin(), "wrongpassword");
        Response response = loginCourier(credentials);

        validateExpectedResponse(response, 404, "Учетная запись не найдена");
    }

    @Test
    @DisplayName("Логин с неправильным логином возвращает ошибку 404")
    public void cannotLoginWithWrongLogin() {
        CourierCredentials credentials = new CourierCredentials("wronglogin", courier.getPassword());
        Response response = loginCourier(credentials);

        validateExpectedResponse(response, 404, "Учетная запись не найдена");
    }

    @Test
    @DisplayName("Логин без пароля возвращает ошибку 400")
    public void cannotLoginWithoutPassword() {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("login", courier.getLogin());

        Response response = loginCourierWithMap(requestBody);

        validateExpectedResponse(response, 400, "Недостаточно данных для входа");
    }

    @Test
    @DisplayName("Логин без логина возвращает ошибку 400")
    public void cannotLoginWithoutLogin() {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("password", courier.getPassword());

        Response response = loginCourierWithMap(requestBody);

        validateExpectedResponse(response, 400, "Недостаточно данных для входа");
    }

    @Test
    @DisplayName("Логин несуществующего пользователя возвращает ошибку 404")
    public void cannotLoginNonExistentUser() {
        String nonExistentLogin = "nonexistentuser_" + System.currentTimeMillis();
        CourierCredentials credentials = new CourierCredentials(nonExistentLogin, "password");

        Response response = loginCourier(credentials);

        validateExpectedResponse(response, 404, "Учетная запись не найдена");
    }

    @Test
    @DisplayName("Логин с пустым логином возвращает ошибку 400")
    public void cannotLoginWithEmptyLogin() {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("login", "");
        requestBody.put("password", courier.getPassword());

        Response response = loginCourierWithMap(requestBody);

        validateExpectedResponse(response, 400, "Недостаточно данных для входа");
    }

    @Test
    @DisplayName("Логин с пустым паролем возвращает ошибку 400")
    public void cannotLoginWithEmptyPassword() {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("login", courier.getLogin());
        requestBody.put("password", "");

        Response response = loginCourierWithMap(requestBody);

        validateExpectedResponse(response, 400, "Недостаточно данных для входа");
    }

    @Test
    @DisplayName("Логин без логина и пароля возвращает ошибку 400")
    public void cannotLoginWithoutLoginAndPassword() {
        Map<String, Object> requestBody = new HashMap<>();

        Response response = loginCourierWithMap(requestBody);

        validateExpectedResponse(response, 400, "Недостаточно данных для входа");
    }

    @Step("Валидация ответа API")
    private void validateExpectedResponse(Response response, int expectedStatusCode, String expectedMessage) {
        int actualStatusCode = response.getStatusCode();

        // Если получен неожиданный статус код - тест должен упасть с понятным сообщением
        if (actualStatusCode != expectedStatusCode) {
            String responseBody = response.getBody().asString();
            fail("Ожидался статус код " + expectedStatusCode +
                    ", но получен " + actualStatusCode +
                    ". Тело ответа: " + responseBody);
        }

        // Проверяем тело ответа
        response.then()
                .body("message", equalTo(expectedMessage));
    }

    @Step("Создать курьера")
    public void createCourier(Courier courier) {
        Response response = given()
                .spec(requestSpec)
                .body(courier)
                .when()
                .post("/api/v1/courier");

        if (response.getStatusCode() != 201) {
            throw new RuntimeException("Не удалось создать курьера. Status: " + response.getStatusCode());
        }
    }

    @Step("Логин курьера")
    public Response loginCourier(CourierCredentials credentials) {
        return given()
                .spec(requestSpec)
                .body(credentials)
                .when()
                .post("/api/v1/courier/login");
    }

    @Step("Логин курьера с Map")
    public Response loginCourierWithMap(Map<String, Object> requestBody) {
        return given()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .post("/api/v1/courier/login");
    }

    @Step("Удалить курьера")
    public void deleteCourier(int id) {
        given()
                .spec(requestSpec)
                .when()
                .delete("/api/v1/courier/" + id)
                .then()
                .statusCode(200);
    }
}
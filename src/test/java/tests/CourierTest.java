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

public class CourierTest extends BaseTest {

    private Courier courier;
    private int courierId;

    @Before
    @Step("Подготовка тестовых данных")
    public void setUp() {
        courier = new Courier("testCourier_" + System.currentTimeMillis(),
                "password123", "Test Courier");
    }

    @After
    @Step("Очистка тестовых данных")
    public void tearDown() {
        if (courierId != 0) {
            deleteCourier(courierId);
        }
    }

    @Test
    @DisplayName("Курьера можно создать")
    public void canCreateCourier() {
        Response response = createCourier(courier);
        response.then()
                .statusCode(201)
                .body("ok", equalTo(true));

        // Логинимся чтобы получить ID для удаления
        CourierCredentials creds = new CourierCredentials(courier.getLogin(), courier.getPassword());
        courierId = loginCourier(creds)
                .then()
                .extract().path("id");
    }

    @Test
    @DisplayName("Нельзя создать двух одинаковых курьеров")
    public void cannotCreateDuplicateCourier() {
        createCourier(courier);

        // Пытаемся создать такого же курьера
        Response response = createCourier(courier);
        response.then()
                .statusCode(409)
                .body("message", equalTo("Этот логин уже используется. Попробуйте другой."));

        // Логинимся чтобы получить ID для удаления
        CourierCredentials creds = new CourierCredentials(courier.getLogin(), courier.getPassword());
        courierId = loginCourier(creds)
                .then()
                .extract().path("id");
    }

    @Test
    @DisplayName("Создание курьера без логина возвращает ошибку")
    public void cannotCreateCourierWithoutLogin() {
        // Создаем запрос без логина
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("password", "password123");
        requestBody.put("firstName", "Test Courier");

        Response response = createCourierWithMap(requestBody);
        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Создание курьера без пароля возвращает ошибку")
    public void cannotCreateCourierWithoutPassword() {
        // Создаем запрос без пароля
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("login", "testLogin");
        requestBody.put("firstName", "Test Courier");

        Response response = createCourierWithMap(requestBody);
        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Создание курьера без имени возвращает успех (имя необязательно)")
    public void canCreateCourierWithoutFirstName() {
        // Создаем запрос без имени
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("login", "testWithoutName_" + System.currentTimeMillis());
        requestBody.put("password", "password123");

        Response response = createCourierWithMap(requestBody);
        response.then()
                .statusCode(201)
                .body("ok", equalTo(true));

        // Логинимся чтобы получить ID для удаления
        CourierCredentials creds = new CourierCredentials(
                (String) requestBody.get("login"),
                (String) requestBody.get("password")
        );
        courierId = loginCourier(creds)
                .then()
                .extract().path("id");
    }

    @Test
    @DisplayName("Создание курьера с пустым логином возвращает ошибку")
    public void cannotCreateCourierWithEmptyLogin() {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("login", "");
        requestBody.put("password", "password123");
        requestBody.put("firstName", "Test Courier");

        Response response = createCourierWithMap(requestBody);
        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Создание курьера с пустым паролем возвращает ошибку")
    public void cannotCreateCourierWithEmptyPassword() {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("login", "testEmptyPassword");
        requestBody.put("password", "");
        requestBody.put("firstName", "Test Courier");

        Response response = createCourierWithMap(requestBody);
        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Step("Создать курьера")
    public Response createCourier(Courier courier) {
        return given()
                .spec(requestSpec)
                .body(courier)
                .when()
                .post("/api/v1/courier");
    }

    @Step("Создать курьера с использованием Map")
    public Response createCourierWithMap(Map<String, Object> requestBody) {
        return given()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .post("/api/v1/courier");
    }

    @Step("Логин курьера")
    public Response loginCourier(CourierCredentials credentials) {
        return given()
                .spec(requestSpec)
                .body(credentials)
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
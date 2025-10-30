package tests;

import io.qameta.allure.junit4.DisplayName;
import models.Courier;
import models.CourierCredentials;
import models.Order;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class AcceptOrderTest extends BaseTest {

    private int courierId;
    private int orderId;

    @Before
    public void setUp() {
        // Создаем курьера
        Courier courier = new Courier("acceptTest_" + System.currentTimeMillis(),
                "password123", "Accept Test Courier");
        given()
                .spec(requestSpec)
                .body(courier)
                .when()
                .post("/api/v1/courier");

        // Получаем ID курьера
        CourierCredentials creds = new CourierCredentials(courier.getLogin(), courier.getPassword());
        courierId = given()
                .spec(requestSpec)
                .body(creds)
                .when()
                .post("/api/v1/courier/login")
                .then()
                .extract().path("id");

        // Создаем заказ
        Order order = new Order(
                "Петр",
                "Петров",
                "Москва, ул. Пушкина, 1",
                "5",
                "+78888888888",
                2,
                "2025-11-12",
                "Тестовый заказ",
                Arrays.asList("BLACK")
        );

        // Создаем заказ и получаем track
        int track = given()
                .spec(requestSpec)
                .body(order)
                .when()
                .post("/api/v1/orders")
                .then()
                .extract().path("track");

        // Получаем ID заказа по track
        orderId = given()
                .spec(requestSpec)
                .queryParam("t", track)
                .when()
                .get("/api/v1/orders/track")
                .then()
                .extract().path("order.id");
    }

    @Test
    @DisplayName("Успешное принятие заказа возвращает ok: true")
    public void canAcceptOrder() {
        given()
                .spec(requestSpec)
                .queryParam("courierId", courierId)
                .when()
                .put("/api/v1/orders/accept/" + orderId)
                .then()
                .statusCode(200)
                .body("ok", equalTo(true));
    }

    @Test
    @DisplayName("Принять заказ без ID курьера возвращает ошибку")
    public void cannotAcceptOrderWithoutCourierId() {
        given()
                .spec(requestSpec)
                .when()
                .put("/api/v1/orders/accept/" + orderId)
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для поиска"));
    }

    @Test
    @DisplayName("Принять заказ с неверным ID курьера возвращает ошибку")
    public void cannotAcceptOrderWithWrongCourierId() {
        given()
                .spec(requestSpec)
                .queryParam("courierId", 999999)
                .when()
                .put("/api/v1/orders/accept/" + orderId)
                .then()
                .statusCode(404)
                .body("message", equalTo("Курьера с таким id не существует"));
    }

    @Test
    @DisplayName("Принять заказ без номера заказа возвращает ошибку")
    public void cannotAcceptOrderWithoutOrderId() {
        given()
                .spec(requestSpec)
                .queryParam("courierId", courierId)
                .when()
                .put("/api/v1/orders/accept/")
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("Принять заказ с неверным номером заказа возвращает ошибку")
    public void cannotAcceptOrderWithWrongOrderId() {
        given()
                .spec(requestSpec)
                .queryParam("courierId", courierId)
                .when()
                .put("/api/v1/orders/accept/999999")
                .then()
                .statusCode(404)
                .body("message", equalTo("Заказа с таким id не существует"));
    }

    @After
    public void tearDown() {
        if (courierId != 0) {
            given()
                    .spec(requestSpec)
                    .when()
                    .delete("/api/v1/courier/" + courierId);
        }
    }
}
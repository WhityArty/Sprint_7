package tests;

import io.qameta.allure.junit4.DisplayName;
import models.Order;
import org.junit.Test;

import java.util.Arrays;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class GetOrderByTrackTest extends BaseTest {

    @Test
    @DisplayName("Успешный запрос возвращает объект с заказом")
    public void canGetOrderByTrack() {
        // Создаем заказ
        Order order = new Order(
                "Сергей",
                "Сергеев",
                "Москва, ул. Тверская, 1",
                "6",
                "+77777777777",
                1,
                "2025-11-12",
                "Комментарий для поиска",
                Arrays.asList("GREY")
        );

        int track = given()
                .spec(requestSpec)
                .body(order)
                .when()
                .post("/api/v1/orders")
                .then()
                .extract().path("track");

        given()
                .spec(requestSpec)
                .queryParam("t", track)
                .when()
                .get("/api/v1/orders/track")
                .then()
                .statusCode(200)
                .body("order", notNullValue())
                .body("order.id", notNullValue())
                .body("order.track", equalTo(track))
                .body("order.firstName", equalTo("Сергей"))
                .body("order.lastName", equalTo("Сергеев"));
    }

    @Test
    @DisplayName("Запрос без номера заказа возвращает ошибку")
    public void cannotGetOrderWithoutTrack() {
        given()
                .spec(requestSpec)
                .when()
                .get("/api/v1/orders/track")
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для поиска"));
    }

    @Test
    @DisplayName("Запрос с несуществующим заказом возвращает ошибку")
    public void cannotGetOrderWithNonExistentTrack() {
        given()
                .spec(requestSpec)
                .queryParam("t", 999999)
                .when()
                .get("/api/v1/orders/track")
                .then()
                .statusCode(404)
                .body("message", equalTo("Заказ не найден"));
    }

    @Test
    @DisplayName("Запрос с пустым номером заказа возвращает ошибку")
    public void cannotGetOrderWithEmptyTrack() {
        given()
                .spec(requestSpec)
                .queryParam("t", "")
                .when()
                .get("/api/v1/orders/track")
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для поиска"));
    }
}
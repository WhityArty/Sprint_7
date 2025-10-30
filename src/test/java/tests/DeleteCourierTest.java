package tests;

import io.qameta.allure.junit4.DisplayName;
import models.Courier;
import models.CourierCredentials;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class DeleteCourierTest extends BaseTest {

    private Courier courier;
    private int courierId;

    @Before
    public void setUp() {
        courier = new Courier("deleteTest_" + System.currentTimeMillis(),
                "password123", "Delete Test Courier");

        // Создаем курьера
        given()
                .spec(requestSpec)
                .body(courier)
                .when()
                .post("/api/v1/courier")
                .then()
                .statusCode(201);

        // Получаем ID
        CourierCredentials creds = new CourierCredentials(courier.getLogin(), courier.getPassword());
        courierId = given()
                .spec(requestSpec)
                .body(creds)
                .when()
                .post("/api/v1/courier/login")
                .then()
                .extract().path("id");
    }

    @Test
    @DisplayName("Успешное удаление курьера возвращает ok: true")
    public void canDeleteCourier() {
        given()
                .spec(requestSpec)
                .when()
                .delete("/api/v1/courier/" + courierId)
                .then()
                .statusCode(200)
                .body("ok", equalTo(true));

        courierId = 0; // Чтобы @After не пытался удалить повторно
    }

    @Test
    @DisplayName("Удаление курьера без ID возвращает ошибку")
    public void cannotDeleteCourierWithoutId() {
        given()
                .spec(requestSpec)
                .when()
                .delete("/api/v1/courier/")
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("Удаление несуществующего курьера возвращает ошибку")
    public void cannotDeleteNonExistentCourier() {
        given()
                .spec(requestSpec)
                .when()
                .delete("/api/v1/courier/999999")
                .then()
                .statusCode(404)
                .body("message", equalTo("Курьера с таким id нет."));
    }

    @Test
    @DisplayName("Неуспешный запрос на удаление возвращает соответствующую ошибку")
    public void unsuccessfulDeleteReturnsError() {
        // Попытка удалить уже удаленного курьера
        given()
                .spec(requestSpec)
                .when()
                .delete("/api/v1/courier/" + courierId)
                .then()
                .statusCode(200);

        // Пытаемся удалить второй раз
        given()
                .spec(requestSpec)
                .when()
                .delete("/api/v1/courier/" + courierId)
                .then()
                .statusCode(404)
                .body("message", equalTo("Курьера с таким id нет."));

        courierId = 0;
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
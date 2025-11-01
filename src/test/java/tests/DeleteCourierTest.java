package tests;

import api.CourierApi;
import io.qameta.allure.junit4.DisplayName;
import models.Courier;
import models.CourierCredentials;
import org.junit.After;
import org.junit.Test;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.equalTo;
import static utils.ResponseValidator.*;

public class DeleteCourierTest extends BaseTest {

    private Courier courier;
    private int courierId;

    @org.junit.Before
    public void setUp() {
        courier = new Courier("deleteTest_" + System.currentTimeMillis(),
                "password123", "Delete Test Courier");

        // Создаем курьера
        var createResponse = CourierApi.createCourier(courier);
        expectCreated(createResponse);

        // Получаем ID
        CourierCredentials creds = new CourierCredentials(courier.getLogin(), courier.getPassword());
        courierId = CourierApi.loginCourier(creds)
                .then()
                .extract().path("id");
    }

    @Test
    @DisplayName("Успешное удаление курьера возвращает ok: true")
    public void canDeleteCourier() {
        var response = CourierApi.deleteCourier(courierId);
        expectOk(response);
        response.then().body("ok", equalTo(true));

        courierId = 0; // Чтобы @After не пытался удалить повторно
    }

    @Test
    @DisplayName("Удаление курьера без ID возвращает ошибку")
    public void cannotDeleteCourierWithoutId() {
        var response = CourierApi.deleteCourierWithoutId();
        expectNotFound(response);
    }

    @Test
    @DisplayName("Удаление несуществующего курьера возвращает ошибку")
    public void cannotDeleteNonExistentCourier() {
        var response = CourierApi.deleteCourier(999999);
        expectNotFound(response, "Курьера с таким id нет.");
    }

    @Test
    @DisplayName("Неуспешный запрос на удаление возвращает соответствующую ошибку")
    public void unsuccessfulDeleteReturnsError() {
        // Попытка удалить уже удаленного курьера
        var firstResponse = CourierApi.deleteCourier(courierId);
        expectOk(firstResponse);

        // Пытаемся удалить второй раз
        var secondResponse = CourierApi.deleteCourier(courierId);
        expectNotFound(secondResponse, "Курьера с таким id нет.");

        courierId = 0;
    }

    @After
    public void tearDown() {
        if (courierId != 0) {
            CourierApi.deleteCourier(courierId).then().statusCode(SC_OK);
        }
    }
}
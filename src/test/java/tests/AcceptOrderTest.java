package tests;

import api.CourierApi;
import api.OrderApi;
import io.qameta.allure.junit4.DisplayName;
import models.Courier;
import models.CourierCredentials;
import models.Order;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.equalTo;
import static utils.ResponseValidator.*;

public class AcceptOrderTest extends BaseTest {

    private int courierId;
    private int orderId;

    @Before
    public void setUp() {
        // Создаем курьера
        Courier courier = new Courier("acceptTest_" + System.currentTimeMillis(),
                "password123", "Accept Test Courier");
        CourierApi.createCourier(courier).then().statusCode(SC_CREATED);

        // Получаем ID курьера
        CourierCredentials creds = new CourierCredentials(courier.getLogin(), courier.getPassword());
        courierId = CourierApi.loginCourier(creds)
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
        int track = OrderApi.createOrder(order)
                .then()
                .extract().path("track");

        // Получаем ID заказа по track
        orderId = OrderApi.getOrderByTrack(track)
                .then()
                .extract().path("order.id");
    }

    @Test
    @DisplayName("Успешное принятие заказа возвращает ok: true")
    public void canAcceptOrder() {
        var response = OrderApi.acceptOrder(courierId, orderId);
        expectOk(response);
        response.then().body("ok", equalTo(true));
    }

    // ... остальные тесты остаются без изменений
    // Только убедитесь, что используете статические вызовы: OrderApi.method(), а не OrderApi.method()
    
    @Test
    @DisplayName("Принять заказ без ID курьера возвращает ошибку")
    public void cannotAcceptOrderWithoutCourierId() {
        var response = OrderApi.acceptOrderWithoutCourierId(orderId);
        expectBadRequest(response, "Недостаточно данных для поиска");
    }

    @Test
    @DisplayName("Принять заказ с неверным ID курьера возвращает ошибку")
    public void cannotAcceptOrderWithWrongCourierId() {
        var response = OrderApi.acceptOrder(999999, orderId);
        expectNotFound(response, "Курьера с таким id не существует");
    }

    @Test
    @DisplayName("Принять заказ без номера заказа возвращает ошибку")
    public void cannotAcceptOrderWithoutOrderId() {
        var response = OrderApi.acceptOrderWithoutOrderId(courierId);
        expectNotFound(response);
    }

    @Test
    @DisplayName("Принять заказ с неверным номером заказа возвращает ошибку")
    public void cannotAcceptOrderWithWrongOrderId() {
        var response = OrderApi.acceptOrder(courierId, 999999);
        expectNotFound(response, "Заказа с таким id не существует");
    }
    
    @After
    public void tearDown() {
        if (courierId != 0) {
            CourierApi.deleteCourier(courierId).then().statusCode(SC_OK);
        }
    }

}
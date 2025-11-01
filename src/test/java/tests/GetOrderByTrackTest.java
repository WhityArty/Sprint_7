package tests;

import api.OrderApi;
import io.qameta.allure.junit4.DisplayName;
import models.Order;
import org.junit.Test;

import java.util.Arrays;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static utils.ResponseValidator.expectBadRequest;
import static utils.ResponseValidator.expectNotFound;
import static utils.ResponseValidator.expectOk;

public class GetOrderByTrackTest extends BaseTest {

    @Test
    @DisplayName("Успешный запрос возвращает объект с заказом")
    public void canGetOrderByTrack() {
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

        int track = OrderApi.createOrder(order)
                .then()
                .extract().path("track");

        var response = OrderApi.getOrderByTrack(track);
        expectOk(response);
        response.then()
                .body("order", notNullValue())
                .body("order.id", notNullValue())
                .body("order.track", equalTo(track))
                .body("order.firstName", equalTo("Сергей"))
                .body("order.lastName", equalTo("Сергеев"));
    }

    @Test
    @DisplayName("Запрос без номера заказа возвращает ошибку")
    public void cannotGetOrderWithoutTrack() {
        var response = OrderApi.getOrderByTrackWithoutParam();
        expectBadRequest(response, "Недостаточно данных для поиска");
    }

    @Test
    @DisplayName("Запрос с несуществующим заказом возвращает ошибку")
    public void cannotGetOrderWithNonExistentTrack() {
        var response = OrderApi.getOrderByTrack(999999);
        expectNotFound(response, "Заказ не найден");
    }

    @Test
    @DisplayName("Запрос с пустым номером заказа возвращает ошибку")
    public void cannotGetOrderWithEmptyTrack() {
        var response = OrderApi.getOrderByTrack("");
        expectBadRequest(response, "Недостаточно данных для поиска");
    }
}
package tests;

import api.OrderApi;
import io.qameta.allure.Allure;
import io.qameta.allure.junit4.DisplayName;
import models.Order;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.notNullValue;
import static utils.ResponseValidator.expectCreated;

@RunWith(Parameterized.class)
public class OrderTest extends BaseTest {

    private final List<String> color;

    public OrderTest(List<String> color) {
        this.color = color;
    }

    @Parameterized.Parameters(name = "Цвет самоката: {0}")
    public static Object[][] getColorData() {
        return new Object[][] {
                {Arrays.asList("BLACK")},
                {Arrays.asList("GREY")},
                {Arrays.asList("BLACK", "GREY")},
                {Arrays.asList()} // пустой список вместо null
        };
    }

    @Test
    @DisplayName("Можно создать заказ с разными цветами")
    public void canCreateOrderWithDifferentColors() {
        Order order = new Order(
                "Иван",
                "Иванов",
                "Москва, ул. Ленина, 1",
                "4",
                "+79999999999",
                3,
                "2025-11-12",
                "Комментарий",
                color
        );

        Allure.step("Создание заказа с цветами: " + color, () -> {
            var response = OrderApi.createOrder(order);
            expectCreated(response);
            response.then().body("track", notNullValue());
        });
    }
}
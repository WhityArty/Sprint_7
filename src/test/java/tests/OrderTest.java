package tests;

import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import models.Order;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.Arrays;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@RunWith(Parameterized.class)
public class OrderTest extends BaseTest {

    private final List<String> color;

    public OrderTest(List<String> color) {
        this.color = color;
    }

    @Parameterized.Parameters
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

        Response response = createOrder(order);
        response.then()
                .statusCode(201)
                .body("track", notNullValue());
    }

    @Step("Создать заказ")
    public Response createOrder(Order order) {
        return given()
                .spec(requestSpec)
                .body(order)
                .when()
                .post("/api/v1/orders");
    }
}
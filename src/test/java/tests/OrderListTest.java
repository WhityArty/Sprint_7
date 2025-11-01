package tests;

import api.OrderApi;
import io.qameta.allure.junit4.DisplayName;
import org.junit.Test;

import java.util.List;

import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;
import static utils.ResponseValidator.expectOk;

public class OrderListTest extends BaseTest {

    @Test
    @DisplayName("Получить список заказов")
    public void canGetOrdersList() {
        var response = OrderApi.getOrdersList();
        expectOk(response);
        response.then()
                .body("orders", notNullValue())
                .body("orders", instanceOf(List.class));
    }
}
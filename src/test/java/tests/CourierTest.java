package tests;

import api.CourierApi;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import models.Courier;
import models.CourierCredentials;
import org.junit.After;
import org.junit.Test;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.*;
import static utils.ResponseValidator.*;

public class CourierTest extends BaseTest {

    private Courier courier;
    private int courierId;

    @org.junit.Before
    public void setUp() {
        courier = new Courier("testCourier_" + System.currentTimeMillis(),
                "password123", "Test Courier");
    }

    @After
    public void tearDown() {
        if (courierId != 0) {
            CourierApi.deleteCourier(courierId).then().statusCode(SC_OK);
        }
    }

    @Test
    @DisplayName("Курьера можно создать")
    public void canCreateCourier() {
        Response response = CourierApi.createCourier(courier);
        expectCreated(response);
        response.then().body("ok", equalTo(true));

        // Логинимся чтобы получить ID для удаления
        CourierCredentials creds = new CourierCredentials(courier.getLogin(), courier.getPassword());
        courierId = CourierApi.loginCourier(creds)
                .then()
                .extract().path("id");
    }

    @Test
    @DisplayName("Нельзя создать двух одинаковых курьеров")
    public void cannotCreateDuplicateCourier() {
        CourierApi.createCourier(courier);

        // Пытаемся создать такого же курьера
        Response response = CourierApi.createCourier(courier);
        expectConflict(response, "Этот логин уже используется. Попробуйте другой.");

        // Логинимся чтобы получить ID для удаления
        CourierCredentials creds = new CourierCredentials(courier.getLogin(), courier.getPassword());
        courierId = CourierApi.loginCourier(creds)
                .then()
                .extract().path("id");
    }

    @Test
    @DisplayName("Создание курьера без логина возвращает ошибку")
    public void cannotCreateCourierWithoutLogin() {
        Courier invalidCourier = new Courier(null, "password123", "Test Courier");
        Response response = CourierApi.createCourier(invalidCourier);
        expectBadRequest(response, "Недостаточно данных для создания учетной записи");
    }

    @Test
    @DisplayName("Создание курьера без пароля возвращает ошибку")
    public void cannotCreateCourierWithoutPassword() {
        Courier invalidCourier = new Courier("testLogin", null, "Test Courier");
        Response response = CourierApi.createCourier(invalidCourier);
        expectBadRequest(response, "Недостаточно данных для создания учетной записи");
    }

    @Test
    @DisplayName("Создание курьера без имени возвращает успех (имя необязательно)")
    public void canCreateCourierWithoutFirstName() {
        Courier courierWithoutName = new Courier("testWithoutName_" + System.currentTimeMillis(),
                "password123", null);

        Response response = CourierApi.createCourier(courierWithoutName);
        expectCreated(response);
        response.then().body("ok", equalTo(true));

        // Логинимся чтобы получить ID для удаления
        CourierCredentials creds = new CourierCredentials(courierWithoutName.getLogin(),
                courierWithoutName.getPassword());
        courierId = CourierApi.loginCourier(creds)
                .then()
                .extract().path("id");
    }
}
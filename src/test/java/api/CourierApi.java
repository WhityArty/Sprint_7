package api;

import io.restassured.response.Response;
import models.Courier;
import models.CourierCredentials;

import static io.restassured.RestAssured.given;
import static tests.BaseTest.getRequestSpec;

public class CourierApi {

    public static Response createCourier(Courier courier) {
        return given()
                .spec(getRequestSpec())
                .body(courier)
                .when()
                .post("/api/v1/courier");
    }

    public static Response loginCourier(CourierCredentials credentials) {
        return given()
                .spec(getRequestSpec())
                .body(credentials)
                .when()
                .post("/api/v1/courier/login");
    }

    public static Response deleteCourier(int id) {
        return given()
                .spec(getRequestSpec())
                .when()
                .delete("/api/v1/courier/" + id);
    }

    public static Response deleteCourierWithoutId() {
        return given()
                .spec(getRequestSpec())
                .when()
                .delete("/api/v1/courier/");
    }
}
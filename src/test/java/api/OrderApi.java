package api;

import io.restassured.response.Response;
import models.Order;

import static io.restassured.RestAssured.given;
import static tests.BaseTest.getRequestSpec;

public class OrderApi {

    public static Response createOrder(Order order) {
        return given()
                .spec(getRequestSpec())
                .body(order)
                .when()
                .post("/api/v1/orders");
    }

    public static Response getOrdersList() {
        return given()
                .spec(getRequestSpec())
                .when()
                .get("/api/v1/orders");
    }

    public static Response getOrderByTrack(int track) {
        return given()
                .spec(getRequestSpec())
                .queryParam("t", track)
                .when()
                .get("/api/v1/orders/track");
    }

    public static Response getOrderByTrack(String track) {
        return given()
                .spec(getRequestSpec())
                .queryParam("t", track)
                .when()
                .get("/api/v1/orders/track");
    }

    public static Response getOrderByTrackWithoutParam() {
        return given()
                .spec(getRequestSpec())
                .when()
                .get("/api/v1/orders/track");
    }

    public static Response acceptOrder(int courierId, int orderId) {
        return given()
                .spec(getRequestSpec())
                .queryParam("courierId", courierId)
                .when()
                .put("/api/v1/orders/accept/" + orderId);
    }

    public static Response acceptOrderWithoutCourierId(int orderId) {
        return given()
                .spec(getRequestSpec())
                .when()
                .put("/api/v1/orders/accept/" + orderId);
    }

    public static Response acceptOrderWithoutOrderId(int courierId) {
        return given()
                .spec(getRequestSpec())
                .queryParam("courierId", courierId)
                .when()
                .put("/api/v1/orders/accept/");
    }
}
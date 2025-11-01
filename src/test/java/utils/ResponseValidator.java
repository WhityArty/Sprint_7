package utils;

import io.qameta.allure.Allure;
import io.restassured.response.Response;
import org.junit.Assert;

import static org.apache.http.HttpStatus.*;

public class ResponseValidator {

    public static void validateExpectedResponse(Response response, int expectedStatusCode, String expectedMessage) {
        Allure.step("Проверка ответа: ожидается статус " + expectedStatusCode +
                (expectedMessage != null ? " и сообщение '" + expectedMessage + "'" : ""), () -> {
            int actualStatusCode = response.getStatusCode();

            if (actualStatusCode != expectedStatusCode) {
                String responseBody = response.getBody().asString();
                Assert.fail("Ожидался статус код " + expectedStatusCode +
                        ", но получен " + actualStatusCode +
                        ". Тело ответа: " + responseBody);
            }

            if (expectedMessage != null) {
                response.then().body("message", org.hamcrest.Matchers.equalTo(expectedMessage));
            }
        });
    }

    public static void expectOk(Response response) {
        validateExpectedResponse(response, SC_OK, null);
    }

    public static void expectCreated(Response response) {
        validateExpectedResponse(response, SC_CREATED, null);
    }

    public static void expectBadRequest(Response response, String expectedMessage) {
        validateExpectedResponse(response, SC_BAD_REQUEST, expectedMessage);
    }

    public static void expectNotFound(Response response) {
        validateExpectedResponse(response, SC_NOT_FOUND, null);
    }

    public static void expectNotFound(Response response, String expectedMessage) {
        validateExpectedResponse(response, SC_NOT_FOUND, expectedMessage);
    }

    public static void expectConflict(Response response, String expectedMessage) {
        validateExpectedResponse(response, SC_CONFLICT, expectedMessage);
    }
}
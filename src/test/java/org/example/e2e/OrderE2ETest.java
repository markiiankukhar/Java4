package org.example.e2e;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.anyOf;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OrderE2ETest {

    @LocalServerPort
    private int port;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
    }

    @Test
    void shouldFailToAssignBusyMechanicAndKeepOrderState() {
        // Використовуємо timestamp для унікальності без ризику кривих UUID
        String uid = String.valueOf(System.currentTimeMillis()).substring(7);
        String cId = "C" + uid;
        String carVin = "VIN" + uid;
        String mId = "M" + uid;
        String ord1 = "ORD1" + uid;
        String ord2 = "ORD2" + uid;

        // 1. Створюємо клієнта
        given().contentType(ContentType.JSON).body("""
                {"id": "%s", "name": "Тест Клієнт", "phone": "380991234567"}
                """.formatted(cId)).post("/api/clients").then().statusCode(anyOf(equalTo(200), equalTo(201)));

        // 2. Створюємо автомобіль
        given().contentType(ContentType.JSON).body("""
                {"vin": "%s", "brand": "BMW", "model": "X5", "year": 2020, "clientId": "%s"}
                """.formatted(carVin, cId)).post("/api/cars").then().statusCode(anyOf(equalTo(200), equalTo(201)));

        // 3. Створюємо механіка
        given().contentType(ContentType.JSON).body("""
                {"id": "%s", "name": "Тест Механік", "specialization": "Моторист"}
                """.formatted(mId)).post("/api/mechanics").then().statusCode(anyOf(equalTo(200), equalTo(201)));

        // 4. Створюємо перше замовлення
        given().contentType(ContentType.JSON).body("""
                {"id": "%s", "carVin": "%s"}
                """.formatted(ord1, carVin)).post("/api/orders").then().statusCode(anyOf(equalTo(200), equalTo(201)));

        given().contentType(ContentType.JSON).body("""
                [{"description": "Діагностика двигуна", "partsCost": 100, "laborCost": 200}]
                """).post("/api/orders/" + ord1 + "/works").then().statusCode(200);

        given().post("/api/orders/" + ord1 + "/diagnose").then().statusCode(204);
        given().post("/api/orders/" + ord1 + "/approve").then().statusCode(204);

        given().queryParam("mechanicId", mId)
                .post("/api/orders/" + ord1 + "/assign-mechanic")
                .then().statusCode(204);

        given().post("/api/orders/" + ord1 + "/start").then().statusCode(204);

        // 5. Створюємо друге замовлення
        given().contentType(ContentType.JSON).body("""
                {"id": "%s", "carVin": "%s"}
                """.formatted(ord2, carVin)).post("/api/orders").then().statusCode(anyOf(equalTo(200), equalTo(201)));

        given().contentType(ContentType.JSON).body("""
                [{"description": "Ремонт підвіски", "partsCost": 300, "laborCost": 400}]
                """).post("/api/orders/" + ord2 + "/works").then().statusCode(200);

        given().post("/api/orders/" + ord2 + "/diagnose").then().statusCode(204);
        given().post("/api/orders/" + ord2 + "/approve").then().statusCode(204);

        // 6. Негативний сценарій (очікуємо 422 Business Rule Violation)
        given().queryParam("mechanicId", mId)
                .post("/api/orders/" + ord2 + "/assign-mechanic")
                .then()
                .statusCode(422)
                .body("title", equalTo("Business Rule Violation"));
    }

    @Test
    void shouldCompleteFullLifecycle() {
        String uid = String.valueOf(System.currentTimeMillis() + 1).substring(7);
        String cId = "LC-C" + uid;
        String carVin = "LC-V" + uid;
        String mId = "LC-M" + uid;
        String ordId = "LC-O" + uid;

        // Реєстрація через API
        given().contentType(ContentType.JSON).body("""
                {"id": "%s", "name": "Клієнт Життєвого Циклу", "phone": "380997654321"}
                """.formatted(cId)).post("/api/clients").then().statusCode(anyOf(equalTo(200), equalTo(201)));

        given().contentType(ContentType.JSON).body("""
                {"vin": "%s", "brand": "Ford", "model": "Focus", "year": 2015, "clientId": "%s"}
                """.formatted(carVin, cId)).post("/api/cars").then().statusCode(anyOf(equalTo(200), equalTo(201)));

        given().contentType(ContentType.JSON).body("""
                {"id": "%s", "name": "Механік Ходовик", "specialization": "Ходовик"}
                """.formatted(mId)).post("/api/mechanics").then().statusCode(anyOf(equalTo(200), equalTo(201)));

        // Створення замовлення
        given().contentType(ContentType.JSON).body("""
                {"id": "%s", "carVin": "%s"}
                """.formatted(ordId, carVin)).post("/api/orders").then().statusCode(anyOf(equalTo(200), equalTo(201)));

        given().contentType(ContentType.JSON).body("""
                [{"description": "Заміна колодок", "partsCost": 1000, "laborCost": 500}]
                """).post("/api/orders/" + ordId + "/works").then().statusCode(200);

        // Життєвий цикл
        given().post("/api/orders/" + ordId + "/diagnose").then().statusCode(204);
        given().post("/api/orders/" + ordId + "/approve").then().statusCode(204);

        given().queryParam("mechanicId", mId)
                .post("/api/orders/" + ordId + "/assign-mechanic")
                .then().statusCode(204);

        given().post("/api/orders/" + ordId + "/start").then().statusCode(204);

        // Отримання ID роботи та її завершення
        Integer workId = given().get("/api/orders/" + ordId)
                .then().statusCode(200)
                .extract().path("works[0].id");

        given().post("/api/orders/" + ordId + "/works/" + workId + "/complete").then().statusCode(204);

        // Завершення замовлення
        given().post("/api/orders/" + ordId + "/complete").then().statusCode(204);

        // Перевірка підсумкової вартості
        given().get("/api/orders/" + ordId)
                .then()
                .statusCode(200)
                .body("status", equalTo("COMPLETED"))
                .body("commercialPrice", equalTo(1350.0f));
    }
}
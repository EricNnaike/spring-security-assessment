package com.example.sampleapplication;

import com.example.sampleapplication.dto.LoginRequest;
import com.example.sampleapplication.dto.LoginResponse;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class SecurityIntegrationTest {
    @LocalServerPort
    private int port;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        RestAssured.baseURI = "http://localhost";
    }

    @Test
    void publicEndpoint_shouldBeAccessibleWithoutAuthentication() {
        given()
                .when()
                .get("/api/public/health")
                .then()
                .statusCode(HttpStatus.OK.value())
                .body("status", equalTo("UP"));
    }

    @Test
    void login_withValidCredentials_shouldReturnJwtToken() {
        LoginRequest loginRequest = LoginRequest.builder()
                .username("user")
                .password("password")
                .build();

        given()
                .contentType(ContentType.JSON)
                .body(loginRequest)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(HttpStatus.OK.value())
                .body("token", notNullValue())
                .body("type", equalTo("Bearer"))
                .body("username", equalTo("user"))
                .body("roles", hasItem("ROLE_USER"));
    }

    @Test
    void login_withInvalidCredentials_shouldReturn401() {
        LoginRequest loginRequest = LoginRequest.builder()
                .username("user")
                .password("wrongpassword")
                .build();

        given()
                .contentType(ContentType.JSON)
                .body(loginRequest)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value())
                .body("status", equalTo(401));
    }

    @Test
    void userEndpoint_withoutAuthentication_shouldReturn401() {
        given()
                .when()
                .get("/api/user/me")
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());
    }

    @Test
    void userEndpoint_withValidToken_shouldReturnUserData() {
        String token = loginAndGetToken("user", "password");

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/user/me")
                .then()
                .statusCode(HttpStatus.OK.value())
                .body("username", equalTo("user"));
    }

    @Test
    void adminEndpoint_withoutAuthentication_shouldReturn401() {
        given()
                .when()
                .get("/api/admin/users")
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());
    }

    @Test
    void adminEndpoint_withUserRole_shouldReturn403() {
        String token = loginAndGetToken("user", "password");

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/admin/users")
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());
    }

    @Test
    void adminEndpoint_withAdminRole_shouldReturnUsers() {
        String token = loginAndGetToken("admin", "admin");

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/admin/users")
                .then()
                .statusCode(HttpStatus.OK.value())
                .body("size()", greaterThanOrEqualTo(2));
    }

    private String loginAndGetToken(String username, String password) {
        LoginRequest loginRequest = LoginRequest.builder()
                .username(username)
                .password(password)
                .build();

        LoginResponse response = given()
                .contentType(ContentType.JSON)
                .body(loginRequest)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .as(LoginResponse.class);

        return response.getToken();
    }
}

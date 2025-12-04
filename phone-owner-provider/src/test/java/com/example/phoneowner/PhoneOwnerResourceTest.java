package com.example.phoneowner;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.response.Response;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

@QuarkusTest
class PhoneOwnerResourceTest {

    @Inject
    PhoneOwnerRepository repository;

    @Test
    @TestSecurity(user = "frontend-user")
    void shouldReturnPhoneOwnerByPhoneNumber() {
        PhoneOwner anyOwner = repository.findAll().firstResult();
        assertThat(anyOwner).isNotNull();

        Response response = given()
                .when()
                .get("/phone-owner/{phoneNumber}", anyOwner.phoneNumber);

        assertThat(response.statusCode()).isEqualTo(200);

        String firstName = response.jsonPath().getString("firstName");
        String phoneNumber = response.jsonPath().getString("phoneNumber");
        String documentId = response.jsonPath().getString("documentId");

        assertThat(firstName).isEqualTo(anyOwner.firstName);
        assertThat(phoneNumber).isEqualTo(anyOwner.phoneNumber);
        assertThat(documentId).isNotNull();
    }

    @Test
    @TestSecurity(user = "frontend-user")
    void shouldListAllPhoneOwnersWhenAuthenticated() {
        Response response = given()
                .when()
                .get("/phone-owner");

        assertThat(response.statusCode()).isEqualTo(200);

        PhoneOwner[] owners = response.as(PhoneOwner[].class);
        assertThat(owners.length).isGreaterThan(0);
    }

    @Test
    void shouldReturn401WhenUnauthenticated() {
        PhoneOwner anyOwner = repository.findAll().firstResult();
        assertThat(anyOwner).isNotNull();

        Response response = given()
                .when()
                .get("/phone-owner/{phoneNumber}", anyOwner.phoneNumber);

        assertThat(response.statusCode()).isEqualTo(401);
    }

}
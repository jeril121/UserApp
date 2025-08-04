
package com.userapp.cucumber;

import com.userapp.request.UserRegistrationRequest;

import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.spring.CucumberContextConfiguration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.support.BasicAuthenticationInterceptor;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.ArrayList;

@CucumberContextConfiguration
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class UserRegistrationSteps {

    @LocalServerPort
    private int port;
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    private ResponseEntity<String> response;

    private String getBaseUrl() {
        return "http://localhost:" + port + "/api/users";
    }
    @After
    public void cleanup() {
        restTemplate.getRestTemplate().setInterceptors(new ArrayList<>());
    }
    
    @Given("I am an authenticated admin user")
    public void i_am_an_authenticated_admin_user() {
        // Set up Basic Auth for admin user
        restTemplate.getRestTemplate().getInterceptors().add(
                new BasicAuthenticationInterceptor("admin@gmail.com", "admin"));
    }
    
    @When("I send a GET request to {string}")
    public void i_send_a_get_request_to(String endpoint) {
        response = restTemplate.getForEntity(getBaseUrl() + endpoint, String.class);
    }
    
    @When("I send a DELETE request to {string}")
    public void i_send_a_delete_request_to(String endpoint) {
        HttpHeaders headers = new HttpHeaders();
        HttpEntity<String> entity = new HttpEntity<>(headers);
        response = restTemplate.exchange(getBaseUrl() + endpoint, HttpMethod.DELETE, entity, String.class);
    }

    @Given("a new user registration request")
    public void a_new_user_registration_request() {
        // No action needed here, as the request is created in the next step.
    }

    @When("I send a POST request to {string} with name {string}, email {string}, password {string}, and gender {string}")
    public void i_send_a_post_request_to_with_details(String endpoint, String name, String email, String password, String gender) {
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setName(name);
        request.setEmail(email);
        request.setPassword(password);
        request.setGender(gender);

        HttpHeaders headers = new HttpHeaders();
        System.out.println("endpoint "+endpoint);
        System.out.println("name "+name);
        System.out.println("email "+email);
        System.out.println("password "+password);
        System.out.println("gender"+gender);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<UserRegistrationRequest> entity = new HttpEntity<>(request, headers);

        response = restTemplate.postForEntity(getBaseUrl() + endpoint, entity, String.class);
    }
    
    @Given("I am an authenticated regular user")
    public void i_am_an_authenticated_regular_user() {
        restTemplate.getRestTemplate().getInterceptors().clear();
        restTemplate.getRestTemplate().getInterceptors().add(
            new BasicAuthenticationInterceptor("alice@gmail.com", "password123")
        );
    }
    
    @When("Regular user send a GET request to {string}")
    public void regular_user_send_a_get_request_to(String endpoint) {
        // Set authentication as regular user (if not already set)
        restTemplate.getRestTemplate().getInterceptors().clear();
        restTemplate.getRestTemplate().getInterceptors().add(
                new BasicAuthenticationInterceptor("alice@gmail.com", "password123")
        );
        response = restTemplate.getForEntity(getBaseUrl() + endpoint, String.class);
    }

    @Then("the response status code should be {int}")
    public void the_response_status_code_should_be(int statusCode) {
        assertEquals(statusCode, response.getStatusCode().value());
    }

    @Then("the response body should not be empty")
    public void the_response_body_should_not_be_empty() {
        assertNotNull(response.getBody());
    }
    
    @Then("the response body should contain {string}")
    public void the_response_body_should_contain(String message) {
        assertNotNull(response.getBody());
        assertEquals(message, response.getBody());
    }
    
}

Feature: User Registration API

  Scenario: Successful user registration
    Given a new user registration request
    When I send a POST request to "/register" with name "Alice", email "alice@gmail.com", password "password123", and gender "Female"
    Then the response status code should be 201
    And the response body should not be empty

  Scenario: Failed user registration with existing email
    Given a new user registration request
    When I send a POST request to "/register" with name "Bob", email "alice@gmail.com", password "password123", and gender "Male"
    Then the response status code should be 409

  Scenario: Get all users as an admin
    Given I am an authenticated admin user
    When I send a GET request to ""
    Then the response status code should be 200
    
   Scenario: Regular user attempts to access admin endpoint
    Given I am an authenticated regular user
    When Regular user send a GET request to ""
    Then the response status code should be 403

  Scenario: Delete an existing user as an admin
    Given I am an authenticated admin user
    When I send a DELETE request to "/alice@gmail.com"
    Then the response status code should be 200
    And the response body should contain "User deleted successfully"

  Scenario: Access users API without authentication
    When I send a GET request to ""
    Then the response status code should be 401

  Scenario: Delete non-existent user as an admin
    Given I am an authenticated admin user
    When I send a DELETE request to "/ghost@gmail.com"
    Then the response status code should be 404
    And the response body should contain "User not found"

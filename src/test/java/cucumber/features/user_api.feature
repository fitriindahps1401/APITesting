Feature: User API testing with Cucumber BDD

  Scenario: Verify GET user details
    When User sends GET request for user ID 1
    Then The response status code should be 200
    And The response should contain user details with ID 1, email "george.bluth@reqres.in", first name "George", and last name "Bluth"

  Scenario: Verify POST user creation
    Given User has POST payload from file
    When User sends POST request to create user
    Then The response status code should be 201
    And The response should contain created user name "John Doe" and job "Software Engineer"

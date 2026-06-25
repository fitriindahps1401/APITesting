Feature: User API testing with Cucumber BDD

  Scenario Outline: [E2E] Verify POST user creation
    Given User prepares the API request payload for a new post
    When User sends a POST request to the "/posts" endpoint
    Then The API response body must match the expected validation for "<assertion_type>"

    Examples:
      | assertion_type                                                   |
      | 1. The response data should match the request values contract    |
      | 2. The response status code should be 201                        |
      | 3. The response should validate against the expected JSON Schema |

  Scenario Outline: [E2E] Verify complete lifecycle for retrieving all posts
    Given User sets the API request connection for fetching posts
    When User sends a GET request to the "/posts" endpoint
    Then The API collection response must match the expected verification for "<assertion_type>"

    Examples:
      | assertion_type                                                       |
      | 1. Ensure that the id field in the response is not null for all posts|
      | 2. Use a loop function to verify each post in the response data      |
      | 3. Validate the response against the expected JSON Schema             |

  Scenario Outline: [E2E] Verify complete lifecycle for deleting a post 
    Given User sets the API request connection for deleting a post
    When User sends a DELETE request to the "/posts/1" endpoint
    Then The API delete response must match the expected verification for "<assertion_type>"

    Examples:
      | assertion_type                                                       |
      | 1. Confirm that the HTTP status code indicates a successful deletion |
      | 2. Verify the response body to ensure it matches the expected result |
      | 3. Validate the response against the expected JSON Schema             |

  Scenario Outline: [E2E] Verify complete lifecycle for updating a post and contract validation
    Given User prepares the API request payload for updating post 1
    When User sends a PUT request to the "/posts/1" endpoint
    Then The API update response must match the expected verification for "<assertion_type>"

    Examples:
      | assertion_type                                                       |
      | 1. Verify the response data to ensure that the updated values match   |
      | 2. Validate the response against the expected JSON Schema             |
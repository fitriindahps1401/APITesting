package cucumber.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.restassured.response.Response;
import static org.testng.Assert.assertEquals;
import connector.Connector;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.FileReader;

public class UserSteps {
    private Connector connector = new Connector();
    private Response response;
    private JsonObject payload;

    @Given("User has POST payload from file")
    public void userHasPostPayloadFromFile() {
        try (FileReader reader = new FileReader("src/main/java/data/Payload.json")) {
            payload = JsonParser.parseReader(reader)
                .getAsJsonObject()
                .getAsJsonObject("payload")
                .getAsJsonObject("example")
                .getAsJsonObject("post")
                .getAsJsonObject("users");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @When("User sends GET request for user ID {int}")
    public void userSendsGetRequestForUserId(int userId) {
        response = connector.getRequest(userId);
    }

    @When("User sends POST request to create user")
    public void userSendsPostRequestToCreateUser() {
        response = connector.postRequest(payload.toString());
    }

    @Then("The response status code should be {int}")
    public void theResponseStatusCodeShouldBe(int statusCode) {
        assertEquals(response.getStatusCode(), statusCode);
    }

    @Then("The response should contain user details with ID {int}, email {string}, first name {string}, and last name {string}")
    public void theResponseShouldContainUserDetails(int id, String email, String firstName, String lastName) {
        assertEquals(response.jsonPath().getInt("data.id"), id);
        assertEquals(response.jsonPath().getString("data.email"), email);
        assertEquals(response.jsonPath().getString("data.first_name"), firstName);
        assertEquals(response.jsonPath().getString("data.last_name"), lastName);
    }

    @Then("The response should contain created user name {string} and job {string}")
    public void theResponseShouldContainCreatedUser(String name, String job) {
        assertEquals(response.jsonPath().getString("name"), name);
        assertEquals(response.jsonPath().getString("job"), job);
    }
}

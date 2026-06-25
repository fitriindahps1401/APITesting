package cucumber.steps;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import static org.testng.Assert.assertEquals;
import connector.Connector;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.restassured.specification.RequestSpecification;
import io.restassured.module.jsv.JsonSchemaValidator;
import java.io.InputStream;
import static org.hamcrest.Matchers.*;
import java.io.FileReader;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

public class UserSteps {
    private Connector connector = new Connector();
    private Response response;
    private JsonObject payload;
    private JsonObject payload1;
    private RequestSpecification request;
    private final String BASE_URL = "https://jsonplaceholder.typicode.com";


    @Given("User prepares the API request payload for a new post")
    public void userPreparesTheAPIRequestPayloadForANewPost() {
        JsonObject payload = new JsonObject();
        payload.addProperty("title", "Learn API Testing");
        payload.addProperty("body", "Practicing API testing with JSONPlaceholder");
        payload.addProperty("userId", 101);

        request = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(payload.toString());
    }

    @When("User sends a POST request to the {string} endpoint")
    public void userSendsAPOSTRequestToTheEndpoint(String endpoint) {
        response = request.post("https://jsonplaceholder.typicode.com/posts");

        System.out.println("Hasil Response JSONPlaceholder: " + response.asString());
    }

    @Then("The API response body must match the expected validation for {string}")
    public void theAPIResponseBodyMustMatchTheExpectedValidationFor(String assertionType) {
        switch (assertionType) {

            case "1. The response data should match the request values contract":
                System.out.println("-> Melakukan Pengujian Komponen 1: Validasi Kesesuaian Nilai Data...");
                response.then()
                        .log().body()
                        .body("title", is("Learn API Testing"))
                        .body("body", is("Practicing API testing with JSONPlaceholder"))
                        .body("userId", is(101));
                break;

            case "2. The response status code should be 201":
                System.out.println("-> Melakukan Pengujian Komponen 2: Validasi HTTP Status Code...");
                    response.then()
                            .log().status()
                            .statusCode(201);
                break;

            case "3. The response should validate against the expected JSON Schema":
                System.out.println("-> Melakukan Pengujian Komponen 3: Validasi Kontrak JSON Schema...");
                response.then()
                        .log().all()
                        .assertThat()
                        .body(matchesJsonSchemaInClasspath("data/Payload1.json"));
                break;

            default:
                throw new IllegalArgumentException("Assertion type tidak dikenali oleh Automation Driver: " + assertionType);
        }

    }

    @Given("User sets the API request connection for fetching posts")
    public void userSetsTheAPIRequestConnectionForFetchingPosts() {
        request = RestAssured.given()
                .baseUri(BASE_URL)
                .header("Content-Type", "application/json");
        System.out.println("LOG: Koneksi API GET telah disiapkan.");
    }

    @When("User sends a GET request to the {string} endpoint")
    public void userSendsAGETRequestToTheEndpoint(String endpoint) {
        response = request.get(endpoint);
        System.out.println("\n=== [API LOG RESPONSE - RETRIEVE POSTS] ===");
        String bodyString = response.asString();
        System.out.println(bodyString.length() > 300 ? bodyString.substring(0, 300) + "..." : bodyString);

    }

    @Then("The API collection response must match the expected verification for {string}")
    public void theAPICollectionResponseMustMatchTheExpectedVerificationFor(String assertionType) {
        switch(assertionType) {

            case "1. Ensure that the id field in the response is not null for all posts":
                System.out.println("-> Verifikasi 1: Memastikan semua field 'id' tidak null...");

                response.then()
                        .statusCode(200)
                        .body("id", everyItem(notNullValue()));
                System.out.println("LOG SUCCESS: Semua data postingan memiliki ID valid.");
                break;

            case "2. Use a loop function to verify each post in the response data":
                System.out.println("-> Verifikasi 2: Menjalankan fungsi perulangan (Looping)...");
                response.then().statusCode(200);

                JsonArray postsArray = JsonParser.parseString(response.asString()).getAsJsonArray();

                int counter = 0;

                for (JsonElement element : postsArray) {
                    JsonObject post = element.getAsJsonObject();


                    if (!post.has("id") || post.get("id").isJsonNull()) {
                        throw new AssertionError("Ditemukan kegagalan di dalam Loop: Post pada indeks ke-" + counter + " tidak memiliki ID!");
                    }
                    if (!post.has("userId") || post.get("userId").isJsonNull()) {
                        throw new AssertionError("Ditemukan kegagalan di dalam Loop: Post pada indeks ke-" + counter + " tidak memiliki userId!");
                    }
                    counter++;
                }
                System.out.println("LOG SUCCESS: Sukses melakukan verifikasi data loop pada " + counter + " item posts.");
                break;

            case "3. Validate the response against the expected JSON Schema":
                System.out.println("-> Verifikasi 3: Mencocokkan skema kontrak array...");
                response.then().statusCode(200);

                try {
                    // Mengambil berkas list_posts_schema.json dari root resources folder data
                    InputStream schemaStream = getClass().getClassLoader()
                            .getResourceAsStream( "data/Payload2.json");

                    if (schemaStream == null) {
                        throw new RuntimeException("Berkas list_posts_schema.json tidak ditemukan!");
                    }

                    response.then()
                            .log().all()
                            .assertThat()
                            .body(JsonSchemaValidator.matchesJsonSchema(schemaStream));
                    System.out.println("LOG SUCCESS: Kontrak Array JSON Schema terbukti cocok dan Valid!");
                } catch (Exception e) {
                    e.printStackTrace();
                    throw e;
                }
                break;

            default:
                throw new IllegalArgumentException("Assertion type penarikan data tidak dikenali: " + assertionType);
        }

    }

    @Given("User sets the API request connection for deleting a post")
    public void userSetsTheAPIRequestConnectionForDeletingAPost() {
        request = RestAssured.given()
                .baseUri(BASE_URL)
                .header("Content-Type", "application/json");
        System.out.println("LOG: Koneksi API DELETE siap digunakan.");
    }

    @When("User sends a DELETE request to the {string} endpoint")
    public void userSendsADELETERequestToTheEndpoint(String endpoint) {
        response = request.delete(endpoint);
        System.out.println("\n=== [API LOG RESPONSE - DELETE POST] ===");
        System.out.println("Respons Body: " + response.asPrettyString());
    }

    @Then("The API delete response must match the expected verification for {string}")
    public void theAPIDeleteResponseMustMatchTheExpectedVerificationFor(String assertionType) {
        switch (assertionType) {

            case "1. Confirm that the HTTP status code indicates a successful deletion":
                System.out.println("-> Verifikasi 1: Memeriksa HTTP Status Code...");
                // Memastikan status code mengembalikan nilai 200 OK
                response.then().statusCode(200);
                System.out.println("LOG SUCCESS: Status Code sesuai, yaitu 200 OK.");
                break;

            case "2. Verify the response body to ensure it matches the expected result":
                System.out.println("-> Verifikasi 2: Memeriksa isi Response Body Kosong...");

                // CARA AMAN: Ambil string respons mentah dan pastikan isinya kurung kurawal kosong
                String responseBodyString = response.getBody().asString().trim();
                System.out.println("DEBUG LOG - Isi asli body: " + responseBodyString);

                // Lakukan asersi Java standar untuk memastikan string adalah "{}"
                if (!responseBodyString.equals("{}")) {
                    throw new AssertionError("Response body tidak kosong! Aktual: " + responseBodyString);
                }

                System.out.println("LOG SUCCESS: Response body terbukti kosong (berhasil dihapus).");
                break;

            case "3. Validate the response against the expected JSON Schema":
                System.out.println("-> Verifikasi 3: Memeriksa Kontrak JSON Schema...");
                response.then().statusCode(200);

                try {
                    // Membaca file delete_post_schema.json dari classpath main/resources
                    InputStream schemaStream = getClass().getClassLoader()
                            .getResourceAsStream("data/Payloaddelete.json");

                    if (schemaStream == null) {
                        throw new RuntimeException("Berkas delete_post_schema.json tidak ditemukan di folder resources!");
                    }

                    response.then()
                            .assertThat()
                            .body(JsonSchemaValidator.matchesJsonSchema(schemaStream));
                    System.out.println("LOG SUCCESS: Kontrak JSON Schema untuk aksi DELETE Valid!");
                } catch (Exception e) {
                    e.printStackTrace();
                    throw e;
                }
                break;

            default:
                throw new IllegalArgumentException("Assertion type aksi DELETE tidak dikenali: " + assertionType);
        }

    }

    @Given("User prepares the API request payload for updating post {int}")
    public void userPreparesTheAPIRequestPayloadForUpdatingPost(int arg0) {

        JsonObject updatePayload = new JsonObject();
        updatePayload.addProperty("title", "Updated Post Title");
        updatePayload.addProperty("body", "This is the updated body content.");
        updatePayload.addProperty("userId", 99);

        request = RestAssured.given()
                .baseUri(BASE_URL)
                .header("Content-Type", "application/json")
                .body(updatePayload.toString());

        System.out.println("LOG: Payload pembaruan data (PUT) telah disiapkan.");
    }


    @When("User sends a PUT request to the {string} endpoint")
    public void userSendsAPUTRequestToTheEndpoint(String endpoint) {
        response = request.put(endpoint);
        System.out.println("\n=== [API LOG RESPONSE - UPDATE POST (PUT)] ===");
        System.out.println(response.asPrettyString());
    }

    @Then("The API update response must match the expected verification for {string}")
    public void theAPIUpdateResponseMustMatchTheExpectedVerificationFor(String assertionType) {
        switch (assertionType) {

            case "1. Verify the response data to ensure that the updated values match":
                System.out.println("-> Verifikasi 1: Memeriksa Kesesuaian Nilai Field Data...");
                // Memastikan status code 200 OK dan semua field yang diupdate nilainya cocok
                response.then()
                        .statusCode(200)
                        .body("title", is("Updated Post Title"))
                        .body("body", is("This is the updated body content."))
                        .body("userId", is(99));
                System.out.println("LOG SUCCESS: Seluruh field yang diperbarui telah cocok dengan server.");
                break;

            case "2. Validate the response against the expected JSON Schema":
                System.out.println("-> Verifikasi 2: Memeriksa Kontrak JSON Schema Pembaruan...");
                response.then().statusCode(200);

                try {
                    // Membaca file update_post_schema.json dari classpath main/resources
                    InputStream schemaStream = getClass().getClassLoader()
                            .getResourceAsStream("data/Payloadupdate.json");

                    if (schemaStream == null) {
                        throw new RuntimeException("Berkas update_post_schema.json tidak ditemukan di folder resources!");
                    }

                    response.then()
                            .log().all()
                            .assertThat()
                            .body(JsonSchemaValidator.matchesJsonSchema(schemaStream));
                    System.out.println("LOG SUCCESS: Kontrak JSON Schema untuk aksi PUT terbukti Valid!");
                } catch (Exception e) {
                    e.printStackTrace();
                    throw e;
                }
                break;

            default:
                throw new IllegalArgumentException("Assertion type aksi PUT tidak dikenali: " + assertionType);
        }
    }
}

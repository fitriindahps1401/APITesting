package cucumber.steps;
import io.cucumber.java.Before;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.java.en.And;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;

import java.time.Duration;
import static org.testng.Assert.assertTrue;

public class websteps {
    private WebDriver driver;
    private WebDriverWait wait;
    @Before("@WebTest")
    public void setUp() {
        System.out.println("-> [HOOKS]: Menyambungkan ke browser aktif via Remote Debugging Port 9222...");

        ChromeOptions options = new ChromeOptions();

        options.setExperimentalOption("debuggerAddress", "127.0.0.1:9222");

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }
    @After("@WebTest")
    public void tearDown() {
        System.out.println("-> [HOOKS]: Skenario selesai.");
    }
    @Given("User is already logged into the Bibit platform")
    public void userIsAlreadyLoggedIntoTheBibitPlatform() {
        System.out.println("LOG: Menyambungkan Selenium ke Remote Browser Port 9222...");

        try {
            ChromeOptions options = new ChromeOptions();
            options.setExperimentalOption("debuggerAddress", "127.0.0.1:9222");

            driver = new ChromeDriver(options);
            wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            if (driver != null) {
                driver.get("https://app.bibit.id/");
                System.out.println("LOG: Berhasil terkoneksi! URL saat ini: " + driver.getCurrentUrl());
            } else {
                System.out.println("ERROR: Driver gagal terinisialisasi (Null)!");
            }

        } catch (Exception e) {
            System.out.println("ERROR: Gagal menyambung ke port 9222. Pastikan Chrome via CMD sudah terbuka!");
            e.printStackTrace();
        }
    }

    @When("User navigates to the Explore page")
    public void userNavigatesToTheExplorePage() {
        WebElement exploreMenu = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("//*[@id=\"bit-tabbar\"]/div/div[3]"))
        );
        exploreMenu.click();
    }

    @And("User searches for the investment product {string}")
    public void userSearchesForTheInvestmentProduct(String productName) {
        System.out.println("-> Langkah 2: Mencari produk: " + productName);

        WebElement searchBox = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("/html/body/div[1]/div/div/div/div[1]/div[1]/div[2]/div/div/div[1]/div"))
        );
        searchBox.click();
        WebElement searchBar = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@placeholder='Cari reksa dana...' or @type='search' or contains(@placeholder, 'Cari')]")
        ));

        searchBox.sendKeys(productName);
        System.out.println("LOG: Mengetik nama produk: " + productName);

        searchBox.sendKeys(org.openqa.selenium.Keys.ENTER);
        System.out.println("LOG: Menekan Enter untuk melakukan submit pencarian.");

        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.xpath("//body"), productName
        ));
        searchBar.sendKeys(productName);
        searchBar.sendKeys(Keys.ENTER);
        searchBox.submit();
    }

    @Then("The search results should display matching investment products")
    public void theSearchResultsShouldDisplayMatchingInvestmentProducts() {
        System.out.println("-> Langkah 3: Memvalidasi kemunculan kartu produk di UI...");
        WebElement productContainer = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.className("product-card-list"))
        );

        assertTrue(productContainer.isDisplayed(), "Gagal: Hasil pencarian produk investasi tidak muncul!");
        System.out.println("LOG SUCCESS: Produk investasi berhasil ditemukan di halaman Explore.");

        if (driver != null) {
            driver.quit();
        }
    }
    @When("User clicks on the profile menu avatar")
    public void userClicksOnTheProfileMenuAvatar() {
        WebElement exploreMenu = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("//*[@id=\"bit-tabbar\"]/div/div[5]/div"))
        );
        exploreMenu.click();
    }

    @And("User selects the logout option")
    public void userSelectsTheLogoutOption() {
        WebElement exploreLogout = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("/html/body/div[1]/div/div/div/div[1]/div[1]/div/div/div/div[2]/div[10]/div/div"))
        );
        exploreLogout.click();
    }

    @Then("User should be redirected to the landing page or login screen")
    public void userShouldBeRedirectedToTheLandingPageOrLoginScreen() {
        WebElement buttonLogin = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//button[contains(text(),'Login')] | //a[contains(text(),'Login')]")
        ));

        WebElement buttonDaftar = driver.findElement(
                By.xpath("//button[contains(text(),'Daftar')] | //a[contains(text(),'Daftar')]")
        );

        String currentUrl = driver.getCurrentUrl();
        System.out.println("LOG: URL aktif saat ini: " + currentUrl);

        Assert.assertTrue(buttonLogin.isDisplayed(), "VALIDASI GAGAL: Tombol 'Login' tidak ditemukan di halaman!");
        Assert.assertTrue(buttonDaftar.isDisplayed(), "VALIDASI GAGAL: Tombol 'Daftar' tidak ditemukan di halaman!");

        System.out.println("LOG: VALIDASI SUKSES! Elemen landing page 'Investasi Reksa Dana Tanpa Ribet' berhasil diverifikasi.");
    }
}

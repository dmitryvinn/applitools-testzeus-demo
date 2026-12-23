package dev.dvinnik.applitools.testzeus.base;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import testzeus.base.HTTPClientWrapper;
import testzeus.base.SFPageBase;

import java.util.concurrent.TimeUnit;

public abstract class BaseTest {
    private final SandboxConfig config = new SandboxConfig(System.getenv());
    protected WebDriver driver;

    @BeforeEach
    void setUp() {
        HTTPClientWrapper.SFLogin_API(config.origin, "/services/oauth2/token?grant_type=password",
                config.required("SF_CONSUMER_KEY"), config.required("SF_CONSUMER_SECRET"),
                config.required("SF_USERNAME"), config.required("SF_PASSWORD") + config.required("SF_SECURITY_TOKEN"));
        driver = WebDriverManager.chromedriver().create();
        driver.manage().timeouts().implicitlyWait(10, TimeUnit.SECONDS);
    }

    protected WebElement openTestAccount() throws Exception {
        SFPageBase page = new SFPageBase(driver);
        page.openHomepage(config.origin);
        page.maximize();
        driver.findElement(By.id("username")).sendKeys(config.required("SF_USERNAME"));
        driver.findElement(By.id("password")).sendKeys(config.required("SF_PASSWORD"));
        page.safeClick(driver.findElement(By.id("Login")));
        page.appLauncher("Account");
        page.safeClick(driver.findElement(By.cssSelector("a[title='Test Account']")));
        return driver.findElement(By.xpath("//p[normalize-space()='Account Owner']"));
    }

    @AfterEach
    void quitDriver() {
        if (driver != null) driver.quit();
    }
}

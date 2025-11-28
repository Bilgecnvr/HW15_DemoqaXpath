
package com.example;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;
import java.util.List;

public class DemoqaXpathTest {

    WebDriver driver;
    WebDriverWait wait;

    @BeforeClass
    public void setup() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.manage().window().maximize();
    }

    @Test
    public void clickButtonTest() {
        driver.get("https://demoqa.com/elements");

        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//li[@id='item-4']"))).click();

        // ID yerine text kullanıyoruz
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[text()='Click Me']"))).click();

        WebElement msg = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//p[contains(@id,'ClickMessage')]")));

        Assert.assertTrue(msg.getText().contains("dynamic click"));
    }

    @Test
    public void addRecordTest() {
        driver.get("https://demoqa.com/webtables");

        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@id='addNewRecordButton']"))).click();

        String unique = "test" + System.currentTimeMillis() + "@mail.com";

        driver.findElement(By.xpath("//input[@id='firstName']")).sendKeys("test");
        driver.findElement(By.xpath("//input[@id='lastName']")).sendKeys("otomasyon");
        driver.findElement(By.xpath("//input[@id='userEmail']")).sendKeys(unique);
        driver.findElement(By.xpath("//input[@id='age']")).sendKeys("30");
        driver.findElement(By.xpath("//input[@id='salary']")).sendKeys("5000");
        driver.findElement(By.xpath("//input[@id='department']")).sendKeys("QA");
        driver.findElement(By.xpath("//button[@id='submit']")).click();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.xpath("//div[contains(@class,'modal-content')]")));

        List<WebElement> rows = driver.findElements(By.xpath("//div[@class='rt-tr-group']"));
        WebElement myRow = null;

        for (WebElement row : rows) {
            List<WebElement> cells = row.findElements(By.xpath(".//div[@class='rt-td']"));
            if (cells.size() > 3 && cells.get(3).getText().equals(unique)) {
                myRow = row;
                break;
            }
        }

        Assert.assertNotNull(myRow, "Record not found!");

        myRow.findElement(By.xpath(".//span[@title='Edit']")).click();

        WebElement dept = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@id='department']")));
        dept.clear();
        dept.sendKeys("Automation");
        driver.findElement(By.xpath("//button[@id='submit']")).click();

        rows = driver.findElements(By.xpath("//div[@class='rt-tr-group']"));
        String updated = "";

        for (WebElement row : rows) {
            List<WebElement> cells = row.findElements(By.xpath(".//div[@class='rt-td']"));
            if (cells.size() > 3 && cells.get(3).getText().equals(unique)) {
                updated = cells.get(5).getText();
                break;
            }
        }

        Assert.assertEquals(updated, "Automation");
    }

    @AfterClass
    public void teardown() {
        if (driver != null) {
            driver.quit();
        }
    }
}

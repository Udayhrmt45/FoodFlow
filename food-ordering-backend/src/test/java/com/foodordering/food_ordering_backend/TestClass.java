package com.foodordering.food_ordering_backend;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.Test;

public class TestClass {

    @Test 
    public void testMethod() {
        System.out.println("Test method executed successfully.");
    }

    @Test 
    public void TestGoogle() throws InterruptedException {
        WebDriver driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get("https://www.google.com");
        driver.findElement(By.name("q")).sendKeys("Amazon", Keys.ENTER);
        System.out.println(driver.getTitle());
        Thread.sleep(2000);
        driver.quit();
    }
}

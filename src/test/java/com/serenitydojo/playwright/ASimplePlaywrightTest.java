package com.serenitydojo.playwright;

import com.microsoft.playwright.*;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ASimplePlaywrightTest {

    Playwright playwright;
    Browser browser;
    BrowserContext context;
    Page page;


    @BeforeAll
    void setup() {
        playwright = Playwright.create();

        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions()
                        .setHeadless(false)
                        .setArgs(Arrays.asList("--no-sandbox", "--no-notifications"))
        );

        context = browser.newContext(
                new Browser.NewContextOptions()
                        .setRecordVideoDir(Paths.get("test-results/videos"))
        );
        page = context.newPage();
    }

    @AfterAll
    void teardown() {
        context.close();
        browser.close();
        playwright.close();
    }

    @Test
    void shouldShowThePageTitle() throws IOException {
        Files.createDirectories(Paths.get("test-results/videos"));


        page.navigate("https://practicesoftwaretesting.com");
        String title = page.title();
        Assertions.assertTrue(title.contains("Practice Software Testing"));
    }

    @Test
    void shouldSearchByKeyword() throws IOException {
        Files.createDirectories(Paths.get("test-results/videos"));

        page.navigate("https://practicesoftwaretesting.com");
        page.locator("[placeholder='Search']").fill("Pliers");
        page.locator("button:has-text('Search')").click();

        int matchingSearchResults = page.locator(".card").count();
        Assertions.assertTrue(matchingSearchResults > 0);
    }
}
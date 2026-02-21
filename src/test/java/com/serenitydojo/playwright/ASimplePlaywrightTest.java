package com.serenitydojo.playwright;

import com.microsoft.playwright.*;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.nio.file.*;
import java.util.Arrays;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ASimplePlaywrightTest {

    Playwright playwright;
    Browser browser;
    BrowserContext context;
    Page page;

    // ================================
    // 🚀 START BROWSER ONCE
    // ================================
    @BeforeAll
    void launchBrowser() throws IOException {

        // ensure video folder exists
        Files.createDirectories(Paths.get("test-results/videos"));

        playwright = Playwright.create();

        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions()
                        .setHeadless(true) // ✅ IMPORTANT for CI
                        .setArgs(Arrays.asList("--no-sandbox", "--no-notifications"))
        );
    }

    // ================================
    // 🎥 NEW CONTEXT PER TEST
    // ================================
    @BeforeEach
    void createContext(TestInfo testInfo) {

        context = browser.newContext(
                new Browser.NewContextOptions()
                        .setRecordVideoDir(Paths.get("test-results/videos"))
        );

        page = context.newPage();
    }

    // ================================
    // 📎 SAVE + ATTACH VIDEO
    // ================================
    @AfterEach
    void tearDown(TestInfo testInfo) throws Exception {

        Page videoPage = page;

        // ⚠️ THIS FINALIZES VIDEO
        context.close();

        // get video path
        Path videoPath = videoPage.video().path();

        // clean test name
        String safeName = testInfo.getDisplayName()
                .replaceAll("[^a-zA-Z0-9]", "_");

        Path target = Paths.get("test-results/videos/" + safeName + ".webm");

        Files.move(videoPath, target, StandardCopyOption.REPLACE_EXISTING);

        // 🔥 THIS makes it appear in Azure Attachments tab
        System.out.println(
                "##vso[task.addattachment type=Distributedtask.Core.Attachment;name="
                        + safeName + ";]" + target.toAbsolutePath()
        );
    }

    // ================================
    // 🧹 CLOSE BROWSER
    // ================================
    @AfterAll
    void closeBrowser() {
        browser.close();
        playwright.close();
    }

    // ================================
    // 🧪 TESTS
    // ================================
    @Test
    void shouldShowThePageTitle() {

        page.navigate("https://practicesoftwaretesting.com");
        page.waitForTimeout(3000);

        String title = page.title();
        Assertions.assertTrue(title.contains("Practice Software Testing"));
    }

    @Test
    void shouldSearchByKeyword() {

        page.navigate("https://practicesoftwaretesting.com");
        page.locator("[placeholder='Search']").fill("Pliers");
        page.waitForTimeout(3000);
        page.locator("button:has-text('Search')").click();

        int matchingSearchResults = page.locator(".card").count();
        Assertions.assertTrue(matchingSearchResults > 0);
    }
}
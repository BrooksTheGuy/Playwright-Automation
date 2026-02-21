package com.serenitydojo.playwright.core;

import com.microsoft.playwright.*;
import com.serenitydojo.playwright.config.ConfigManager;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.nio.file.*;
import java.util.Arrays;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class BaseTest {

    protected Playwright playwright;
    protected Browser browser;
    protected BrowserContext context;
    protected Page page;

    // ================================
    // 🚀 START BROWSER ONCE
    // ================================
    @BeforeAll
    void launchBrowser() throws IOException {

        Files.createDirectories(Paths.get("test-results/videos"));

        playwright = Playwright.create();

        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions()
                        .setHeadless(ConfigManager.getBoolean("headless"))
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

        context.setDefaultTimeout(ConfigManager.getInt("timeout"));
        context.setDefaultNavigationTimeout(ConfigManager.getInt("timeout"));

        page = context.newPage();


    }

    // ================================
    // 📎 SAVE VIDEO
    // ================================
    @AfterEach
    void tearDown(TestInfo testInfo) throws Exception {

        Page videoPage = page;

        context.close();

        if (videoPage.video() != null) {

            Path videoPath = videoPage.video().path();

            String safeName = testInfo.getDisplayName()
                    .replaceAll("[^a-zA-Z0-9]", "_");

            Path target = Paths.get("test-results/videos/" + safeName + ".webm");

            Files.move(videoPath, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    // ================================
    // 🧹 CLOSE BROWSER
    // ================================
    @AfterAll
    void closeBrowser() {
        browser.close();
        playwright.close();
    }
}
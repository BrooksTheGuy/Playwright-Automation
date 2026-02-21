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
        Files.createDirectories(Paths.get("test-results/traces"));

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

        if (ConfigManager.getBoolean("trace.enabled")) {
            context.tracing().start(
                    new Tracing.StartOptions()
                            .setScreenshots(true)
                            .setSnapshots(true)
                            .setSources(true)
            );
        }

    }

    // ================================
    // 📎 SAVE VIDEO
    // ================================
    @AfterEach
    void tearDown(TestInfo testInfo) throws Exception {

        Page videoPage = page;

        // 🔥 stop tracing first (if enabled)
        if (ConfigManager.getBoolean("trace.enabled")) {

            String safeName = testInfo.getDisplayName()
                    .replaceAll("[^a-zA-Z0-9]", "_");

            String timestamp = java.time.LocalDateTime.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));

            Path tracePath = Paths.get(
                    "test-results/traces/" + safeName + "_" + timestamp + ".zip"
            );

            context.tracing().stop(
                    new Tracing.StopOptions().setPath(tracePath)
            );
        }

        // ⚠️ THIS finalizes the video
        context.close();

        // 🎥 move video safely
        if (videoPage.video() != null) {

            Path videoPath = videoPage.video().path();

            String safeName = testInfo.getDisplayName()
                    .replaceAll("[^a-zA-Z0-9]", "_");

            String timestamp = java.time.LocalDateTime.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"));

            Path target = Paths.get(
                    "test-results/videos/" + safeName + "_" + timestamp + ".webm"
            );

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
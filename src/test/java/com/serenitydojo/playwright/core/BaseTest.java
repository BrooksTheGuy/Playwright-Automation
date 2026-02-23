package com.serenitydojo.playwright.core;

import com.microsoft.playwright.*;
import com.serenitydojo.playwright.config.ConfigManager;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class BaseTest {

    // ======================================
    // 🌍 GLOBAL (SAFE TO SHARE)
    // ======================================
    protected static Playwright playwright;
    protected static Browser browser;

    // ======================================
    // 🧵 THREAD-LOCAL (CRITICAL FOR PARALLEL)
    // ======================================
    private static final ThreadLocal<BrowserContext> contextThread = new ThreadLocal<>();
    private static final ThreadLocal<Page> pageThread = new ThreadLocal<>();

    // ======================================
    // 🚀 START BROWSER ONCE
    // ======================================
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

    // ======================================
    // 🎥 NEW CONTEXT PER TEST (THREAD SAFE)
    // ======================================
    @BeforeEach
    void createContext(TestInfo testInfo) {

        BrowserContext context = browser.newContext(
                new Browser.NewContextOptions()
                        .setRecordVideoDir(Paths.get("test-results/videos"))
        );

        context.setDefaultTimeout(ConfigManager.getInt("timeout"));
        context.setDefaultNavigationTimeout(ConfigManager.getInt("timeout"));

        Page page = context.newPage();

        // ✅ store per thread
        contextThread.set(context);
        pageThread.set(page);

        if (ConfigManager.getBoolean("trace.enabled")) {
            context.tracing().start(
                    new Tracing.StartOptions()
                            .setScreenshots(true)
                            .setSnapshots(true)
                            .setSources(true)
            );
        }
    }

    // ======================================
    // 📎 SAFE GETTERS (USE THESE IN TESTS)
    // ======================================
    protected Page getPage() {
        return pageThread.get();
    }

    protected BrowserContext getContext() {
        return contextThread.get();
    }

    // ======================================
    // 🧹 ENTERPRISE TEARDOWN (CRITICAL)
    // ======================================
    @AfterEach
    void tearDown(TestInfo testInfo) throws Exception {

        BrowserContext context = contextThread.get();
        Page page = pageThread.get();

        if (context == null) return;

        String safeName = testInfo.getDisplayName()
                .replaceAll("[^a-zA-Z0-9]", "_");

        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"));

        try {
            // 🔥 stop tracing first
            if (ConfigManager.getBoolean("trace.enabled")) {

                Path tracePath = Paths.get(
                        "test-results/traces/" + safeName + "_" + timestamp + ".zip"
                );

                context.tracing().stop(
                        new Tracing.StopOptions().setPath(tracePath)
                );
            }

        } finally {
            // ⚠️ THIS finalizes the video
            context.close();
        }

        // 🎥 move video AFTER context close
        try {
            if (page != null && page.video() != null) {

                Path videoPath = page.video().path();

                Path target = Paths.get(
                        "test-results/videos/" + safeName + "_" + timestamp + ".webm"
                );

                Files.move(videoPath, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception e) {
            System.out.println("⚠️ Video move skipped: " + e.getMessage());
        } finally {
            // 🧵 CRITICAL — prevent memory leaks
            contextThread.remove();
            pageThread.remove();
        }
    }

    // ======================================
    // 🧹 CLOSE BROWSER
    // ======================================
    @AfterAll
    void closeBrowser() {
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }
}
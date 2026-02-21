package com.serenitydojo.playwright;

import com.serenitydojo.playwright.config.ConfigManager;
import com.serenitydojo.playwright.core.BaseTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

public class ASimplePlaywrightTest extends BaseTest {

    @Test
    @Tag("smoke")
    void shouldShowThePageTitle() {

        page.navigate(ConfigManager.get("base.url"));

        String title = page.title();
        Assertions.assertTrue(title.contains("Practice Software Testing"));
    }

    @Test
    @Tag("regression")
    void shouldSearchByKeyword() {

        page.navigate(ConfigManager.get("base.url"));

        page.locator("[placeholder='Search']").fill("Pliers");
        page.locator("button:has-text('Search')").click();

        int matchingSearchResults = page.locator(".card").count();
        Assertions.assertTrue(matchingSearchResults > 0);
    }
}
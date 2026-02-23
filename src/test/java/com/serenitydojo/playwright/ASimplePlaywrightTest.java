package com.serenitydojo.playwright;

import com.serenitydojo.playwright.config.ConfigManager;
import com.serenitydojo.playwright.core.BaseTest;
import com.serenitydojo.playwright.pages.HomePage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

public class ASimplePlaywrightTest extends BaseTest {

    @Test
    @Tag("regression")
    void shouldShowThePageTitle() {

        HomePage homePage = new HomePage(getPage());
        homePage.navigateTo(ConfigManager.get("base.url"));

        Assertions.assertTrue(
                homePage.getPageTitle().contains("Practice Software Testing")
        );
    }

    //adding a comment
    @Test
    @Tag("regression")
    void shouldSearchByKeyword() {

        HomePage homePage = new HomePage(getPage());
        homePage.navigateTo(ConfigManager.get("base.url"));

        homePage.searchFor("Pliers");

        Assertions.assertTrue(
                homePage.getSearchResultCount() > 10
        );
    }
}
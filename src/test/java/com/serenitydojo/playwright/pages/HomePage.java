package com.serenitydojo.playwright.pages;

import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.Page;

public class HomePage {

    private final Page page;

    // ================================
    // 🔐 Locators (single source of truth)
    // ================================
    private final String searchInput = "[placeholder='Search']";
    private final String searchButton = "button:has-text('Search')";
    private final String productCards = ".card";

    public HomePage(Page page) {
        this.page = page;
    }

    // ================================
    // 🚀 Actions
    // ================================
    public void navigateTo(String url) {
        page.navigate(url);
        page.waitForLoadState(LoadState.NETWORKIDLE);
    }

    public void searchFor(String keyword) {
        page.locator(searchInput).fill(keyword);
        page.locator(searchButton).click();

        // wait specifically for results, not just network
        page.locator(productCards).first().waitFor();
    }

    // ================================
    // 🔍 Assertions helpers
    // ================================
    public int getSearchResultCount() {
        return page.locator(productCards).count();
    }

    public String getPageTitle() {
        return page.title();
    }
}
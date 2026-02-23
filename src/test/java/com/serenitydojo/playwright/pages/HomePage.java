package com.serenitydojo.playwright.pages;

import com.microsoft.playwright.Page;

public class HomePage {

    private final Page page;

    // ================================
    // 🔐 Locators (enterprise-safe)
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

        // ✅ rely on Playwright auto-wait + stable element
        page.locator(searchInput).waitFor();
    }

    public void searchFor(String keyword) {
        page.locator(searchInput).fill(keyword);
        page.locator(searchButton).click();

        // ✅ wait for real business signal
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
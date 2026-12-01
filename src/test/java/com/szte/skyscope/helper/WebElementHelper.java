package com.szte.skyscope.helper;

import com.microsoft.playwright.ElementHandle;
import com.microsoft.playwright.Frame;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.SelectOption;
import java.util.List;
import java.util.function.Consumer;

public class WebElementHelper {
  private final Page page;

  public WebElementHelper(Page page) {
    this.page = page;
  }

  public void fillInputField(String selector, String value) {
    page.waitForCondition(() -> findVisibleFrame(selector) != null);
    Frame frame = findVisibleFrame(selector);
    if (frame == null) {
      throw new IllegalStateException("Visible input not found for selector: " + selector);
    }
    frame.locator(selector).fill(value);
  }

  public void clickButton(String selector) {
    page.waitForLoadState(LoadState.DOMCONTENTLOADED);
    page.waitForCondition(() -> findVisibleLocator(selector) != null);
    Locator button = findVisibleLocator(selector);
    if (button == null) {
      throw new IllegalStateException("Visible button not found for selector: " + selector);
    }
    button.click();
  }

  public void clickAllButton(String selector) {
    waitForElementToBeVisible(selector);
    page.querySelectorAll(selector).forEach(ElementHandle::click);
  }

  public void waitForGivenNumberOfElements(String selector, int numberOfElements) {
    page.waitForCondition(() -> page.querySelectorAll(selector).size() < numberOfElements);
  }

  public void checkCheckboxById(String selector) {
    page.check(selector);
  }

  public boolean isElementDisplayed(String selector) {
    page.waitForLoadState(LoadState.NETWORKIDLE);
    return page.isVisible(selector);
  }

  public void waitForTextInElement(String selector, String text) {
    page.waitForCondition(() -> page.isVisible(selector + ":has-text('" + text + "')"));
  }

  public List<String> getElementsTextInList(String selector) {
    page.waitForLoadState(LoadState.NETWORKIDLE);
    return page.querySelectorAll(selector).stream().map(ElementHandle::innerText).toList();
  }

  public void waitForElementToBeVisible(String selector) {
    page.waitForCondition(() -> page.isVisible(selector));
  }

  public void fillAllinputFieldsByLocator(String selector, String value) {
    page.waitForLoadState(LoadState.DOMCONTENTLOADED);
    page.querySelectorAll(selector).forEach(e -> e.fill(value));
  }

  public boolean isTextVisibleInElement(String selector, String text) {
    page.waitForLoadState(LoadState.NETWORKIDLE);
    return page.querySelector(selector).innerText().contains(text);
  }

  public void selectOptionFromAllDropDownsByValue(String selector, String value) {
    selectOptionFromAllDropDowns(selector, dropdown -> dropdown.selectOption(value));
  }

  public void selectOptionFromAllDropDownsByLabel(String selector, String label) {
    selectOptionFromAllDropDowns(
        selector, dropdown -> dropdown.selectOption(new SelectOption().setLabel(label)));
  }

  public String getValueOfAnAttribute(String selector, String attribute) {
    waitForElementToBeVisible(selector);
    return page.getAttribute(selector, attribute);
  }

  public String getFirstNotDefaultValueOfAnSelectOption(String selector) {
    return page.locator(selector)
        .locator("option[value]:not([value=''])")
        .first()
        .getAttribute("value");
  }

  public List<ElementHandle> getElementsBySelector(String selector) {
    return page.querySelectorAll(selector);
  }

  public void checkCheckbox(String selector) {
    page.check(selector);
  }

  private void selectOptionFromAllDropDowns(String selector, Consumer<Locator> select) {
    page.waitForCondition(() -> findVisibleFrame(selector) != null);
    Frame frame = findVisibleFrame(selector);
    if (frame == null) {
      throw new IllegalStateException("Visible dropdown not found for selector: " + selector);
    }
    frame.locator(selector).all().stream()
            .filter(Locator::isVisible)
            .forEach(select);
  }

  private Frame findVisibleFrame(String selector) {
    return page.frames().stream()
            .filter(frame -> frame.locator(selector).all().stream().anyMatch(Locator::isVisible))
            .findFirst()
            .orElse(null);
  }

  private Locator findVisibleLocator(String selector) {
    return page.frames().stream()
            .flatMap(frame -> frame.locator(selector).all().stream())
            .filter(Locator::isVisible)
            .findFirst()
            .orElse(null);
  }
}

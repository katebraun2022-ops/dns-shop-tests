package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.Select;

/**
 * Page Object — Страница оформления заказа (Checkout).
 *
 * DNS не требует авторизации через SMS для оформления заказа.
 * Пользователь вводит данные как гость.
 *
 * Шаги оформления:
 * 1. Выбор способа получения (самовывоз / доставка)
 * 2. Контактные данные
 * 3. Подтверждение
 */
public class CheckoutPage extends BasePage {

    // ===== Способ получения =====

    @FindBy(css = "input[value='self'], label[for*='pickup'], button[data-tab='pickup']")
    private WebElement pickupOption;

    @FindBy(css = "input[value='delivery'], label[for*='delivery'], button[data-tab='delivery']")
    private WebElement deliveryOption;

    // ===== Контактные данные =====

    @FindBy(css = "input[name='name'], input[placeholder*='мя'], input[data-field='name']")
    private WebElement nameInput;

    @FindBy(css = "input[name='phone'], input[type='tel'], input[placeholder*='елефон']")
    private WebElement phoneInput;

    @FindBy(css = "input[name='email'], input[type='email'], input[placeholder*='mail']")
    private WebElement emailInput;

    // ===== Итоги =====

    @FindBy(css = ".checkout-total__price, .order-summary__total, .checkout-summary__price")
    private WebElement orderTotal;

    @FindBy(css = ".checkout-product, .checkout-item, .order-product-item")
    private WebElement checkoutItem;

    // ===== Кнопка подтверждения =====

    @FindBy(css = "button.checkout-submit, button[data-role='checkout-submit'], " +
                  "button[type='submit'].checkout-btn")
    private WebElement submitOrderButton;

    // ===== Конструктор =====

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    // ===== Методы =====

    public boolean isOnCheckoutPage() {
        String url = driver.getCurrentUrl();
        return url.contains("checkout") || url.contains("order") || url.contains("make-order");
    }

    public String getOrderTotal() {
        try {
            return getText(wait.waitForVisible(
                    By.cssSelector(".checkout-total__price, .order-summary__total, " +
                                   ".checkout-summary__price, .buy-checkout__total")));
        } catch (Exception e) {
            log.warn("Не удалось получить итоговую сумму заказа: {}", e.getMessage());
            return "0";
        }
    }

    /** Выбрать самовывоз */
    public CheckoutPage selectPickup() {
        log.info("Выбираем способ получения: самовывоз");
        try {
            By pickupLocator = By.cssSelector(
                    "input[value='self'], label[for*='pickup'], " +
                    "button[data-tab='pickup'], .delivery-type__pickup");
            WebElement pickup = wait.waitForClickable(pickupLocator);
            wait.scrollToElement(pickup);
            pickup.click();
            wait.sleep(500);
        } catch (Exception e) {
            log.warn("Не удалось выбрать самовывоз: {}", e.getMessage());
        }
        return this;
    }

    /** Заполнить контактные данные */
    public CheckoutPage fillContactInfo(String name, String phone, String email) {
        log.info("Заполняем контактные данные: {}, {}", name, phone);

        fillField("input[name='name'], input[placeholder*='мя'], " +
                  "input[data-field='name'], #customerName", name);

        fillField("input[name='phone'], input[type='tel'], " +
                  "input[placeholder*='елефон'], #customerPhone", phone);

        if (email != null && !email.isEmpty()) {
            fillField("input[name='email'], input[type='email'], " +
                      "input[placeholder*='mail'], #customerEmail", email);
        }

        return this;
    }

    private void fillField(String cssSelector, String value) {
        try {
            WebElement field = wait.waitForVisible(By.cssSelector(cssSelector));
            wait.scrollToElement(field);
            field.clear();
            field.sendKeys(value);
            wait.sleep(200);
        } catch (Exception e) {
            log.warn("Не удалось заполнить поле '{}': {}", cssSelector, e.getMessage());
        }
    }

    /**
     * Проверить, что на странице отображается товар из корзины.
     */
    public boolean hasItemsToCheckout() {
        By itemsLocator = By.cssSelector(
                ".checkout-product, .checkout-item, " +
                ".order-product-item, .checkout-goods__item");
        return !driver.findElements(itemsLocator).isEmpty();
    }

    /**
     * Получить страницу заголовок / подтверждение.
     * Только убеждаемся, что мы попали на страницу checkout — заказ не подтверждаем.
     */
    public String getPageHeading() {
        try {
            return getText(wait.waitForVisible(
                    By.cssSelector("h1, .checkout-title, .page-title")));
        } catch (Exception e) {
            return driver.getTitle();
        }
    }

    @Override
    public boolean isLoaded() {
        return isOnCheckoutPage();
    }
}

package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

/**
 * Page Object — Страница корзины.
 *
 * Отвечает за:
 * - Проверку состава корзины
 * - Изменение количества товаров
 * - Удаление товаров
 * - Переход к оформлению заказа
 */
public class CartPage extends BasePage {

    // ===== Товары в корзине =====

    @FindBy(css = ".cart-item, .order-card__item, div[data-role='cart-item']")
    private List<WebElement> cartItems;

    @FindBy(css = ".cart-item__name, .cart-product__name")
    private List<WebElement> itemNames;

    @FindBy(css = ".cart-item__price, .cart-product__price, .price-block__price")
    private List<WebElement> itemPrices;

    // ===== Итоговая сумма =====

    @FindBy(css = ".cart-total__price, .order-total__price, .total-price")
    private WebElement totalPrice;

    @FindBy(css = ".cart-total__count, .cart-summary__count")
    private WebElement totalCount;

    // ===== Кнопки управления =====

    @FindBy(css = "button.cart-item__remove, button[data-role='remove-item'], .cart-product__remove")
    private List<WebElement> removeButtons;

    @FindBy(css = "a.cart-buy-btn, button.cart-summary__checkout, a[href*='checkout'], button[data-role='checkout']")
    private WebElement checkoutButton;

    // ===== Сообщение о пустой корзине =====

    @FindBy(css = ".cart-empty, .cart__empty, .empty-cart")
    private WebElement emptyCartMessage;

    // ===== Конструктор =====

    public CartPage(WebDriver driver) {
        super(driver);
    }

    // ===== Методы получения данных =====

    public boolean isCartEmpty() {
        try {
            return wait.isElementPresent(
                    By.cssSelector(".cart-empty, .cart__empty, .empty-cart"))
                    || getCartItemCount() == 0;
        } catch (Exception e) {
            return true;
        }
    }

    public int getCartItemCount() {
        try {
            List<WebElement> items = driver.findElements(
                    By.cssSelector(".cart-item, .order-card__item, div[data-role='cart-item']"));
            return items.size();
        } catch (Exception e) {
            return 0;
        }
    }

    public String getTotalPrice() {
        try {
            return getText(wait.waitForVisible(
                    By.cssSelector(".cart-total__price, .order-total__price, " +
                                   ".total-price, .cart-summary__total-price")));
        } catch (Exception e) {
            log.warn("Не удалось получить итоговую сумму: {}", e.getMessage());
            return "0";
        }
    }

    public String getFirstItemName() {
        try {
            List<WebElement> names = wait.waitForAllVisible(
                    By.cssSelector(".cart-item__name a, .cart-product__name a, " +
                                   ".order-card__name, .cart-item__title"));
            return names.isEmpty() ? "" : getText(names.get(0));
        } catch (Exception e) {
            log.warn("Не удалось получить название товара в корзине: {}", e.getMessage());
            return "";
        }
    }

    public boolean isProductInCart(String productNamePart) {
        try {
            By itemsLocator = By.cssSelector(
                    ".cart-item__name, .cart-product__name, .order-card__name, .cart-item__title");
            List<WebElement> items = driver.findElements(itemsLocator);
            return items.stream()
                    .anyMatch(el -> getText(el).toLowerCase()
                            .contains(productNamePart.toLowerCase()));
        } catch (Exception e) {
            return false;
        }
    }

    // ===== Управление корзиной =====

    /** Удалить первый товар из корзины */
    public CartPage removeFirstItem() {
        log.info("Удаляем первый товар из корзины");
        try {
            By removeLocator = By.cssSelector(
                    "button.cart-item__remove, button[data-role='remove-item'], " +
                    ".cart-product__remove, button[aria-label*='удалить'], " +
                    "button[aria-label*='Удалить']");

            List<WebElement> removeButtons = driver.findElements(removeLocator);
            if (!removeButtons.isEmpty()) {
                removeButtons.get(0).click();
                wait.sleep(800);
                // Подтверждение удаления если нужно
                confirmRemoveIfNeeded();
            }
        } catch (Exception e) {
            log.warn("Не удалось удалить товар: {}", e.getMessage());
        }
        return this;
    }

    private void confirmRemoveIfNeeded() {
        try {
            By confirmLocator = By.cssSelector(
                    "button[data-role='confirm-remove'], .confirm-dialog__ok, " +
                    "button.dialog-confirm__ok");
            if (wait.isElementPresent(confirmLocator)) {
                driver.findElement(confirmLocator).click();
                wait.sleep(500);
            }
        } catch (Exception ignored) {}
    }

    // ===== Переход к оформлению =====

    /**
     * Перейти к оформлению заказа.
     * Это ключевой шаг бизнес-пути (checkout flow).
     */
    public CheckoutPage proceedToCheckout() {
        log.info("Переходим к оформлению заказа");

        By checkoutLocator = By.cssSelector(
                "a.cart-buy-btn, " +
                "button.cart-summary__checkout, " +
                "a[href*='checkout'], " +
                "button[data-role='checkout'], " +
                ".cart-order-btn a, " +
                "a.cart-order__checkout-btn");

        WebElement btn = wait.waitForClickable(checkoutLocator);
        wait.scrollToElement(btn);
        btn.click();

        wait.waitForPageLoad();
        wait.sleep(1000);
        return new CheckoutPage(driver);
    }

    /** Открыть страницу корзины напрямую */
    public CartPage open() {
        driver.get(config.getBaseUrl() + "/cart/");
        wait.waitForPageLoad();
        return this;
    }

    @Override
    public boolean isLoaded() {
        return driver.getCurrentUrl().contains("/cart")
                || driver.getCurrentUrl().contains("basket");
    }
}

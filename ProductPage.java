package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Page Object — Страница карточки товара.
 *
 * Отвечает за:
 * - Получение информации о товаре (название, цена, характеристики)
 * - Добавление в корзину
 * - Добавление в избранное
 * - Проверку наличия
 */
public class ProductPage extends BasePage {

    // ===== Основная информация =====

    @FindBy(css = "h1.product-card-top__title, h1.page-title")
    private WebElement productTitle;

    @FindBy(css = ".product-buy__price, .price-block__price, .product-card-top__price-current")
    private WebElement productPrice;

    @FindBy(css = ".product-buy__available, .availability-label")
    private WebElement availabilityLabel;

    // ===== Кнопки действий =====

    @FindBy(css = "button[data-role='add-to-cart'], .product-buy__btn-cart, button.btn-cart")
    private WebElement addToCartButton;

    @FindBy(css = "button[data-role='add-to-wishlist'], .product-wish-btn, button.wishlist-btn")
    private WebElement addToWishlistButton;

    // ===== Вкладка характеристик =====

    @FindBy(css = "a[href*='characteristics'], button[data-tab='characteristics'], a.product-info-nav__item--specifications")
    private WebElement characteristicsTab;

    // ===== Изображения =====

    @FindBy(css = ".product-images__main img, .product-card-top__image img")
    private WebElement mainProductImage;

    // ===== Конструктор =====

    public ProductPage(WebDriver driver) {
        super(driver);
    }

    // ===== Методы получения данных =====

    public String getProductTitle() {
        try {
            return getText(wait.waitForVisible(
                    By.cssSelector("h1.product-card-top__title, h1.page-title, h1")));
        } catch (Exception e) {
            log.warn("Не удалось получить название товара: {}", e.getMessage());
            return "";
        }
    }

    public String getProductPrice() {
        try {
            return getText(wait.waitForVisible(
                    By.cssSelector(".product-buy__price, .price-block__price, " +
                                   ".product-card-top__price-current, .buy-block__price")));
        } catch (Exception e) {
            log.warn("Не удалось получить цену товара: {}", e.getMessage());
            return "0";
        }
    }

    public boolean isAvailable() {
        try {
            String text = getAvailabilityText().toLowerCase();
            return text.contains("в наличии") || text.contains("доступен") || text.contains("купить");
        } catch (Exception e) {
            // Если кнопка "Купить" активна — товар в наличии
            return isAddToCartButtonEnabled();
        }
    }

    public String getAvailabilityText() {
        try {
            return getText(wait.waitForVisible(
                    By.cssSelector(".product-buy__available, .availability-label, " +
                                   ".product-card-top__status")));
        } catch (Exception e) {
            return "";
        }
    }

    public boolean isAddToCartButtonEnabled() {
        try {
            WebElement btn = driver.findElement(
                    By.cssSelector("button[data-role='add-to-cart'], .product-buy__btn-cart, " +
                                   "button.btn-cart, .buy-block__btn-buy"));
            return btn.isEnabled() && btn.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // ===== Добавление в корзину =====

    /**
     * Добавить товар в корзину.
     * Возвращает CartPage для продолжения бизнес-процесса.
     */
    public CartPage addToCart() {
        log.info("Добавляем товар в корзину: {}", getProductTitle());

        By addToCartLocator = By.cssSelector(
                "button[data-role='add-to-cart'], " +
                ".product-buy__btn-cart, " +
                "button.btn-cart, " +
                ".buy-block__btn-buy, " +
                "button[data-id='buy-button']");

        WebElement buyButton = wait.waitForClickable(addToCartLocator);
        wait.scrollToElement(buyButton);
        buyButton.click();

        log.info("Кнопка 'Купить' нажата");

        // Ждём подтверждения добавления в корзину
        handleCartConfirmationDialog();

        return new CartPage(driver);
    }

    /**
     * Обработать возможное диалоговое окно после добавления в корзину.
     * Если появилось предложение "Перейти в корзину" — закрываем или переходим.
     */
    private void handleCartConfirmationDialog() {
        wait.sleep(1500);

        try {
            // Диалог "Товар добавлен в корзину" с кнопкой перехода
            By goToCartLocator = By.cssSelector(
                    ".cart-dialog__btn-cart, " +
                    "a[href*='/cart/'], " +
                    "button[data-role='cart-dialog-go-to-cart']");

            if (wait.isElementPresent(goToCartLocator)) {
                WebElement goToCartBtn = driver.findElement(goToCartLocator);
                log.info("Переходим в корзину через диалог подтверждения");
                goToCartBtn.click();
                wait.waitForPageLoad();
                return;
            }

            // Иначе — кнопка могла поменять текст на "В корзине"
            By inCartLocator = By.cssSelector(
                    "button.btn-cart--in-cart, " +
                    "button[data-role='in-cart']");

            if (wait.isElementPresent(inCartLocator)) {
                log.info("Товар уже в корзине, переходим напрямую");
                driver.get(config.getBaseUrl() + "/cart/");
                wait.waitForPageLoad();
            }

        } catch (Exception e) {
            log.debug("Диалог корзины не появился, переходим по URL: {}", e.getMessage());
            driver.get(config.getBaseUrl() + "/cart/");
            wait.waitForPageLoad();
        }
    }

    /** Открыть вкладку "Характеристики" */
    public ProductPage openCharacteristicsTab() {
        log.info("Открываем вкладку 'Характеристики'");
        try {
            By charTabLocator = By.cssSelector(
                    "a[href*='characteristics'], " +
                    "button[data-tab='characteristics'], " +
                    "a.product-info-nav__item--specifications, " +
                    "li.product-tabs__item a[href*='specification']");

            WebElement tab = wait.waitForClickable(charTabLocator);
            wait.scrollToElement(tab);
            tab.click();
            wait.sleep(500);
        } catch (Exception e) {
            log.warn("Вкладка характеристик недоступна: {}", e.getMessage());
        }
        return this;
    }

    @Override
    public boolean isLoaded() {
        return driver.getCurrentUrl().contains("dns-shop.ru")
                && !getProductTitle().isEmpty();
    }
}

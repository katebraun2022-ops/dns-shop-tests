package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import utils.ConfigReader;

/**
 * Page Object — Главная страница dns-shop.ru
 *
 * Отвечает за:
 * - Переход на сайт
 * - Закрытие всплывающих окон (регион, куки)
 * - Поиск по каталогу
 * - Навигация в раздел Ноутбуки
 */
public class HomePage extends BasePage {

    // ===== Локаторы =====

    @FindBy(css = "button[data-id='city-dialog']")
    private WebElement cityConfirmButton;

    @FindBy(css = ".cookie-warning__button, button[data-ignore='cookie']")
    private WebElement cookieAcceptButton;

    @FindBy(css = "button.ui-dialog-close, .modal-wrapper button.close")
    private WebElement popupCloseButton;

    @FindBy(css = "input.header-search__input, input[placeholder*='Поиск']")
    private WebElement searchInput;

    @FindBy(css = "button.header-search__button, button[type='submit'].header-search__button")
    private WebElement searchButton;

    @FindBy(css = "a.header-catalog__button, button.header-catalog__button")
    private WebElement catalogButton;

    @FindBy(css = ".header-cart__button, a[data-role='cart']")
    private WebElement cartButton;

    @FindBy(css = ".header-logo a, a.header-logo")
    private WebElement logo;

    // ===== Конструктор =====

    public HomePage(WebDriver driver) {
        super(driver);
    }

    // ===== Действия =====

    /** Открыть главную страницу */
    public HomePage open() {
        String url = config.getBaseUrl();
        log.info("Переход на главную страницу: {}", url);
        driver.get(url);
        wait.waitForPageLoad();
        handlePopups();
        return this;
    }

    /** Обработать возможные всплывающие окна */
    public void handlePopups() {
        // Подтверждение города (Москва)
        try {
            if (wait.isElementPresent(
                    org.openqa.selenium.By.cssSelector("button[data-id='city-dialog']"))) {
                log.info("Закрываем диалог выбора города");
                wait.waitForClickable(cityConfirmButton).click();
                wait.sleep(500);
            }
        } catch (Exception e) {
            log.debug("Диалог города не появился: {}", e.getMessage());
        }

        // Принятие куки
        try {
            if (wait.isElementPresent(
                    org.openqa.selenium.By.cssSelector(".cookie-warning__button"))) {
                log.info("Принимаем куки");
                wait.waitForClickable(cookieAcceptButton).click();
                wait.sleep(300);
            }
        } catch (Exception e) {
            log.debug("Баннер куки не появился: {}", e.getMessage());
        }
    }

    /** Перейти в каталог ноутбуков напрямую по URL */
    public CatalogPage goToLaptopCatalog() {
        String laptopUrl = config.getCategoryUrl();
        log.info("Переход в каталог ноутбуков: {}", laptopUrl);
        driver.get(laptopUrl);
        wait.waitForPageLoad();
        return new CatalogPage(driver);
    }

    /** Выполнить поиск */
    public CatalogPage search(String query) {
        log.info("Поиск: {}", query);
        wait.waitForClickable(searchInput).click();
        searchInput.clear();
        searchInput.sendKeys(query);
        wait.waitForClickable(searchButton).click();
        wait.waitForPageLoad();
        return new CatalogPage(driver);
    }

    /** Перейти в корзину */
    public CartPage goToCart() {
        log.info("Переход в корзину");
        wait.waitForClickable(cartButton).click();
        wait.waitForPageLoad();
        return new CartPage(driver);
    }

    @Override
    public boolean isLoaded() {
        return driver.getCurrentUrl().contains("dns-shop.ru")
                && wait.isElementPresent(
                        org.openqa.selenium.By.cssSelector(".header-logo a, a.header-logo"));
    }
}

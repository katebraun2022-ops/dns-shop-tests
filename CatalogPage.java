package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

/**
 * Page Object — Страница каталога товаров с фильтрами.
 *
 * Реализует следующие фильтры:
 * 1. Бренд (ASUS)
 * 2. Цена (мин / макс)
 * 3. Объём RAM (16 ГБ)
 * 4. Операционная система (Windows 11)
 * 5. Сортировка по цене
 */
public class CatalogPage extends BasePage {

    // ===== Хедер и хлебные крошки =====

    @FindBy(css = "h1.subcategory-title, h1.catalog-title")
    private WebElement pageHeading;

    // ===== Фильтры — ценовой диапазон =====

    @FindBy(css = "input[data-role='filter-price-min'], input.filter__price-from")
    private WebElement priceMinInput;

    @FindBy(css = "input[data-role='filter-price-max'], input.filter__price-to")
    private WebElement priceMaxInput;

    @FindBy(css = "button.filter__apply-btn, button[data-role='filter-price-apply']")
    private WebElement applyPriceButton;

    // ===== Список товаров =====

    @FindBy(css = "div.catalog-product, article.catalog-product")
    private List<WebElement> productCards;

    @FindBy(css = ".products-count, .subcategory-count")
    private WebElement productsCount;

    // ===== Сортировка =====

    @FindBy(css = "select.sort-select, .sort-bar select")
    private WebElement sortSelect;

    // ===== Пагинация =====

    @FindBy(css = "a.pagination-widget__item-link--next, li.pagination__item--next a")
    private WebElement nextPageButton;

    // ===== Конструктор =====

    public CatalogPage(WebDriver driver) {
        super(driver);
    }

    // ===== Фильтр по бренду =====

    /**
     * Применить фильтр бренда.
     * Ищет чекбокс или ссылку с нужным текстом в блоке фильтров.
     */
    public CatalogPage filterByBrand(String brand) {
        log.info("Применяем фильтр бренда: {}", brand);

        // Попытка найти чекбокс бренда по тексту
        try {
            // Раскрыть блок "Производитель" если он свёрнут
            expandFilterSection("Производитель");

            // Найти чекбокс/ссылку с нужным брендом
            By brandLocator = By.xpath(
                    "//div[contains(@class,'filter')]//span[normalize-space()='" + brand + "']" +
                    " | //div[contains(@class,'filter')]//label[contains(.,'" + brand + "')]");

            WebElement brandElement = wait.waitForClickable(brandLocator);
            wait.scrollToElement(brandElement);
            brandElement.click();

            wait.waitForPageLoad();
            wait.sleep(1000); // Ждём обновления результатов
            log.info("Фильтр бренда '{}' применён", brand);

        } catch (Exception e) {
            log.warn("Не удалось применить фильтр бренда '{}': {}", brand, e.getMessage());
        }
        return this;
    }

    // ===== Фильтр по цене =====

    public CatalogPage filterByPrice(String minPrice, String maxPrice) {
        log.info("Применяем фильтр цены: {} — {}", minPrice, maxPrice);
        try {
            // Поле "от"
            if (!minPrice.isEmpty()) {
                WebElement minField = wait.waitForVisible(
                        By.cssSelector("input[data-role='filter-price-min'], input.filter__price-from, input[placeholder='от']"));
                wait.scrollToElement(minField);
                minField.clear();
                minField.sendKeys(minPrice);
                wait.sleep(300);
            }

            // Поле "до"
            if (!maxPrice.isEmpty()) {
                WebElement maxField = wait.waitForVisible(
                        By.cssSelector("input[data-role='filter-price-max'], input.filter__price-to, input[placeholder='до']"));
                maxField.clear();
                maxField.sendKeys(maxPrice);
                wait.sleep(300);
            }

            // Применить
            try {
                WebElement applyBtn = driver.findElement(
                        By.cssSelector("button.filter__apply-btn, button[data-role='filter-price-apply']"));
                applyBtn.click();
            } catch (Exception e) {
                // На некоторых версиях сайта применение по нажатию Enter
                priceMaxInput.sendKeys(org.openqa.selenium.Keys.ENTER);
            }

            wait.waitForPageLoad();
            wait.sleep(1000);
            log.info("Фильтр цены применён: {} — {}", minPrice, maxPrice);

        } catch (Exception e) {
            log.warn("Не удалось применить фильтр цены: {}", e.getMessage());
        }
        return this;
    }

    // ===== Фильтр по RAM =====

    public CatalogPage filterByRam(String ramValue) {
        log.info("Применяем фильтр RAM: {} ГБ", ramValue);
        try {
            expandFilterSection("Объём оперативной памяти");

            By ramLocator = By.xpath(
                    "//div[contains(@class,'filter')]" +
                    "//span[contains(normalize-space(),'" + ramValue + " ГБ')]" +
                    " | //label[contains(.,'" + ramValue + " ГБ')]");

            WebElement ramElement = wait.waitForClickable(ramLocator);
            wait.scrollToElement(ramElement);
            ramElement.click();

            wait.waitForPageLoad();
            wait.sleep(1000);
            log.info("Фильтр RAM '{}' применён", ramValue);

        } catch (Exception e) {
            log.warn("Не удалось применить фильтр RAM '{}': {}", ramValue, e.getMessage());
        }
        return this;
    }

    // ===== Фильтр по ОС =====

    public CatalogPage filterByOs(String osName) {
        log.info("Применяем фильтр ОС: {}", osName);
        try {
            expandFilterSection("Операционная система");

            By osLocator = By.xpath(
                    "//div[contains(@class,'filter')]" +
                    "//span[contains(normalize-space(),'" + osName + "')]" +
                    " | //label[contains(.,'" + osName + "')]");

            WebElement osElement = wait.waitForClickable(osLocator);
            wait.scrollToElement(osElement);
            osElement.click();

            wait.waitForPageLoad();
            wait.sleep(1000);
            log.info("Фильтр ОС '{}' применён", osName);

        } catch (Exception e) {
            log.warn("Не удалось применить фильтр ОС '{}': {}", osName, e.getMessage());
        }
        return this;
    }

    // ===== Сортировка =====

    /** Сортировать по цене (по возрастанию) */
    public CatalogPage sortByPriceAsc() {
        log.info("Сортировка: по возрастанию цены");
        try {
            // Ищем кнопку сортировки
            By sortByPriceLocator = By.xpath(
                    "//a[contains(@href,'order=1') or contains(text(),'по цене')]" +
                    " | //button[contains(text(),'по цене')]");

            if (wait.isElementPresent(sortByPriceLocator)) {
                WebElement sortBtn = driver.findElement(sortByPriceLocator);
                wait.scrollToElement(sortBtn);
                sortBtn.click();
                wait.waitForPageLoad();
                wait.sleep(800);
            }
        } catch (Exception e) {
            log.warn("Сортировка недоступна: {}", e.getMessage());
        }
        return this;
    }

    // ===== Работа с карточками товаров =====

    /** Получить список всех карточек товаров на странице */
    public List<WebElement> getProductCards() {
        try {
            return wait.waitForAllVisible(
                    By.cssSelector("div.catalog-product, article.catalog-product, " +
                                   "div.product-card, .catalog-grid__item"));
        } catch (Exception e) {
            log.warn("Список товаров не найден: {}", e.getMessage());
            return List.of();
        }
    }

    /** Открыть первый товар из списка */
    public ProductPage openFirstProduct() {
        log.info("Открываем первый товар в каталоге");
        List<WebElement> cards = getProductCards();

        if (cards.isEmpty()) {
            throw new RuntimeException("Нет товаров в каталоге после применения фильтров!");
        }

        WebElement firstCard = cards.get(0);
        wait.scrollToElement(firstCard);

        // Найти ссылку на товар внутри карточки
        WebElement productLink = firstCard.findElement(
                By.cssSelector("a.catalog-product__name, a.product-card__name, a[data-role='product']"));

        String productName = productLink.getText();
        log.info("Выбранный товар: {}", productName);
        productLink.click();

        wait.waitForPageLoad();
        return new ProductPage(driver);
    }

    /** Получить количество найденных товаров */
    public String getProductsCountText() {
        try {
            return getText(wait.waitForVisible(
                    By.cssSelector(".products-count, .subcategory-count, .catalog-heading__count")));
        } catch (Exception e) {
            return "неизвестно";
        }
    }

    // ===== Вспомогательные методы =====

    /** Раскрыть секцию фильтра если она свёрнута */
    private void expandFilterSection(String sectionName) {
        try {
            By sectionLocator = By.xpath(
                    "//div[contains(@class,'filter-group') or contains(@class,'filter__section')]" +
                    "//span[contains(normalize-space(),'" + sectionName + "')]" +
                    "/ancestor::div[contains(@class,'filter-group') or contains(@class,'filter__section')]");

            List<WebElement> sections = driver.findElements(sectionLocator);
            if (!sections.isEmpty()) {
                WebElement section = sections.get(0);
                // Если секция свёрнута (aria-expanded=false), кликнуть на заголовок
                String expanded = section.getAttribute("aria-expanded");
                if ("false".equals(expanded)) {
                    WebElement header = section.findElement(
                            By.cssSelector(".filter-group__title, .filter__title"));
                    wait.jsClick(header);
                    wait.sleep(400);
                }
            }
        } catch (Exception e) {
            log.debug("Не удалось развернуть секцию '{}': {}", sectionName, e.getMessage());
        }
    }

    @Override
    public boolean isLoaded() {
        return driver.getCurrentUrl().contains("dns-shop.ru/catalog")
                && !getProductCards().isEmpty();
    }
}

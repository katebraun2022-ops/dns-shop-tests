package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utils.ConfigReader;
import utils.WaitUtils;

/**
 * Базовый класс для всех Page Object.
 *
 * Принципы ООП:
 * - Инкапсуляция: driver и wait скрыты от внешних классов
 * - Наследование: все Page Object расширяют этот класс
 * - Полиморфизм: каждая страница переопределяет isLoaded()
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WaitUtils wait;
    protected final ConfigReader config;
    protected final Logger log;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
        this.config = ConfigReader.getInstance();
        this.log = LoggerFactory.getLogger(this.getClass());

        // Инициализация @FindBy аннотаций
        PageFactory.initElements(driver, this);
    }

    /**
     * Проверить, что страница корректно загружена.
     * Каждый Page Object реализует свою проверку.
     */
    public abstract boolean isLoaded();

    /** Получить заголовок текущей страницы */
    public String getPageTitle() {
        return driver.getTitle();
    }

    /** Получить текущий URL */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /** Безопасно получить текст элемента */
    protected String getText(WebElement element) {
        try {
            return element.getText().trim();
        } catch (Exception e) {
            log.warn("Не удалось получить текст элемента: {}", e.getMessage());
            return "";
        }
    }

    /** Скролл страницы вниз */
    protected void scrollDown(int pixels) {
        org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) driver;
        js.executeScript("window.scrollBy(0, " + pixels + ");");
        wait.sleep(300);
    }
}

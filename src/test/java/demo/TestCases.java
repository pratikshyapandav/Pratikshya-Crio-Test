package demo;

import demo.utils.ExcelDataProvider;
import demo.wrappers.Wrappers;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.List;
import java.util.logging.Level;

public class TestCases extends ExcelDataProvider {

    ChromeDriver driver;

    @BeforeTest
    public void startBrowser() {

        System.setProperty(
                "java.util.logging.config.file",
                "logging.properties"
        );

        ChromeOptions options = new ChromeOptions();

        LoggingPreferences logs = new LoggingPreferences();
        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);

        options.setCapability("goog:loggingPrefs", logs);
        options.addArguments("--remote-allow-origins=*");

        System.setProperty(
                ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY,
                "build/chromedriver.log"
        );

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
    }

    @Test
    public void testCase01() {

        driver.get("https://www.youtube.com/");

        Wrappers.waitForPageLoad(driver);

        SoftAssert softAssert = new SoftAssert();

        softAssert.assertEquals(
                driver.getCurrentUrl(),
                "https://www.youtube.com/"
        );

        By about = By.xpath(
                "//a[contains(@href,'/about')]"
        );

        while (!Wrappers.isDisplayed(driver, about)) {
            Wrappers.scrollDown(driver);
        }

        Wrappers.click(driver, about);

        Wrappers.waitForPageLoad(driver);

        List<WebElement> messages = driver.findElements(
                By.xpath("//main//*[self::h1 or self::p]")
        );

        if (!messages.isEmpty()) {
            System.out.println(messages.get(0).getText());
        }

        softAssert.assertTrue(
                driver.getCurrentUrl().contains("about")
        );

        softAssert.assertAll();
    }

    @Test
    public void testCase02() {

        driver.get("https://www.youtube.com/movies");

        Wrappers.waitForPageLoad(driver);

        SoftAssert softAssert = new SoftAssert();

        By movieCards = By.xpath(
                "//*[contains(@class,'movie')]"
        );

        List<WebElement> movies =
                driver.findElements(movieCards);

        if (movies.isEmpty()) {
            movies = driver.findElements(
                    By.xpath(
                            "//*[contains(@class,'ytd-movie')]"
                    )
            );
        }

        if (movies.isEmpty()) {
            movies = driver.findElements(
                    By.xpath(
                            "//a[contains(@href,'/watch')]"
                    )
            );
        }

        softAssert.assertTrue(
                !movies.isEmpty(),
                "No movie cards found on Movies page"
        );

        if (!movies.isEmpty()) {

            WebElement rightMostMovie =
                    movies.get(movies.size() - 1);

            Wrappers.scrollToElement(
                    driver,
                    rightMostMovie
            );

            String movieText =
                    rightMostMovie.getText();

            if (movieText.isEmpty()) {

                WebElement parent =
                        rightMostMovie.findElement(
                                By.xpath(
                                        "./ancestor::*[.//a][1]"
                                )
                        );

                movieText =
                        parent.getText();
            }

            boolean mature =
                    movieText.matches(
                            "(?is).*\\bA\\b.*"
                    );

            boolean category =
                    movieText.matches(
                            "(?is).*(Comedy|Animation|Drama|Action|Horror|Thriller|Romance|Adventure|Family).*"
                    );

            softAssert.assertTrue(
                    mature,
                    "Movie is not marked A for Mature"
            );

            softAssert.assertTrue(
                    category,
                    "Movie category is not present"
            );
        }

        softAssert.assertAll();
    }

    @Test
    public void testCase03() {

        driver.get("https://music.youtube.com/");

        Wrappers.waitForPageLoad(driver);

        SoftAssert softAssert = new SoftAssert();

        By playlists = By.xpath(
                "//ytmusic-two-row-item-renderer"
        );

        List<WebElement> playlistList =
                driver.findElements(playlists);

        if (!playlistList.isEmpty()) {

            WebElement lastPlaylist =
                    playlistList.get(
                            playlistList.size() - 1
                    );

            Wrappers.scrollToElement(
                    driver,
                    lastPlaylist
            );

            String playlistName = "";

            List<WebElement> titles =
                    lastPlaylist.findElements(
                            By.xpath(
                                    ".//yt-formatted-string"
                            )
                    );

            if (!titles.isEmpty()) {
                playlistName =
                        titles.get(0).getText();
            }

            System.out.println(playlistName);

            String playlistText =
                    lastPlaylist.getText();

            int tracks =
                    extractTrackCount(playlistText);

            softAssert.assertTrue(
                    tracks <= 50,
                    "Playlist contains more than 50 tracks"
            );
        }

        softAssert.assertAll();
    }

    @Test
    public void testCase04() {

        driver.get("https://www.youtube.com/news");

        Wrappers.waitForPageLoad(driver);

        SoftAssert softAssert = new SoftAssert();

        By newsPosts = By.xpath(
                "//ytd-rich-item-renderer"
                + " | //ytd-video-renderer"
                + " | //ytd-grid-video-renderer"
                + " | //ytd-rich-grid-media"
        );

        List<WebElement> posts =
                driver.findElements(newsPosts);

        if (posts.size() < 3) {

            posts = driver.findElements(
                    By.xpath(
                            "//a[contains(@href,'/watch')]"
                            + "/ancestor::*[self::ytd-rich-item-renderer"
                            + " or self::ytd-video-renderer"
                            + " or self::ytd-grid-video-renderer"
                            + " or self::ytd-rich-grid-media][1]"
                    )
            );
        }

        if (posts.size() < 3) {

            posts = driver.findElements(
                    By.xpath(
                            "//a[contains(@href,'/watch')]/ancestor::div[.//a[contains(@href,'/watch')]][1]"
                    )
            );
        }

        int count =
                Math.min(3, posts.size());

        softAssert.assertEquals(
                count,
                3,
                "Less than 3 news posts were found"
        );

        int totalLikes = 0;

        for (int i = 0; i < count; i++) {

            WebElement post =
                    posts.get(i);

            Wrappers.scrollToElement(
                    driver,
                    post
            );

            String postText =
                    post.getText();

            System.out.println(postText);

            List<WebElement> likeElements =
                    post.findElements(
                            By.xpath(
                                    ".//*[contains(translate(@aria-label,"
                                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ',"
                                    + "'abcdefghijklmnopqrstuvwxyz'),"
                                    + "'like')]"
                            )
                    );

            if (!likeElements.isEmpty()) {

                String likeText =
                        likeElements
                                .get(0)
                                .getAttribute(
                                        "aria-label"
                                );

                totalLikes +=
                        extractNumber(likeText);
            }
        }

        System.out.println(totalLikes);

        softAssert.assertAll();
    }

    @Test(dataProvider = "excelData")
    public void testCase05(String searchItem) {

        driver.get("https://www.youtube.com/");

        Wrappers.waitForPageLoad(driver);

        By searchBox =
                By.name("search_query");

        Wrappers.sendKeys(
                driver,
                searchBox,
                searchItem
        );

        Wrappers.pressEnter(
                driver,
                searchBox
        );

        Wrappers.waitForPageLoad(driver);

        long totalViews = 0;

        int processedVideos = 0;

        int noNewVideoCount = 0;

        while (
                totalViews < 100000000L
                        && noNewVideoCount < 5
        ) {

            List<WebElement> videos =
                    driver.findElements(
                            By.xpath(
                                    "//ytd-video-renderer"
                            )
                    );

            if (videos.size() == processedVideos) {

                Wrappers.scrollDown(driver);

                noNewVideoCount++;

                continue;
            }

            noNewVideoCount = 0;

            for (
                    int i = processedVideos;
                    i < videos.size();
                    i++
            ) {

                WebElement video =
                        videos.get(i);

                String videoText =
                        video.getText();

                long views =
                        extractViews(videoText);

                totalViews += views;

                if (totalViews >= 100000000L) {
                    break;
                }
            }

            processedVideos =
                    videos.size();

            if (totalViews < 100000000L) {
                Wrappers.scrollDown(driver);
            }
        }
    }

    private int extractTrackCount(String text) {

        String[] lines =
                text.split("\\n");

        for (String line : lines) {

            String value =
                    line.trim().toLowerCase();

            if (value.contains("track")) {

                String number =
                        value.replaceAll(
                                "[^0-9]",
                                ""
                        );

                if (!number.isEmpty()) {
                    return Integer.parseInt(number);
                }
            }
        }

        return 0;
    }

    private int extractNumber(String text) {

        if (text == null || text.isEmpty()) {
            return 0;
        }

        String value =
                text.toLowerCase()
                        .replace(",", "")
                        .replaceAll(
                                "[^0-9]",
                                ""
                        );

        if (value.isEmpty()) {
            return 0;
        }

        return Integer.parseInt(value);
    }

    private long extractViews(String text) {

        String[] lines =
                text.split("\\n");

        for (String line : lines) {

            String value =
                    line.trim().toLowerCase();

            if (!value.contains("view")) {
                continue;
            }

            value =
                    value.replace("views", "")
                            .replace("view", "")
                            .trim()
                            .replace(",", "");

            if (value.contains("cr")) {

                String number =
                        value.replace("cr", "")
                                .trim();

                if (!number.isEmpty()) {

                    return (long)
                            (
                                    Double.parseDouble(
                                            number
                                    ) * 10000000L
                            );
                }
            }

            if (value.contains("m")) {

                String number =
                        value.replace("m", "")
                                .trim();

                if (!number.isEmpty()) {

                    return (long)
                            (
                                    Double.parseDouble(
                                            number
                                    ) * 1000000L
                            );
                }
            }

            if (value.contains("k")) {

                String number =
                        value.replace("k", "")
                                .trim();

                if (!number.isEmpty()) {

                    return (long)
                            (
                                    Double.parseDouble(
                                            number
                                    ) * 1000L
                            );
                }
            }

            String number =
                    value.replaceAll(
                            "[^0-9]",
                            ""
                    );

            if (!number.isEmpty()) {
                return Long.parseLong(number);
            }
        }

        return 0;
    }

    @AfterTest
    public void endTest() {
        driver.quit();
    }
}
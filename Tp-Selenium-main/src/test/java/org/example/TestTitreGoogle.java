package org.example;

import org.junit.jupiter.api.*;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Activité 4 : Exemple simple avec JUnit
 * 
 * Classe de test JUnit 5 pour vérifier le titre de la page Google
 */
@DisplayName("Tests de la page Google")
public class TestTitreGoogle {
    
    private WebDriver driver;
    
    @BeforeEach
    public void setUp() {
        System.setProperty("webdriver.chrome.driver", 
            "C:\\Users\\test\\Desktop\\kazaz\\chromedriver-win64\\chromedriver-win64\\chromedriver.exe");
        
        // Configurer ChromeOptions pour désactiver les popups
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--disable-save-password-bubble");
        
        // Désactiver le gestionnaire de mots de passe
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        options.setExperimentalOption("prefs", prefs);
        
        driver = new ChromeDriver(options);
    }
    
    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
    
    @Test
    @DisplayName("Vérifier que le titre de Google contient 'Google'")
    public void testTitrePageGoogle() {
        // Ouvrir la page Google
        driver.get("https://www.google.com");
        
        // Récupérer le titre
        String titre = driver.getTitle();
        
        // ASSERTION : Vérifier que le titre contient "Google"
        assertTrue(titre.contains("Google"), 
            "Le titre ne contient pas 'Google'! Titre actuel: " + titre);
        
        System.out.println("✓ Test réussi - Titre de la page: " + titre);
    }
    
    @Test
    @DisplayName("Vérifier que le titre n'est pas vide")
    public void testTitreNonVide() {
        driver.get("https://www.google.com");
        
        String titre = driver.getTitle();
        
        // ASSERTIONS multiples
        assertNotNull(titre, "Le titre ne devrait pas être null");
        assertFalse(titre.isEmpty(), "Le titre ne devrait pas être vide");
        
        System.out.println("✓ Test réussi - Titre non vide: " + titre);
    }
    
    @Test
    @DisplayName("Vérifier l'URL de la page Google")
    public void testUrlGoogle() {
        driver.get("https://www.google.com");
        
        String currentUrl = driver.getCurrentUrl();
        
        // ASSERTION : L'URL doit contenir "google"
        assertTrue(currentUrl.contains("google"), 
            "L'URL devrait contenir 'google'. URL actuelle: " + currentUrl);
        
        System.out.println("✓ Test réussi - URL: " + currentUrl);
    }
}


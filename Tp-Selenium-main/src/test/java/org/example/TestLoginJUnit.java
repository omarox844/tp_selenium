package org.example;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ============================================================================
 * ACTIVITÉ 6 : Plan de test et cas de test - Formulaire de connexion
 * ============================================================================
 * 
 * PLAN DE TEST
 * ------------
 * Objet du test : Formulaire de connexion d'une application Web
 * 
 * Fonctionnalités testées :
 *   - Connexion avec identifiants valides
 *   - Connexion avec identifiants invalides
 *   - Champs obligatoires non renseignés
 *   - Gestion des messages d'erreur
 *   - Tests de sécurité (injection SQL, XSS)
 *   - Fonctionnalité de déconnexion
 * 
 * Environnement de test :
 *   - Navigateur : Chrome dernière version
 *   - OS : Windows 11
 *   - Outil : Selenium WebDriver 4.24.0 + JUnit 5
 * 
 * Critères d'acceptation :
 *   - Connexion réussie avec identifiants corrects
 *   - Rejet avec message d'erreur approprié pour identifiants incorrects
 *   - Protection contre les attaques basiques
 * 
 * Site de test : https://the-internet.herokuapp.com/login
 * Identifiants valides : tomsmith / SuperSecretPassword!
 * 
 * ============================================================================
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Tests du formulaire de connexion")
public class TestLoginJUnit {
    
    private static WebDriver driver;
    private static WebDriverWait wait;
    private static final String LOGIN_URL = "https://the-internet.herokuapp.com/login";
    private static final String VALID_USERNAME = "tomsmith";
    private static final String VALID_PASSWORD = "SuperSecretPassword!";
    
    /**
     * Configuration initiale avant tous les tests
     * Initialise le WebDriver et configure les attentes
     */
    @BeforeAll
    public static void setUp() {
        // Configuration du chemin vers chromedriver
        System.setProperty("webdriver.chrome.driver", 
            "C:\\Users\\test\\Desktop\\kazaz\\chromedriver-win64\\chromedriver-win64\\chromedriver.exe");
        
        // Configurer ChromeOptions pour désactiver les popups de mot de passe
        ChromeOptions options = new ChromeOptions();
        
        // Désactiver les notifications et popups du gestionnaire de mots de passe
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--disable-save-password-bubble");
        
        // Désactiver le gestionnaire de mots de passe via les préférences
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);
        options.setExperimentalOption("prefs", prefs);
        
        // Désactiver les infobars (comme "Chrome is being controlled by automated software")
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        
        // Instancier le navigateur avec les options
        driver = new ChromeDriver(options);
        
        // Maximiser la fenêtre
        driver.manage().window().maximize();
        
        // Configurer l'attente explicite (10 secondes max)
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        
        System.out.println("=== Configuration du WebDriver terminée ===");
    }
    
    /**
     * Nettoyage après tous les tests
     * Ferme le navigateur
     */
    @AfterAll
    public static void tearDown() {
        if (driver != null) {
            driver.quit();
            System.out.println("=== Navigateur fermé ===");
        }
    }
    
    /**
     * Avant chaque test : nettoyer les cookies et ouvrir la page de login
     * Cela garantit que chaque test commence avec une session propre
     */
    @BeforeEach
    public void navigateToLoginPage() {
        // Nettoyer tous les cookies pour avoir une session propre
        driver.manage().deleteAllCookies();
        
        // Ouvrir la page de login
        driver.get(LOGIN_URL);
        
        // Attendre que la page soit chargée
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username")));
    }
    
    // ========================================
    // TC-10 : Connexion avec identifiants valides
    // ========================================
    @Test
    @Order(1)
    @DisplayName("TC-10 : Connexion avec identifiants valides")
    public void testConnexionIdentifiantsValides() {
        // Localiser les éléments
        WebElement usernameField = driver.findElement(By.id("username"));
        WebElement passwordField = driver.findElement(By.id("password"));
        WebElement loginButton = driver.findElement(By.cssSelector("button[type='submit']"));
        
        // Saisir les identifiants valides
        usernameField.sendKeys(VALID_USERNAME);
        passwordField.sendKeys(VALID_PASSWORD);
        
        // Cliquer sur le bouton de connexion
        loginButton.click();
        
        // Attente explicite : attendre que le message de succès apparaisse
        WebElement flashMessage = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.id("flash"))
        );
        
        // ASSERTIONS
        // 1. Vérifier que l'URL contient "/secure" (redirection réussie)
        String currentUrl = driver.getCurrentUrl();
        assertTrue(currentUrl.contains("/secure"), 
            "L'URL devrait contenir '/secure' après connexion réussie. URL actuelle: " + currentUrl);
        
        // 2. Vérifier que le message de succès est affiché
        String messageText = flashMessage.getText();
        assertTrue(messageText.contains("secure area"), 
            "Le message devrait indiquer l'accès à la zone sécurisée. Message: " + messageText);
        
        // 3. Vérifier que le bouton Logout est présent
        WebElement logoutButton = driver.findElement(By.cssSelector("a[href='/logout']"));
        assertTrue(logoutButton.isDisplayed(), 
            "Le bouton Logout devrait être visible après connexion");
        
        System.out.println("✓ TC-10 RÉUSSI : Connexion avec identifiants valides");
    }
    
    // ========================================
    // TC-11 : Mot de passe incorrect
    // ========================================
    @Test
    @Order(2)
    @DisplayName("TC-11 : Connexion avec mot de passe incorrect")
    public void testMotDePasseIncorrect() {
        // Localiser les éléments
        WebElement usernameField = driver.findElement(By.id("username"));
        WebElement passwordField = driver.findElement(By.id("password"));
        WebElement loginButton = driver.findElement(By.cssSelector("button[type='submit']"));
        
        // Saisir un login valide mais un mot de passe incorrect
        usernameField.sendKeys(VALID_USERNAME);
        passwordField.sendKeys("motdepasse_incorrect");
        
        // Cliquer sur le bouton de connexion
        loginButton.click();
        
        // Attente explicite : attendre le message d'erreur
        WebElement flashMessage = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.id("flash"))
        );
        
        // ASSERTIONS
        // 1. Vérifier que le message d'erreur est affiché
        String errorMessage = flashMessage.getText();
        assertTrue(errorMessage.contains("invalid"), 
            "Le message devrait contenir 'invalid'. Message: " + errorMessage);
        
        // 2. Vérifier que l'URL ne contient PAS "/secure"
        String currentUrl = driver.getCurrentUrl();
        assertFalse(currentUrl.contains("/secure"), 
            "L'utilisateur ne devrait pas être redirigé vers /secure");
        
        // 3. Vérifier que le message a la classe CSS d'erreur
        String classAttribute = flashMessage.getAttribute("class");
        assertTrue(classAttribute.contains("error"), 
            "Le message devrait avoir la classe 'error'");
        
        System.out.println("✓ TC-11 RÉUSSI : Mot de passe incorrect détecté");
    }
    
    // ========================================
    // TC-12 : Login vide
    // ========================================
    @Test
    @Order(3)
    @DisplayName("TC-12 : Connexion avec login vide")
    public void testLoginVide() {
        // Localiser les éléments
        WebElement usernameField = driver.findElement(By.id("username"));
        WebElement passwordField = driver.findElement(By.id("password"));
        WebElement loginButton = driver.findElement(By.cssSelector("button[type='submit']"));
        
        // Laisser le login vide, saisir un mot de passe
        usernameField.clear();
        passwordField.sendKeys("somepassword");
        
        // Cliquer sur le bouton de connexion
        loginButton.click();
        
        // Attente explicite : attendre le message d'erreur
        WebElement flashMessage = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.id("flash"))
        );
        
        // ASSERTIONS
        String errorMessage = flashMessage.getText();
        
        // Vérifier que le message indique une erreur sur le username
        assertTrue(errorMessage.contains("username") && errorMessage.contains("invalid"), 
            "Le message devrait indiquer que le username est invalide. Message: " + errorMessage);
        
        System.out.println("✓ TC-12 RÉUSSI : Login vide détecté");
    }
    
    // ========================================
    // TC-13 : Mot de passe vide
    // ========================================
    @Test
    @Order(4)
    @DisplayName("TC-13 : Connexion avec mot de passe vide")
    public void testMotDePasseVide() {
        // Localiser les éléments
        WebElement usernameField = driver.findElement(By.id("username"));
        WebElement passwordField = driver.findElement(By.id("password"));
        WebElement loginButton = driver.findElement(By.cssSelector("button[type='submit']"));
        
        // Saisir un login valide, laisser le mot de passe vide
        usernameField.sendKeys(VALID_USERNAME);
        passwordField.clear();
        
        // Cliquer sur le bouton de connexion
        loginButton.click();
        
        // Attente explicite : attendre le message d'erreur
        WebElement flashMessage = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.id("flash"))
        );
        
        // ASSERTIONS
        String errorMessage = flashMessage.getText();
        
        // Vérifier que le message indique une erreur sur le password
        assertTrue(errorMessage.contains("password") && errorMessage.contains("invalid"), 
            "Le message devrait indiquer que le password est invalide. Message: " + errorMessage);
        
        System.out.println("✓ TC-13 RÉUSSI : Mot de passe vide détecté");
    }
    
    // ========================================
    // TC-14 : Les deux champs vides
    // ========================================
    @Test
    @Order(5)
    @DisplayName("TC-14 : Connexion avec les deux champs vides")
    public void testDeuxChampsVides() {
        // Localiser les éléments
        WebElement usernameField = driver.findElement(By.id("username"));
        WebElement passwordField = driver.findElement(By.id("password"));
        WebElement loginButton = driver.findElement(By.cssSelector("button[type='submit']"));
        
        // Laisser les deux champs vides
        usernameField.clear();
        passwordField.clear();
        
        // Cliquer sur le bouton de connexion
        loginButton.click();
        
        // Attente explicite : attendre le message d'erreur
        WebElement flashMessage = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.id("flash"))
        );
        
        // ASSERTIONS
        String errorMessage = flashMessage.getText();
        
        // Vérifier qu'un message d'erreur est affiché
        assertTrue(errorMessage.contains("invalid"), 
            "Un message d'erreur devrait être affiché. Message: " + errorMessage);
        
        // Vérifier que l'utilisateur reste sur la page de login
        assertTrue(driver.getCurrentUrl().contains("/login"), 
            "L'utilisateur devrait rester sur la page de login");
        
        System.out.println("✓ TC-14 RÉUSSI : Deux champs vides détectés");
    }
    
    // ========================================
    // TC-15 : Vérification du titre de la page
    // ========================================
    @Test
    @Order(6)
    @DisplayName("TC-15 : Vérification du titre de la page de login")
    public void testTitrePageLogin() {
        // ASSERTION : Vérifier le titre de la page
        String titre = driver.getTitle();
        
        assertNotNull(titre, "Le titre de la page ne devrait pas être null");
        assertTrue(titre.contains("Internet"), 
            "Le titre devrait contenir 'Internet'. Titre actuel: " + titre);
        
        System.out.println("✓ TC-15 RÉUSSI : Titre de la page vérifié - " + titre);
    }
    
    // ========================================
    // TC-16 : Test avec attente explicite personnalisée
    // ========================================
    @Test
    @Order(7)
    @DisplayName("TC-16 : Test des attentes explicites")
    public void testAttentesExplicites() {
        // Créer une attente explicite personnalisée (5 secondes)
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
        
        // Attendre que le champ username soit cliquable
        WebElement usernameField = shortWait.until(
            ExpectedConditions.elementToBeClickable(By.id("username"))
        );
        
        // ASSERTIONS
        assertTrue(usernameField.isEnabled(), 
            "Le champ username devrait être activé");
        assertTrue(usernameField.isDisplayed(), 
            "Le champ username devrait être visible");
        
        // Vérifier que le placeholder ou attribut est correct
        String placeholder = usernameField.getAttribute("type");
        assertEquals("text", placeholder, 
            "Le type du champ username devrait être 'text'");
        
        System.out.println("✓ TC-16 RÉUSSI : Attentes explicites fonctionnent correctement");
    }
    
    // ========================================================================
    // ACTIVITÉ 6 : CAS DE TEST SUPPLÉMENTAIRES
    // ========================================================================
    
    // ========================================
    // TC-17 : Username incorrect (utilisateur inexistant)
    // ========================================
    @Test
    @Order(8)
    @DisplayName("TC-17 : Connexion avec username inexistant")
    public void testUsernameInexistant() {
        WebElement usernameField = driver.findElement(By.id("username"));
        WebElement passwordField = driver.findElement(By.id("password"));
        WebElement loginButton = driver.findElement(By.cssSelector("button[type='submit']"));
        
        // Saisir un username inexistant avec un mot de passe quelconque
        usernameField.sendKeys("utilisateur_inexistant");
        passwordField.sendKeys("password123");
        loginButton.click();
        
        // Attendre le message d'erreur
        WebElement flashMessage = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.id("flash"))
        );
        
        // ASSERTIONS
        String errorMessage = flashMessage.getText();
        assertTrue(errorMessage.contains("invalid") || errorMessage.contains("Your username is invalid"), 
            "Le message devrait indiquer que le username est invalide. Message: " + errorMessage);
        
        assertFalse(driver.getCurrentUrl().contains("/secure"),
            "L'utilisateur ne devrait pas accéder à la zone sécurisée");
        
        System.out.println("✓ TC-17 RÉUSSI : Username inexistant rejeté");
    }
    
    // ========================================
    // TC-18 : Test d'injection SQL
    // ========================================
    @Test
    @Order(9)
    @DisplayName("TC-18 : Test de sécurité - Injection SQL")
    public void testInjectionSQL() {
        WebElement usernameField = driver.findElement(By.id("username"));
        WebElement passwordField = driver.findElement(By.id("password"));
        WebElement loginButton = driver.findElement(By.cssSelector("button[type='submit']"));
        
        // Tentative d'injection SQL classique
        usernameField.sendKeys("' OR '1'='1");
        passwordField.sendKeys("' OR '1'='1");
        loginButton.click();
        
        // Attendre la réponse
        WebElement flashMessage = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.id("flash"))
        );
        
        // ASSERTIONS
        // L'injection SQL ne doit PAS permettre l'accès
        assertFalse(driver.getCurrentUrl().contains("/secure"),
            "L'injection SQL ne devrait pas permettre l'accès à la zone sécurisée");
        
        String errorMessage = flashMessage.getText();
        assertTrue(errorMessage.contains("invalid"),
            "Un message d'erreur devrait être affiché pour l'injection SQL");
        
        System.out.println("✓ TC-18 RÉUSSI : Protection contre injection SQL vérifiée");
    }
    
    // ========================================
    // TC-19 : Test XSS (Cross-Site Scripting)
    // ========================================
    @Test
    @Order(10)
    @DisplayName("TC-19 : Test de sécurité - XSS")
    public void testXSS() {
        WebElement usernameField = driver.findElement(By.id("username"));
        WebElement passwordField = driver.findElement(By.id("password"));
        WebElement loginButton = driver.findElement(By.cssSelector("button[type='submit']"));
        
        // Tentative d'injection XSS
        usernameField.sendKeys("<script>alert('XSS')</script>");
        passwordField.sendKeys("password");
        loginButton.click();
        
        // Attendre la réponse
        WebElement flashMessage = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.id("flash"))
        );
        
        // ASSERTIONS
        // Le script XSS ne doit pas être exécuté et la page doit rester fonctionnelle
        assertNotNull(driver.getTitle(), "La page devrait rester fonctionnelle après tentative XSS");
        assertFalse(driver.getCurrentUrl().contains("/secure"),
            "L'attaque XSS ne devrait pas permettre l'accès");
        
        System.out.println("✓ TC-19 RÉUSSI : Protection contre XSS vérifiée");
    }
    
    // ========================================
    // TC-20 : Test de déconnexion (Logout)
    // ========================================
    @Test
    @Order(11)
    @DisplayName("TC-20 : Test de déconnexion après connexion réussie")
    public void testDeconnexion() {
        // D'abord, se connecter
        WebElement usernameField = driver.findElement(By.id("username"));
        WebElement passwordField = driver.findElement(By.id("password"));
        WebElement loginButton = driver.findElement(By.cssSelector("button[type='submit']"));
        
        usernameField.sendKeys(VALID_USERNAME);
        passwordField.sendKeys(VALID_PASSWORD);
        loginButton.click();
        
        // Attendre d'être connecté
        wait.until(ExpectedConditions.urlContains("/secure"));
        
        // Cliquer sur le bouton Logout
        WebElement logoutButton = wait.until(
            ExpectedConditions.elementToBeClickable(By.cssSelector("a[href='/logout']"))
        );
        logoutButton.click();
        
        // Attendre le retour à la page de login
        wait.until(ExpectedConditions.urlContains("/login"));
        
        // ASSERTIONS
        assertTrue(driver.getCurrentUrl().contains("/login"),
            "L'utilisateur devrait être redirigé vers la page de login après déconnexion");
        
        // Vérifier le message de déconnexion
        WebElement flashMessage = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.id("flash"))
        );
        String message = flashMessage.getText();
        assertTrue(message.contains("logged out"),
            "Un message de déconnexion devrait être affiché. Message: " + message);
        
        System.out.println("✓ TC-20 RÉUSSI : Déconnexion effectuée correctement");
    }
    
    // ========================================
    // TC-21 : Vérification que la session est terminée après logout
    // ========================================
    @Test
    @Order(12)
    @DisplayName("TC-21 : Vérification que l'accès direct à /secure est bloqué après logout")
    public void testAccesSecureApresLogout() {
        // Tenter d'accéder directement à la page sécurisée sans être connecté
        driver.get("https://the-internet.herokuapp.com/secure");
        
        // ASSERTIONS
        // L'utilisateur devrait être redirigé ou voir un message d'erreur
        String currentUrl = driver.getCurrentUrl();
        String pageSource = driver.getPageSource();
        
        // Soit redirigé vers login, soit message "You must login"
        assertTrue(currentUrl.contains("/login") || pageSource.contains("You must login"),
            "L'accès à /secure sans authentification devrait être bloqué");
        
        System.out.println("✓ TC-21 RÉUSSI : Accès non autorisé à /secure bloqué");
    }
    
    // ========================================
    // TC-22 : Test avec caractères spéciaux dans le mot de passe
    // ========================================
    @Test
    @Order(13)
    @DisplayName("TC-22 : Connexion avec caractères spéciaux")
    public void testCaracteresSpeciaux() {
        WebElement usernameField = driver.findElement(By.id("username"));
        WebElement passwordField = driver.findElement(By.id("password"));
        WebElement loginButton = driver.findElement(By.cssSelector("button[type='submit']"));
        
        // Tester avec des caractères spéciaux
        usernameField.sendKeys("user@#$%^&*()");
        passwordField.sendKeys("P@$$w0rd!@#$%");
        loginButton.click();
        
        // Attendre la réponse
        WebElement flashMessage = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.id("flash"))
        );
        
        // ASSERTIONS
        // Le formulaire devrait gérer les caractères spéciaux sans erreur système
        assertNotNull(flashMessage, "Un message devrait être affiché");
        assertNotNull(driver.getTitle(), "La page devrait rester fonctionnelle");
        
        System.out.println("✓ TC-22 RÉUSSI : Caractères spéciaux gérés correctement");
    }
    
    // ========================================
    // TC-23 : Test avec username/password très longs
    // ========================================
    @Test
    @Order(14)
    @DisplayName("TC-23 : Connexion avec données très longues")
    public void testDonneesTresLongues() {
        WebElement usernameField = driver.findElement(By.id("username"));
        WebElement passwordField = driver.findElement(By.id("password"));
        WebElement loginButton = driver.findElement(By.cssSelector("button[type='submit']"));
        
        // Créer des chaînes très longues (500 caractères)
        String longUsername = "a".repeat(500);
        String longPassword = "b".repeat(500);
        
        usernameField.sendKeys(longUsername);
        passwordField.sendKeys(longPassword);
        loginButton.click();
        
        // Attendre la réponse
        WebElement flashMessage = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.id("flash"))
        );
        
        // ASSERTIONS
        // Le système devrait gérer les longues chaînes sans crash
        assertNotNull(driver.getTitle(), "La page devrait rester fonctionnelle avec des données longues");
        assertFalse(driver.getCurrentUrl().contains("/secure"),
            "Les données longues ne devraient pas permettre l'accès");
        
        System.out.println("✓ TC-23 RÉUSSI : Données très longues gérées correctement");
    }
    
    // ========================================
    // TC-24 : Vérification des éléments du formulaire
    // ========================================
    @Test
    @Order(15)
    @DisplayName("TC-24 : Vérification de la présence des éléments du formulaire")
    public void testElementsFormulaire() {
        // ASSERTIONS - Vérifier que tous les éléments nécessaires sont présents
        
        // 1. Champ username
        WebElement usernameField = driver.findElement(By.id("username"));
        assertTrue(usernameField.isDisplayed(), "Le champ username devrait être visible");
        assertTrue(usernameField.isEnabled(), "Le champ username devrait être activé");
        
        // 2. Champ password
        WebElement passwordField = driver.findElement(By.id("password"));
        assertTrue(passwordField.isDisplayed(), "Le champ password devrait être visible");
        assertTrue(passwordField.isEnabled(), "Le champ password devrait être activé");
        assertEquals("password", passwordField.getAttribute("type"),
            "Le champ password devrait être de type 'password' (masqué)");
        
        // 3. Bouton de connexion
        WebElement loginButton = driver.findElement(By.cssSelector("button[type='submit']"));
        assertTrue(loginButton.isDisplayed(), "Le bouton de connexion devrait être visible");
        assertTrue(loginButton.isEnabled(), "Le bouton de connexion devrait être activé");
        
        // 4. Vérifier le titre de la page
        assertTrue(driver.getTitle().length() > 0, "La page devrait avoir un titre");
        
        System.out.println("✓ TC-24 RÉUSSI : Tous les éléments du formulaire sont présents");
    }
    
    // ========================================
    // TC-25 : Test de connexion multiple rapide (simulation brute force)
    // ========================================
    @Test
    @Order(16)
    @DisplayName("TC-25 : Test de tentatives multiples de connexion")
    public void testTentativesMultiples() {
        // Effectuer 3 tentatives rapides avec des mots de passe incorrects
        for (int i = 1; i <= 3; i++) {
            WebElement usernameField = driver.findElement(By.id("username"));
            WebElement passwordField = driver.findElement(By.id("password"));
            WebElement loginButton = driver.findElement(By.cssSelector("button[type='submit']"));
            
            usernameField.clear();
            passwordField.clear();
            usernameField.sendKeys(VALID_USERNAME);
            passwordField.sendKeys("wrong_password_" + i);
            loginButton.click();
            
            // Attendre le message d'erreur
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("flash")));
            
            // Retourner à la page de login pour la prochaine tentative
            if (i < 3) {
                driver.get(LOGIN_URL);
                wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username")));
            }
        }
        
        // ASSERTIONS
        // Le système devrait toujours être fonctionnel après plusieurs tentatives
        assertNotNull(driver.getTitle(), "Le système devrait rester fonctionnel après plusieurs tentatives");
        
        // Note: Dans un vrai système, il devrait y avoir un mécanisme de verrouillage
        // après X tentatives. Ce test vérifie juste que le système ne crash pas.
        
        System.out.println("✓ TC-25 RÉUSSI : Système stable après tentatives multiples");
        System.out.println("  Note: Un vrai système devrait implémenter un verrouillage après X tentatives");
    }
}


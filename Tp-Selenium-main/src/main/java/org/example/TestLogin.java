package org.example;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;


public class TestLogin {
    
    public static void main(String[] args) {
        // Configuration du chemin vers chromedriver
        System.setProperty("webdriver.chrome.driver", 
            "C:\\Users\\test\\Desktop\\kazaz\\chromedriver-win64\\chromedriver-win64\\chromedriver.exe");
        
        // Instancier le navigateur
        WebDriver driver = new ChromeDriver();
        
        // Maximiser la fenêtre
        driver.manage().window().maximize();
        
        // URL de la page de login
        String loginUrl = "https://the-internet.herokuapp.com/login";
        
        try {
            // ========================================
            // TEST 1 : Identifiants incorrects
            // ========================================
            System.out.println("=== TEST 1 : Test avec identifiants incorrects ===");
            
            // Ouvrir la page de login
            driver.get(loginUrl);
            
            // Attente explicite pour s'assurer que la page est chargée
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            
            
            WebElement usernameField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("username"))
            );
            WebElement passwordField = driver.findElement(By.id("password"));
            WebElement loginButton = driver.findElement(By.cssSelector("button[type='submit']"));
            
            // Saisir des identifiants incorrects
            usernameField.sendKeys("user_test");
            passwordField.sendKeys("motdepasse_incorrect");
            
            // Cliquer sur le bouton de connexion
            loginButton.click();
            
            // Attendre et vérifier le message d'erreur
            WebElement flashMessage = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("flash"))
            );
            String errorMessage = flashMessage.getText();
            
            // Vérifier que le message contient une indication d'erreur
            if (errorMessage.contains("invalid") || errorMessage.contains("Your username is invalid")) {
                System.out.println("✓ TEST 1 RÉUSSI : Message d'erreur affiché correctement");
                System.out.println("  Message obtenu : " + errorMessage);
            } else {
                System.out.println("✗ TEST 1 ÉCHOUÉ : Message d'erreur non trouvé");
                System.out.println("  Message obtenu : " + errorMessage);
            }
            
            // Pause pour observer le résultat
            Thread.sleep(2000);
        
            System.out.println("\n=== TEST 2 : Test avec identifiants valides ===");
            
            // Retourner à la page de login
            driver.get(loginUrl);
            
            // Localiser à nouveau les éléments (la page a été rechargée)
            usernameField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("username"))
            );
            passwordField = driver.findElement(By.id("password"));
            loginButton = driver.findElement(By.cssSelector("button[type='submit']"));
            
            // Saisir des identifiants valides
            // (sur the-internet.herokuapp.com : tomsmith / SuperSecretPassword!)
            usernameField.sendKeys("tomsmith");
            passwordField.sendKeys("SuperSecretPassword!");
            
            // Cliquer sur le bouton de connexion
            loginButton.click();
            
            // Attendre et vérifier le message de succès ou la redirection
            WebElement successMessage = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("flash"))
            );
            String successText = successMessage.getText();
            
            // Vérifier également l'URL pour confirmer la redirection
            String currentUrl = driver.getCurrentUrl();
            
            if (successText.contains("secure area") || currentUrl.contains("/secure")) {
                System.out.println("✓ TEST 2 RÉUSSI : Connexion réussie");
                System.out.println("  Message obtenu : " + successText);
                System.out.println("  URL actuelle : " + currentUrl);
            } else {
                System.out.println("✗ TEST 2 ÉCHOUÉ : Connexion non réussie");
                System.out.println("  Message obtenu : " + successText);
            }
            
            // Pause pour observer le résultat
            Thread.sleep(2000);
            
            // ========================================
            // TEST 3 : Test avec champ login vide
            // ========================================
            System.out.println("\n=== TEST 3 : Test avec champ login vide ===");
            
            driver.get(loginUrl);
            
            usernameField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("username"))
            );
            passwordField = driver.findElement(By.id("password"));
            loginButton = driver.findElement(By.cssSelector("button[type='submit']"));
            
            // Laisser le login vide, saisir un mot de passe
            usernameField.clear();
            passwordField.sendKeys("somepassword");
            loginButton.click();
            
            flashMessage = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("flash"))
            );
            errorMessage = flashMessage.getText();
            
            if (errorMessage.contains("invalid") || errorMessage.contains("Your username is invalid")) {
                System.out.println("✓ TEST 3 RÉUSSI : Erreur affichée pour login vide");
                System.out.println("  Message obtenu : " + errorMessage);
            } else {
                System.out.println("✗ TEST 3 ÉCHOUÉ : Comportement inattendu");
            }
            
            Thread.sleep(2000);
            
            // ========================================
            // TEST 4 : Test avec champ mot de passe vide
            // ========================================
            System.out.println("\n=== TEST 4 : Test avec champ mot de passe vide ===");
            
            driver.get(loginUrl);
            
            usernameField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("username"))
            );
            passwordField = driver.findElement(By.id("password"));
            loginButton = driver.findElement(By.cssSelector("button[type='submit']"));
            
            // Saisir un login, laisser le mot de passe vide
            usernameField.sendKeys("tomsmith");
            passwordField.clear();
            loginButton.click();
            
            flashMessage = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("flash"))
            );
            errorMessage = flashMessage.getText();
            
            if (errorMessage.contains("invalid") || errorMessage.contains("Your password is invalid")) {
                System.out.println("✓ TEST 4 RÉUSSI : Erreur affichée pour mot de passe vide");
                System.out.println("  Message obtenu : " + errorMessage);
            } else {
                System.out.println("✗ TEST 4 ÉCHOUÉ : Comportement inattendu");
            }
            
            Thread.sleep(2000);
            
        } catch (InterruptedException e) {
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("Erreur lors de l'exécution du test : " + e.getMessage());
            e.printStackTrace();
        } finally {
            // ========================================
            // Résumé et fermeture
            // ========================================
            System.out.println("\n=== TESTS TERMINÉS ===");
            System.out.println("Fermeture du navigateur...");
            
            // Fermer le navigateur
            driver.quit();
        }
    }
}

package org.example;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

public class Main {
    public static void main(String[] args) {

        // 1. Configuration du chemin (Attention: il faut pointer vers le fichier .exe, pas le dossier)
        System.setProperty("webdriver.chrome.driver", "C:\\Users\\test\\Desktop\\kazaz\\chromedriver-win64\\chromedriver-win64\\chromedriver.exe");

        // 2. Instancier le navigateur
        WebDriver driver = new ChromeDriver();

        // 3. Ouvrir la page Google
        driver.get("https://www.google.com");


        WebElement champRecherche = driver.findElement(By.name("q"));

        champRecherche.sendKeys("Selenium WebDriver");

        // Soumettre le formulaire
        champRecherche.submit();

        // Attendre quelques secondes ( attente simple pour d b u t )
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Vrifier le titre
        String titre = driver.getTitle();
        System.out.println ("Titre apr s recherche : " + titre);

        // 5. Fermer le navigateur
//        driver.quit();
//        driver.close();

    }
}
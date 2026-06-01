package com.project.backend.entites;

import jakarta.persistence.*;

@Entity
@Table(name = "cultures")
public class Culture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nom_plante")
    private String nomPlante;              // Nom de la plante (pour accès rapide sans jointure)

    @Column(nullable = false)
    private String typeCulture;          // Nom de la culture
    @Column(nullable = false)
    private float besoinEau;             // litres/m²/jour

    @Column(nullable = false)
    private float seuilHumiditeMin;      // % humidité minimum

    @Column(nullable = false)
    private float seuilHumiditeMax;      // % humidité maximum

    @Column(nullable = false)
    private int dureeArrosage;           // minutes recommandées

    @Column(nullable = false)
    private String frequence;            // QUOTIDIEN, BIQUOTIDIEN, etc.

    public Culture() {}

    // Cultures prédéfinies
    public static Culture fromType(String type) {
        Culture c = new Culture();
        c.setTypeCulture(type);
        c.setNomPlante(type);  // Le nom de la plante est le même que le type de culture

        switch (type.toLowerCase()) {
            case "tomate":
                c.setBesoinEau(5.0f);
                c.setSeuilHumiditeMin(60);
                c.setSeuilHumiditeMax(80);
                c.setDureeArrosage(25);
                c.setFrequence("QUOTIDIEN");
                break;
            case "blé":
            case "ble":
                c.setBesoinEau(3.0f);
                c.setSeuilHumiditeMin(40);
                c.setSeuilHumiditeMax(65);
                c.setDureeArrosage(15);
                c.setFrequence("BIQUOTIDIEN");
                break;
            case "maïs":
            case "mais":
                c.setBesoinEau(6.0f);
                c.setSeuilHumiditeMin(55);
                c.setSeuilHumiditeMax(75);
                c.setDureeArrosage(30);
                c.setFrequence("QUOTIDIEN");
                break;
            case "salade":
            case "légumes":
            case "legumes":
                c.setBesoinEau(4.0f);
                c.setSeuilHumiditeMin(65);
                c.setSeuilHumiditeMax(85);
                c.setDureeArrosage(20);
                c.setFrequence("QUOTIDIEN");
                break;
            case "gazon":
                c.setBesoinEau(3.5f);
                c.setSeuilHumiditeMin(45);
                c.setSeuilHumiditeMax(70);
                c.setDureeArrosage(20);
                c.setFrequence("BIQUOTIDIEN");
                break;
            case "menthe":
                c.setBesoinEau(3.5f);
                c.setSeuilHumiditeMin(50);
                c.setSeuilHumiditeMax(80);
                c.setDureeArrosage(15);
                c.setFrequence("QUOTIDIEN");
                break;
            case "basilic":
                c.setBesoinEau(4.0f);
                c.setSeuilHumiditeMin(45);
                c.setSeuilHumiditeMax(70);
                c.setDureeArrosage(20);
                c.setFrequence("QUOTIDIEN");
                break;
            case "fraise":
                c.setBesoinEau(4.5f);
                c.setSeuilHumiditeMin(60);
                c.setSeuilHumiditeMax(80);
                c.setDureeArrosage(25);
                c.setFrequence("QUOTIDIEN");
                break;
            case "persil":
                c.setBesoinEau(3.0f);
                c.setSeuilHumiditeMin(50);
                c.setSeuilHumiditeMax(75);
                c.setDureeArrosage(15);
                c.setFrequence("QUOTIDIEN");
                break;
            case "concombre":
                c.setBesoinEau(6.0f);
                c.setSeuilHumiditeMin(65);
                c.setSeuilHumiditeMax(85);
                c.setDureeArrosage(30);
                c.setFrequence("QUOTIDIEN");
                break;
            case "laitue":
                c.setBesoinEau(4.0f);
                c.setSeuilHumiditeMin(65);
                c.setSeuilHumiditeMax(85);
                c.setDureeArrosage(20);
                c.setFrequence("QUOTIDIEN");
                break;
            default:
                // Valeurs génériques
                c.setBesoinEau(4.0f);
                c.setSeuilHumiditeMin(50);
                c.setSeuilHumiditeMax(75);
                c.setDureeArrosage(20);
                c.setFrequence("QUOTIDIEN");
                break;
        }
        return c;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public float getBesoinEau() { return besoinEau; }
    public String getTypeCulture() { return typeCulture; }
    public void setTypeCulture(String typeCulture) { this.typeCulture = typeCulture; }
    public void setBesoinEau(float besoinEau) { this.besoinEau = besoinEau; }
    public float getSeuilHumiditeMin() { return seuilHumiditeMin; }
    public void setSeuilHumiditeMin(float seuilHumiditeMin) { this.seuilHumiditeMin = seuilHumiditeMin; }
    public float getSeuilHumiditeMax() { return seuilHumiditeMax; }
    public void setSeuilHumiditeMax(float seuilHumiditeMax) { this.seuilHumiditeMax = seuilHumiditeMax; }
    public int getDureeArrosage() { return dureeArrosage; }
    public void setDureeArrosage(int dureeArrosage) { this.dureeArrosage = dureeArrosage; }
    public String getFrequence() { return frequence; }
    public void setFrequence(String frequence) { this.frequence = frequence; }
    public String getNomPlante() { return nomPlante; }
    public void setNomPlante(String nomPlante) { this.nomPlante = nomPlante; }
}
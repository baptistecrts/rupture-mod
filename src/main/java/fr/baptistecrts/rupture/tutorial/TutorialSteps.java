package fr.baptistecrts.rupture.tutorial;

import java.util.List;

/** Textes des étapes du tutoriel (partagés client/serveur). */
public final class TutorialSteps {
    public record Step(String title, String desc, String reward) {}

    public static final List<Step> STEPS = List.of(
            new Step("Réveil", "Tu reprends connaissance dans l'épave du transport pénitentiaire. Quitte la baie cryogénique et rejoins la soute à l'arrière.", ""),
            new Step("Récupère le matériel", "Ouvre les caisses de la soute et prends le noyau de base, le laser de minage et les machines.", ""),
            new Step("Laser de minage", "Sors du vaisseau. Vise un gisement de fer (bordures lumineuses) et maintiens clic droit avec le laser pour récolter 8 minerais.", "8 charbons"),
            new Step("Établis ta base", "Pose ton noyau de base près des gisements. Son cercle bleu protège de la Rupture et alimente tes machines.", "1 kit de réparation"),
            new Step("Allume le générateur", "Pose le générateur dans le cercle du noyau, puis clic droit dessus avec du charbon.", "8 convoyeurs"),
            new Step("Extraction automatique", "Pose un extracteur directement sur un gisement, dans la zone du noyau. Il mine tout seul.", ""),
            new Step("Convoyeurs", "Pose 6 convoyeurs depuis l'avant de l'extracteur. Ils avancent dans la direction où tu regardes.", "1 fonderie"),
            new Step("Fonderie", "Pose la fonderie au bout des convoyeurs et récupère 6 lingots de fer.", "1 fabricateur"),
            new Step("Fabricateur", "Pose le fabricateur et produis 4 plaques de métal (2 lingots de fer chacune).", "1 expéditeur orbital"),
            new Step("Expédition orbitale", "Pose l'expéditeur, choisis une corporation (accroupi + clic droit) et livre-lui 20 points de marchandise.", "1 terminal"),
            new Step("Survivre à la Rupture", "Quand la jauge en haut à droite se remplit, rentre dans le cercle de ton noyau et survis à la vague de feu.", "1 medpack"),
            new Step("Défends le noyau", "Les vermines attaquent après chaque Rupture. Tue-en 5 avec le laser, les grenades ou tes armes.", "4 grenades"),
            new Step("Terminal de corporation", "Pose le terminal et achète ton premier équipement avec tes points.", "16 cellules d'énergie"),
            new Step("Armement", "Obtiens un fusil à impulsions : terminal Orbis Défense, armurerie des bunkers ou cockpit des épaves.", "1 tourelle"),
            new Step("Hélionite", "Trouve de l'hélionite (gisement bleu ou fragment ardent après une Rupture) et fonds 4 lingots.", "1 module de noyau"),
            new Step("Agrandir la base", "Améliore ton noyau au niveau 2 avec un module d'extension (clic droit sur le noyau).", "2 kits de réparation"),
            new Step("La liberté", "Gagne la confiance maximale d'Orbis Défense et obtiens l'Ordre de grâce au terminal. Utilise-le.", "")
    );

    private TutorialSteps() {}

    public static int count() {
        return STEPS.size();
    }
}

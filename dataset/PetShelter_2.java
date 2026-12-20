import java.util.HashMap;

public class PetShelter {

    // species -> animal names, separated by commas
    private HashMap<String, String> animals;
    // adopter -> names of the pets they adopted, separated by commas
    private HashMap<String, String> adopters;

    public PetShelter() {
        animals = new HashMap<>();
        adopters = new HashMap<>();
    }

    public void admit(String species, String name) {
        String current = animals.getOrDefault(species, "");
        animals.put(species, current.isEmpty() ? name : current + "," + name);
        System.out.println(name + " the " + species + " was admitted");
    }

    public boolean adopt(String name, String adopter) {
        for (String species : animals.keySet()) {
            String list = "," + animals.get(species) + ",";
            if (list.contains("," + name + ",")) {
                String updated = list.replace("," + name + ",", ",");
                animals.put(species, updated.substring(1, Math.max(1, updated.length() - 1)));
                String pets = adopters.getOrDefault(adopter, "");
                adopters.put(adopter, pets.isEmpty() ? name : pets + "," + name);
                System.out.println(name + " was adopted by " + adopter + "!");
                return true;
            }
        }
        System.out.println(name + " is not at the shelter");
        return false;
    }

    public int getAnimalCount() {
        int count = 0;
        for (String names : animals.values()) {
            if (!names.isEmpty()) {
                count += names.split(",").length;
            }
        }
        return count;
    }

    public String getAdoptions(String adopter) {
        return adopters.getOrDefault(adopter, "none");
    }

    public static void main(String[] args) {
        PetShelter shelter = new PetShelter();
        shelter.admit("dog", "Rex");
        shelter.admit("cat", "Luna");
        shelter.admit("rabbit", "Clover");
        shelter.adopt("Rex", "Jordan");
        shelter.adopt("Clover", "Jordan");
        System.out.println("Animals left: " + shelter.getAnimalCount());
        System.out.println("Jordan adopted: " + shelter.getAdoptions("Jordan"));
    }
}

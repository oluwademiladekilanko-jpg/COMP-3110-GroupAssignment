import java.util.ArrayList;

public class PetShelter {

    private ArrayList<String> dogs;
    private ArrayList<String> cats;
    private int adoptions;

    public PetShelter() {
        dogs = new ArrayList<>();
        cats = new ArrayList<>();
        adoptions = 0;
    }

    public void admitDog(String name) {
        dogs.add(name);
        System.out.println(name + " the dog was admitted");
    }

    public void admitCat(String name) {
        cats.add(name);
        System.out.println(name + " the cat was admitted");
    }

    public boolean adopt(String name) {
        if (dogs.remove(name) || cats.remove(name)) {
            adoptions++;
            System.out.println(name + " was adopted!");
            return true;
        }
        System.out.println(name + " is not at the shelter");
        return false;
    }

    public int getAnimalCount() {
        return dogs.size() + cats.size();
    }

    public static void main(String[] args) {
        PetShelter shelter = new PetShelter();
        shelter.admitDog("Rex");
        shelter.admitCat("Luna");
        shelter.adopt("Rex");
        System.out.println("Animals left: " + shelter.getAnimalCount());
    }
}

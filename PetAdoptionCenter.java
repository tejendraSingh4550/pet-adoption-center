import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class PetAdoptionCenter {
    private static final Path DATA_FILE = Path.of("pets.tsv");
    private static final Scanner INPUT = new Scanner(System.in);
    private static final List<Pet> pets = new ArrayList<>();

    private static class Pet {
        int id;
        String name, species, breed, status, adopter;
        int age;

        Pet(int id, String name, String species, String breed, int age, String status, String adopter) {
            this.id = id;
            this.name = name;
            this.species = species;
            this.breed = breed;
            this.age = age;
            this.status = status;
            this.adopter = adopter;
        }
    }

    public static void main(String[] args) {
        loadPets();
        while (true) {
            System.out.println("\n=== PET ADOPTION CENTER ===");
            System.out.println("1. View all pets\n2. View available pets\n3. Search pets\n4. Add a pet\n5. Adopt a pet\n6. Exit");
            System.out.print("Choose an option: ");
            String choice = INPUT.nextLine().trim();
            switch (choice) {
                case "1" -> showPets(pets);
                case "2" -> showPets(pets.stream().filter(p -> p.status.equals("Available")).toList());
                case "3" -> searchPets();
                case "4" -> addPet();
                case "5" -> adoptPet();
                case "6" -> {
                    System.out.println("Thanks for visiting the Pet Adoption Center!");
                    return;
                }
                default -> System.out.println("Invalid option. Choose 1–6.");
            }
        }
    }

    private static void loadPets() {
        if (!Files.exists(DATA_FILE)) {
            pets.add(new Pet(1, "Buddy", "Dog", "Indie", 2, "Available", ""));
            pets.add(new Pet(2, "Milo", "Cat", "Domestic Shorthair", 1, "Available", ""));
            pets.add(new Pet(3, "Coco", "Dog", "Labrador", 4, "Available", ""));
            savePets();
            return;
        }
        try {
            for (String line : Files.readAllLines(DATA_FILE, StandardCharsets.UTF_8)) {
                if (line.isBlank()) continue;
                String[] fields = line.split("\\t", -1);
                if (fields.length != 7) continue;
                pets.add(new Pet(Integer.parseInt(fields[0]), decode(fields[1]), decode(fields[2]),
                        decode(fields[3]), Integer.parseInt(fields[4]), decode(fields[5]), decode(fields[6])));
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Could not read pets.tsv: " + e.getMessage());
        }
    }

    private static String encode(String value) {
        return value.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n");
    }

    private static String decode(String value) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' && i + 1 < value.length()) {
                char next = value.charAt(++i);
                result.append(next == 't' ? '\t' : next == 'n' ? '\n' : next);
            } else result.append(c);
        }
        return result.toString();
    }

    private static void savePets() {
        List<String> lines = new ArrayList<>();
        for (Pet p : pets) {
            lines.add(p.id + "\t" + encode(p.name) + "\t" + encode(p.species) + "\t" + encode(p.breed)
                    + "\t" + p.age + "\t" + encode(p.status) + "\t" + encode(p.adopter));
        }
        try {
            Files.write(DATA_FILE, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Could not save pets.tsv: " + e.getMessage());
        }
    }

    private static void showPets(List<Pet> list) {
        if (list.isEmpty()) {
            System.out.println("No pets found.");
            return;
        }
        System.out.printf("\n%-5s %-16s %-10s %-22s %-6s %-12s %s%n", "ID", "Name", "Species", "Breed", "Age", "Status", "Adopter");
        System.out.println("-".repeat(88));
        for (Pet p : list) {
            System.out.printf("%-5d %-16s %-10s %-22s %-6d %-12s %s%n", p.id, clip(p.name, 15),
                    clip(p.species, 9), clip(p.breed, 21), p.age, p.status, p.adopter.isEmpty() ? "—" : p.adopter);
        }
    }

    private static String clip(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max);
    }

    private static String ask(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = INPUT.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("Please enter a value.");
        }
    }

    private static void addPet() {
        int age;
        while (true) {
            try {
                System.out.print("Age in years: ");
                age = Integer.parseInt(INPUT.nextLine().trim());
                if (age >= 0) break;
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter a whole number 0 or above.");
        }
        int id = pets.stream().map(p -> p.id).max(Comparator.naturalOrder()).orElse(0) + 1;
        pets.add(new Pet(id, ask("Pet name: "), ask("Species (Dog/Cat/etc.): "), ask("Breed: "), age, "Available", ""));
        savePets();
        System.out.println("Pet added successfully.");
    }

    private static void searchPets() {
        String query = ask("Search by name, species, or breed: ").toLowerCase();
        showPets(pets.stream().filter(p -> p.name.toLowerCase().contains(query)
                || p.species.toLowerCase().contains(query) || p.breed.toLowerCase().contains(query)).toList());
    }

    private static void adoptPet() {
        showPets(pets.stream().filter(p -> p.status.equals("Available")).toList());
        System.out.print("Enter the ID to adopt (0 to cancel): ");
        int id;
        try { id = Integer.parseInt(INPUT.nextLine().trim()); }
        catch (NumberFormatException e) { System.out.println("Please enter a valid ID."); return; }
        if (id == 0) return;
        Pet pet = pets.stream().filter(p -> p.id == id && p.status.equals("Available")).findFirst().orElse(null);
        if (pet == null) {
            System.out.println("That pet is not available.");
            return;
        }
        pet.adopter = ask("Adopter's name: ");
        pet.status = "Adopted";
        savePets();
        System.out.println(pet.name + " has been adopted by " + pet.adopter + ". Congratulations!");
    }
}

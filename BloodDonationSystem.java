import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class BloodDonationSystem {

    private List<Donor> donors = new ArrayList<>();
    private List<BloodInventory> inventory = new ArrayList<>();
    private List<BloodRequest> requests = new ArrayList<>();

    private static final String DONORS_FILE = "donors_data.txt";
    private static final String INVENTORY_FILE = "blood_inventory.txt";
    private static final String REQUESTS_FILE = "blood_requests.txt";

    public static void main(String[] args) {
        BloodDonationSystem system = new BloodDonationSystem();
        system.run();
    }

    private void run() {
        Scanner scanner = new Scanner(System.in);
        loadData();

        System.out.println("╔═══════════════════════════════════════╗");
        System.out.println("║   BLOOD DONATION MANAGEMENT SYSTEM    ║");
        System.out.println("║   Secure Database Implementation      ║");
        System.out.println("╚═══════════════════════════════════════╝\n");

        boolean running = true;
        while (running) {
            displayMenu();
            System.out.print("Enter choice (1-7): ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    registerDonor(scanner);
                    break;
                case 2:
                    recordDonation(scanner);
                    break;
                case 3:
                    requestBlood(scanner);
                    break;
                case 4:
                    viewInventory();
                    break;
                case 5:
                    searchDonor(scanner);
                    break;
                case 6:
                    generateReport();
                    break;
                case 7:
                    running = false;
                    saveData();
                    System.out.println("\n✓ System shutdown. Data saved!");
                    break;
                default:
                    System.out.println("❌ Invalid choice!");
            }
        }
        scanner.close();
    }

    private void displayMenu() {
        System.out.println("\n" + "═".repeat(45));
        System.out.println("MAIN MENU");
        System.out.println("═".repeat(45));
        System.out.println("1. Register New Donor");
        System.out.println("2. Record Blood Donation");
        System.out.println("3. Request Blood");
        System.out.println("4. View Blood Inventory");
        System.out.println("5. Search Donor");
        System.out.println("6. Generate Report");
        System.out.println("7. Exit");
        System.out.println("═".repeat(45));
    }

    private void registerDonor(Scanner scanner) {
        System.out.println("\n" + "═".repeat(45));
        System.out.println("DONOR REGISTRATION");
        System.out.println("═".repeat(45));

        System.out.print("Enter Donor ID: ");
        String donorID = scanner.nextLine();

        // Validate duplicate ID
        if (findDonorByID(donorID) != null) {
            System.out.println("❌ Donor ID already exists!");
            return;
        }

        System.out.print("Enter Full Name: ");
        String name = scanner.nextLine();

        System.out.print("Enter Age: ");
        int age = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Enter Blood Group (A+, A-, B+, B-, O+, O-, AB+, AB-): ");
        String bloodGroup = scanner.nextLine().toUpperCase();

        System.out.print("Enter Contact Number: ");
        String contact = scanner.nextLine();

        System.out.print("Enter Email: ");
        String email = scanner.nextLine();

        // Validation
        if (age < 18 || age > 65) {
            System.out.println("❌ Donor age must be between 18-65!");
            return;
        }

        Donor donor = new Donor(donorID, name, age, bloodGroup, contact, email);
        donors.add(donor);

        System.out.println("\n✓ Donor registered successfully!");
        System.out.println("├─ ID: " + donorID);
        System.out.println("├─ Name: " + name);
        System.out.println("├─ Blood Group: " + bloodGroup);
        System.out.println("└─ Registration Date: " + donor.registrationDate);
    }

    private void recordDonation(Scanner scanner) {
        System.out.println("\n" + "═".repeat(45));
        System.out.println("RECORD BLOOD DONATION");
        System.out.println("═".repeat(45));

        System.out.print("Enter Donor ID: ");
        String donorID = scanner.nextLine();

        Donor donor = findDonorByID(donorID);
        if (donor == null) {
            System.out.println("❌ Donor not found!");
            return;
        }

        // Check last donation (must be 56 days gap)
        LocalDate today = LocalDate.now();
        LocalDate lastDonation = donor.lastDonationDate;
        if (lastDonation != null && lastDonation.plusDays(56).isAfter(today)) {
            System.out.println("❌ Donor not eligible. Must wait 56 days between donations!");
            return;
        }

        System.out.print("Enter units collected (1-5): ");
        int units = scanner.nextInt();
        scanner.nextLine();

        if (units < 1 || units > 5) {
            System.out.println("❌ Invalid units!");
            return;
        }

        // Update donation info
        donor.lastDonationDate = today;
        donor.totalDonations++;

        // Update inventory
        updateInventory(donor.bloodGroup, units);

        System.out.println("\n✓ Donation recorded successfully!");
        System.out.println("├─ Donor: " + donor.name);
        System.out.println("├─ Blood Group: " + donor.bloodGroup);
        System.out.println("├─ Units: " + units);
        System.out.println("└─ Date: " + today);
    }

    private void requestBlood(Scanner scanner) {
        System.out.println("\n" + "═".repeat(45));
        System.out.println("REQUEST BLOOD");
        System.out.println("═".repeat(45));

        System.out.print("Enter Request ID: ");
        String requestID = scanner.nextLine();

        System.out.print("Enter Patient Name: ");
        String patientName = scanner.nextLine();

        System.out.print("Enter Blood Group Required: ");
        String bloodGroup = scanner.nextLine().toUpperCase();

        System.out.print("Enter Units Required: ");
        int unitsRequired = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Enter Hospital Name: ");
        String hospital = scanner.nextLine();

        // Check availability
        BloodInventory available = findInventoryByBloodGroup(bloodGroup);
        if (available == null || available.units < unitsRequired) {
            System.out.println("\n❌ Insufficient blood units available!");
            System.out.println("Available: " + (available != null ? available.units : 0) + " units");
            return;
        }

        // Update inventory
        available.units -= unitsRequired;

        BloodRequest request = new BloodRequest(requestID, patientName, bloodGroup, unitsRequired, hospital);
        requests.add(request);

        System.out.println("\n✓ Blood request fulfilled!");
        System.out.println("├─ Request ID: " + requestID);
        System.out.println("├─ Patient: " + patientName);
        System.out.println("├─ Blood Group: " + bloodGroup);
        System.out.println("├─ Units Provided: " + unitsRequired);
        System.out.println("└─ Status: APPROVED");
    }

    private void viewInventory() {
        System.out.println("\n" + "═".repeat(50));
        System.out.println("BLOOD INVENTORY");
        System.out.println("═".repeat(50));

        if (inventory.isEmpty()) {
            System.out.println("📊 Blood Inventory is empty!");
            return;
        }

        System.out.printf("%-15s | %-15s | %-20s\n", "Blood Group", "Units Available", "Status");
        System.out.println("─".repeat(50));

        for (BloodInventory inv : inventory) {
            String status = inv.units > 20 ? "✓ Good Stock" : 
                           inv.units > 10 ? "⚠ Low Stock" : "❌ Critical";
            System.out.printf("%-15s | %-15d | %-20s\n", inv.bloodGroup, inv.units, status);
        }
        System.out.println("═".repeat(50));
    }

    private void searchDonor(Scanner scanner) {
        System.out.print("\nEnter Donor ID or Name to search: ");
        String searchTerm = scanner.nextLine().toLowerCase();

        List<Donor> results = new ArrayList<>();
        for (Donor donor : donors) {
            if (donor.donorID.toLowerCase().contains(searchTerm) || 
                donor.name.toLowerCase().contains(searchTerm)) {
                results.add(donor);
            }
        }

        if (results.isEmpty()) {
            System.out.println("❌ No donors found!");
            return;
        }

        System.out.println("\n" + "═".repeat(80));
        System.out.println("SEARCH RESULTS (" + results.size() + " found)");
        System.out.println("═".repeat(80));

        for (Donor donor : results) {
            System.out.println("\n👤 " + donor.name);
            System.out.println("├─ ID: " + donor.donorID);
            System.out.println("├─ Age: " + donor.age);
            System.out.println("├─ Blood Group: " + donor.bloodGroup);
            System.out.println("├─ Contact: " + donor.contact);
            System.out.println("├─ Total Donations: " + donor.totalDonations);
            System.out.println("└─ Last Donation: " + (donor.lastDonationDate != null ? donor.lastDonationDate : "Never"));
        }
        System.out.println("\n" + "═".repeat(80));
    }

    private void generateReport() {
        System.out.println("\n" + "═".repeat(60));
        System.out.println("SYSTEM REPORT");
        System.out.println("═".repeat(60));
        System.out.println("Generated: " + LocalDate.now());

        System.out.println("\n📊 STATISTICS:");
        System.out.println("├─ Total Registered Donors: " + donors.size());
        System.out.println("├─ Total Blood Requests: " + requests.size());
        System.out.println("├─ Total Inventory Units: " + getTotalInventory());

        int totalDonations = donors.stream().mapToInt(d -> d.totalDonations).sum();
        System.out.println("└─ Total Donations Recorded: " + totalDonations);

        System.out.println("\n🩸 BLOOD GROUP DISTRIBUTION:");
        String[] groups = {"A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"};
        for (String group : groups) {
            long count = donors.stream().filter(d -> d.bloodGroup.equals(group)).count();
            if (count > 0) {
                System.out.println("├─ " + group + ": " + count + " donors");
            }
        }

        System.out.println("\n" + "═".repeat(60));
    }

    private void updateInventory(String bloodGroup, int units) {
        BloodInventory inv = findInventoryByBloodGroup(bloodGroup);
        if (inv == null) {
            inventory.add(new BloodInventory(bloodGroup, units));
        } else {
            inv.units += units;
        }
    }

    private BloodInventory findInventoryByBloodGroup(String bloodGroup) {
        for (BloodInventory inv : inventory) {
            if (inv.bloodGroup.equals(bloodGroup)) {
                return inv;
            }
        }
        return null;
    }

    private Donor findDonorByID(String donorID) {
        for (Donor donor : donors) {
            if (donor.donorID.equals(donorID)) {
                return donor;
            }
        }
        return null;
    }

    private int getTotalInventory() {
        return inventory.stream().mapToInt(i -> i.units).sum();
    }

    private void saveData() {
        saveDonors();
        saveInventory();
        saveRequests();
    }

    private void loadData() {
        loadDonors();
        loadInventory();
        loadRequests();
    }

    private void saveDonors() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DONORS_FILE))) {
            for (Donor d : donors) {
                writer.println(d.donorID + "|" + d.name + "|" + d.age + "|" + d.bloodGroup + "|" + 
                        d.contact + "|" + d.email + "|" + d.totalDonations + "|" + d.lastDonationDate);
            }
        } catch (IOException e) {
            System.out.println("Error saving donors: " + e.getMessage());
        }
    }

    private void loadDonors() {
        try (BufferedReader reader = new BufferedReader(new FileReader(DONORS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 8) {
                    Donor d = new Donor(parts[0], parts[1], Integer.parseInt(parts[2]), parts[3], parts[4], parts[5]);
                    d.totalDonations = Integer.parseInt(parts[6]);
                    if (!parts[7].equals("null")) {
                        d.lastDonationDate = LocalDate.parse(parts[7]);
                    }
                    donors.add(d);
                }
            }
        } catch (FileNotFoundException e) {
            // File doesn't exist yet
        } catch (IOException e) {
            System.out.println("Error loading donors: " + e.getMessage());
        }
    }

    private void saveInventory() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(INVENTORY_FILE))) {
            for (BloodInventory inv : inventory) {
                writer.println(inv.bloodGroup + "|" + inv.units);
            }
        } catch (IOException e) {
            System.out.println("Error saving inventory: " + e.getMessage());
        }
    }

    private void loadInventory() {
        try (BufferedReader reader = new BufferedReader(new FileReader(INVENTORY_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                inventory.add(new BloodInventory(parts[0], Integer.parseInt(parts[1])));
            }
        } catch (FileNotFoundException e) {
            // Initialize with empty blood groups
            for (String group : new String[]{"A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"}) {
                inventory.add(new BloodInventory(group, 0));
            }
        } catch (IOException e) {
            System.out.println("Error loading inventory: " + e.getMessage());
        }
    }

    private void saveRequests() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(REQUESTS_FILE))) {
            for (BloodRequest req : requests) {
                writer.println(req.requestID + "|" + req.patientName + "|" + req.bloodGroup + "|" + 
                        req.unitsRequested + "|" + req.hospital + "|" + req.requestDate);
            }
        } catch (IOException e) {
            System.out.println("Error saving requests: " + e.getMessage());
        }
    }

    private void loadRequests() {
        try (BufferedReader reader = new BufferedReader(new FileReader(REQUESTS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 6) {
                    BloodRequest req = new BloodRequest(parts[0], parts[1], parts[2], 
                            Integer.parseInt(parts[3]), parts[4]);
                    requests.add(req);
                }
            }
        } catch (FileNotFoundException e) {
            // File doesn't exist yet
        } catch (IOException e) {
            System.out.println("Error loading requests: " + e.getMessage());
        }
    }

    // Inner Classes
    static class Donor {
        String donorID, name, bloodGroup, contact, email;
        int age, totalDonations = 0;
        LocalDate registrationDate, lastDonationDate;

        Donor(String donorID, String name, int age, String bloodGroup, String contact, String email) {
            this.donorID = donorID;
            this.name = name;
            this.age = age;
            this.bloodGroup = bloodGroup;
            this.contact = contact;
            this.email = email;
            this.registrationDate = LocalDate.now();
        }
    }

    static class BloodInventory {
        String bloodGroup;
        int units;

        BloodInventory(String bloodGroup, int units) {
            this.bloodGroup = bloodGroup;
            this.units = units;
        }
    }

    static class BloodRequest {
        String requestID, patientName, bloodGroup, hospital;
        int unitsRequested;
        LocalDate requestDate;

        BloodRequest(String requestID, String patientName, String bloodGroup, int unitsRequested, String hospital) {
            this.requestID = requestID;
            this.patientName = patientName;
            this.bloodGroup = bloodGroup;
            this.unitsRequested = unitsRequested;
            this.hospital = hospital;
            this.requestDate = LocalDate.now();
        }
    }
}

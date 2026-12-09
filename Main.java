
import java.util.*;
import java.time.*;
import java.util.stream.*;
import java.util.concurrent.*;
import java.util.function.*;

public class Main {

    // 1. RECORDS
    record Doctor(int id, String name, String specialization, int fee) {}

    record Patient(int id, String name) {}

    record Appointment(int id, String patient, String doctor,
                       LocalDate date, LocalTime time,
                       int fee, String status) {}

    // Sealed interface
    sealed interface Result permits Success, Failure {}

    record Success(Appointment appointment) implements Result {}
    record Failure(String message) implements Result {}

    // 2. insert DATA
    static List<Doctor> doctors = List.of(
        new Doctor(101, "Dr. Amit", "Cardiologist", 800),
        new Doctor(102, "Dr. Priya", "Dermatologist", 600),
        new Doctor(103, "Dr. Rahul", "Neurologist", 1000),
        new Doctor(104, "Dr. Neha", "Dentist", 500),
        new Doctor(105, "Dr. Karan", "Orthopedic", 700)
    );

    static Map<Integer, Patient> patients = Map.of(
        201, new Patient(201, "Rahul"),
        202, new Patient(202, "Aman"),
        203, new Patient(203, "Priya"),
        204, new Patient(204, "Sneha"),
        205, new Patient(205, "Rohit")
    );

    static List<Appointment> appointments = new ArrayList<>();

    static int nextId = 5001;
    static Scanner sc = new Scanner(System.in);

    // 3. MAIN function

    public static void main(String[] args) {

        while (true) {

            System.out.println("""
                
                ===== HOSPITAL MANAGEMENT =====
                1. Display Doctors
                2. Search Doctor
                3. Search Patient
                4. Book Appointment
                5. Display Appointments
                6. Search Appointment 
                7. Cancel Appointment
                8. Display Today's Appointments
                9. Hospital Report
                10. Async Report
                11. Exit
                12. Filter Doctors Fee > 600
                13. Sort Doctors By Fee
                """);

            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1 -> displayDoctors();
                case 2 -> searchDoctor();
                case 3 -> searchPatient();
                case 4 -> bookAppointment();
                case 5 -> displayAppointments();
                case 6 -> searchAppointment();
                case 7 -> cancelAppointment();
                case 8 -> todayAppointments();
                case 9 -> hospitalReport();
                case 10 -> asyncReport();
                case 11 -> {
                    System.out.println("Thank you!");
                    return;
                }
                case 12 -> filterDoctors();
                case 13 -> sortDoctors();
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    // INPUT HELPERS
    static String readString(String msg) {
        System.out.print(msg);
        String s = sc.nextLine().strip();

        while (s.isBlank()) {
            System.out.print("Enter valid input: ");
            s = sc.nextLine().strip();
        }
        return s;
    }

    static int readInt(String msg) {
        while (true) {
            try {
                return Integer.parseInt(readString(msg));
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid number!");
            }
        }
    }

    // ================= MODULE 1 BeGin=================

    // 1)Display all doctors
    static void displayDoctors() {

        Consumer<Doctor> print = d -> System.out.println(d);

        doctors.forEach(print);
    }

    // 2) Search doctor by specialization
    static void searchDoctor() {

        String spec = readString("Enter specialization: ");

        doctors.stream()
            .filter(d -> d.specialization().equalsIgnoreCase(spec))
            .forEach(System.out::println);
    }

    // 3) Search patient by ID
    static void searchPatient() {

        int id = readInt("Enter Patient ID: ");

        Optional<Patient> p = Optional.ofNullable(patients.get(id));

        p.ifPresentOrElse(
            System.out::println,
            () -> System.out.println("Patient not found!")
        );
    }

    // 4) Filter doctors with fee above 600
    static void filterDoctors() {

        Predicate<Doctor> check = d -> d.fee() > 600;

        doctors.stream()
            .filter(check)
            .forEach(System.out::println);
    }

    // 5) Sort doctors by consultation fee
    static void sortDoctors() {

        Function<Doctor, Integer> getFee = Doctor::fee;

        doctors.stream()
            .sorted(Comparator.comparing(getFee))
            .forEach(System.out::println);
    }

   

   
// ================= MODULE 2 Begin =================

// 1) Book an appointment using patient ID and doctor ID
static void bookAppointment() {

    int pid = readInt("Enter Patient ID: ");
    int did = readInt("Enter Doctor ID: ");

    Optional<Patient> patient =
        Optional.ofNullable(patients.get(pid));

    Optional<Doctor> doctor = doctors.stream()
        .filter(d -> d.id() == did)
        .findFirst();

    if (patient.isEmpty() || doctor.isEmpty()) {
        System.out.println("Invalid Patient or Doctor ID!");
        return;
    }

    try {
        LocalDate date = LocalDate.parse(
            readString("Enter date (yyyy-MM-dd): ")
        );

        LocalTime time = LocalTime.parse(
            readString("Enter time (HH:mm): ")
        );

        Result result = createBooking(
            patient.get(), doctor.get(), date, time
        );

        // Pattern matching with switch
        switch (result) {
            case Success s ->
                System.out.println("Booked Successfully!\n" +
                    s.appointment());

            case Failure f ->
                System.out.println(f.message());
        }

    } catch (Exception e) {
        System.out.println("Invalid date or time!");
    }
}


// Create appointment
static Result createBooking(Patient p, Doctor d,
                            LocalDate date, LocalTime time) {

    // Check and preventing duplicate booking for the same doctor, date and time
    boolean duplicate = appointments.stream()
        .anyMatch(a ->
            a.doctor().equals(d.name()) &&
            a.date().equals(date) &&
            a.time().equals(time) &&
            a.status().equals("BOOKED")
        );

    if (duplicate) {
        return new Failure("Doctor slot already booked!");
    }

    // Automatically take fee from doctor's details
    Appointment a = new Appointment(
        nextId++,
        p.name(),
        d.name(),
        date,
        time,
        d.fee(),
        "BOOKED"
    );

    appointments.add(a);

    return new Success(a);
}

// Search appointment using appointment ID
static void searchAppointment() {

    int id = readInt("Enter Appointment ID: ");

    appointments.stream()
        .filter(a -> a.id() == id)
        .findFirst()
        .ifPresentOrElse(
            System.out::println,
            () -> System.out.println("Appointment not found!")
        );
}

// Display all appointments
static void displayAppointments() {

    if (appointments.isEmpty()) {
        System.out.println("No appointments!");
        return;
    }

    appointments.forEach(System.out::println);
}


// Cancel an appointment
static void cancelAppointment() {

    int id = readInt("Enter Appointment ID: ");

    for (int i = 0; i < appointments.size(); i++) {

        Appointment a = appointments.get(i);

        if (a.id() == id) {

            if (a.status().equals("CANCELLED")) {
                System.out.println("Already cancelled!");
                return;
            }

            Appointment updated = new Appointment(
                a.id(), a.patient(), a.doctor(),
                a.date(), a.time(), a.fee(), "CANCELLED"
            );

            appointments.set(i, updated);

            System.out.println("Appointment cancelled!");
            return;
        }
    }

    System.out.println("Appointment not found!");
}


// Display appointments scheduled for today
static void todayAppointments() {

    LocalDate today = LocalDate.now();

    List<Appointment> todayList = appointments.stream()
        .filter(a -> a.date().equals(today))
        .toList();

    if (todayList.isEmpty()) {
        System.out.println("No appointments scheduled for today!");
        return;
    }

    todayList.forEach(System.out::println);
}

// ================= MODULE 2  finished =================





  
// ================= MODULE 3 =================

// Hospital Report
static void hospitalReport() {
     //counting total appointments
    long total = appointments.size();

    // Counting booked appointments
    long booked = appointments.stream()
        .filter(a -> a.status().equals("BOOKED"))
        .count();

        //counting cancelled appointments
    long cancelled = appointments.stream()
        .filter(a -> a.status().equals("CANCELLED"))
        .count();
     
     
     
    //Calculating total revenue from booked appointments. 
    int revenue = appointments.stream()
        .filter(a -> a.status().equals("BOOKED"))
        .mapToInt(Appointment::fee)
        .sum();



    // Group appointments by doctor
    Map<String, Long> doctorWise = appointments.stream()
        .collect(Collectors.groupingBy(
            Appointment::doctor,
            Collectors.counting()
        ));
        

         // Doctor with highest appointments number
     doctorWise.entrySet().stream()
        .max(Map.Entry.comparingByValue())
        .ifPresent(e ->
            System.out.println("Top Doctor: " + e.getKey())
        );

    System.out.println("\n===== HOSPITAL REPORT =====");
    System.out.println("Total Appointments: " + total);
    System.out.println("Booked: " + booked);
    System.out.println("Cancelled: " + cancelled);
    System.out.println("Total Revenue: Rs." + revenue);

    System.out.println("\nDoctor Wise Appointments:");

    doctorWise.forEach((name, count) ->
        System.out.println(name + " : " + count)
    );
   
}


// ================= ASYNC REPORT =================

static void asyncReport() {

    ExecutorService service =
        Executors.newFixedThreadPool(2);

    try {

        // Task 1: Appointment statistics
        Callable<Long> task1 = () ->
            appointments.stream()
                .filter(a -> a.status().equals("BOOKED"))
                .count();

        // Task 2: Total revenue
        Callable<Integer> task2 = () ->
            appointments.stream()
                .filter(a -> a.status().equals("BOOKED"))
                .mapToInt(Appointment::fee)
                .sum();

        Future<Long> f1 = service.submit(task1);
        Future<Integer> f2 = service.submit(task2);

        // Get results
        long booked = f1.get();
        int revenue = f2.get();

        // Generate report using CompletableFuture
        CompletableFuture
            .supplyAsync(() -> "===== ASYNC REPORT =====")
            .thenApply(title ->
                title + "\nBooked Appointments: " + booked
                + "\nTotal Revenue: Rs." + revenue
            )
            .thenAccept(System.out::println)
            .join();

    } catch (Exception e) {
        System.out.println("Report error!");
    } finally {
        service.shutdown();
    }
}

// ================= MODULE 3 completed =================  
}

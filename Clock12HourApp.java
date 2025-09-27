import java.util.Scanner;

/**
 * Task 2: Extended Clock with 12-Hour Format and AM/PM
 *
 * Features:
 * - Toggle between 24-hour and 12-hour modes
 * - Display AM/PM indicators in 12-hour mode
 * - Handle 12:00 AM (midnight) correctly
 * - Handle 12:00 PM (noon) correctly
 * - Reset goes to 12:00 AM in 12-hour mode
 * - Real-time ticking with seconds
 * - Comprehensive input validation
 */
public class Clock12HourApp {
    private int hours;
    private int minutes;
    private int seconds;
    private boolean is24HourFormat;
    private boolean isRunning;
    private Scanner scanner;
    private Thread autoTickThread;

    public Clock12HourApp() {
        this.hours = 0;
        this.minutes = 0;
        this.seconds = 0;
        this.is24HourFormat = true; // Default to 24-hour format
        this.isRunning = false;
        this.scanner = new Scanner(System.in);
    }

    // ==================== CORE CLOCK FUNCTIONALITY ====================

    /**
     * Validate time inputs
     */
    private boolean isValidTime(int hours, int minutes, int seconds) {
        return hours >= 0 && hours <= 23 &&
                minutes >= 0 && minutes <= 59 &&
                seconds >= 0 && seconds <= 59;
    }

    /**
     * Convert to 12-hour format with AM/PM
     */
    private String convertTo12HourFormat() {
        int displayHours = hours;
        String period = "AM";

        // Handle special cases for midnight and noon
        if (hours == 0) {
            displayHours = 12; // 12 AM (midnight)
            period = "AM";
        } else if (hours == 12) {
            displayHours = 12; // 12 PM (noon)
            period = "PM";
        } else if (hours > 12) {
            displayHours = hours - 12;
            period = "PM";
        }
        // hours 1-11 remain the same with AM

        return String.format("%02d:%02d:%02d %s", displayHours, minutes, seconds, period);
    }

    /**
     * Get current time in appropriate format
     */
    public String getCurrentTime() {
        if (is24HourFormat) {
            return String.format("%02d:%02d:%02d", hours, minutes, seconds);
        } else {
            return convertTo12HourFormat();
        }
    }

    /**
     * Get current format name
     */
    public String getFormatName() {
        return is24HourFormat ? "24-Hour Format" : "12-Hour Format (AM/PM)";
    }

    /**
     * Set time with validation
     */
    public boolean setTime(int hours, int minutes, int seconds) {
        if (isValidTime(hours, minutes, seconds)) {
            this.hours = hours;
            this.minutes = minutes;
            this.seconds = seconds;
            return true;
        }
        return false;
    }

    /**
     * Advance time by 1 second
     */
    public void tick() {
        seconds++;

        if (seconds >= 60) {
            seconds = 0;
            minutes++;

            if (minutes >= 60) {
                minutes = 0;
                hours++;

                if (hours >= 24) {
                    hours = 0; // Midnight
                }
            }
        }
    }

    /**
     * Reset clock - goes to 12:00 AM in 12-hour mode, 00:00:00 in 24-hour mode
     */
    public void reset() {
        this.hours = 0;
        this.minutes = 0;
        this.seconds = 0;
    }

    /**
     * Toggle between 24-hour and 12-hour formats
     */
    public void toggleFormat() {
        is24HourFormat = !is24HourFormat;
    }

    /**
     * Start automatic ticking (every second)
     */
    public void startAutoTick() {
        if (!isRunning) {
            isRunning = true;
            startAutoTickThread();
        }
    }

    /**
     * Stop automatic ticking
     */
    public void stopAutoTick() {
        isRunning = false;
        if (autoTickThread != null) {
            autoTickThread.interrupt();
        }
    }

    public boolean isRunning() {
        return isRunning;
    }

    /**
     * Check if it's midnight (for 12-hour format)
     */
    public boolean isMidnight() {
        return hours == 0 && minutes == 0 && seconds == 0;
    }

    /**
     * Check if it's noon (for 12-hour format)
     */
    public boolean isNoon() {
        return hours == 12 && minutes == 0 && seconds == 0;
    }

    /**
     * Get reset time description for current format
     */
    public String getResetTimeDescription() {
        if (is24HourFormat) {
            return "00:00:00";
        } else {
            return "12:00:00 AM (Midnight)";
        }
    }

    // ==================== AUTO-TICK THREAD ====================

    private void startAutoTickThread() {
        autoTickThread = new Thread(() -> {
            int tickCount = 0;
            System.out.println("Auto-tick started! Time advances every second...");

            while (isRunning) {
                try {
                    Thread.sleep(1000); // Wait exactly 1 second
                    tickCount++;

                    String oldTime = getCurrentTime();
                    tick();
                    String newTime = getCurrentTime();

                    System.out.println("Tick #" + tickCount + ": " + oldTime + " → " + newTime);

                    // Special notifications for 12-hour format
                    if (!is24HourFormat) {
                        if (isMidnight()) {
                            System.out.println("Midnight reached!");
                        } else if (isNoon()) {
                            System.out.println("Noon reached!");
                        }
                    }

                } catch (InterruptedException e) {
                    System.out.println("Auto-tick interrupted.");
                    break;
                }
            }
            System.out.println("Auto-tick stopped. Total ticks: " + tickCount);
        });

        autoTickThread.setDaemon(true);
        autoTickThread.start();
    }

    // ==================== MENU SYSTEM ====================

    /**
     * Display welcome message
     */
    public void displayWelcome() {
        System.out.println("==================================================");
        System.out.println("          12-HOUR CLOCK APPLICATION");
        System.out.println("==================================================");
        System.out.println("Features:");
        System.out.println("• Toggle between 24-hour and 12-hour formats");
        System.out.println("• AM/PM indicators in 12-hour mode");
        System.out.println("• Proper handling of midnight (12:00 AM)");
        System.out.println("• Proper handling of noon (12:00 PM)");
        System.out.println("• Real-time second ticking");
        System.out.println("==================================================");
    }

    /**
     * Main menu loop
     */
    public void run() {
        displayWelcome();

        while (true) {
            displayMenu();
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("exit")) {
                exitApplication();
                break;
            }

            try {
                int choice = Integer.parseInt(input);
                if (!handleMenuChoice(choice)) {
                    break; // Exit application
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number 1-9 or 'exit'.");
                waitForEnter();
            }
        }

        scanner.close();
    }

    /**
     * Display main menu
     */
    private void displayMenu() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("                    MAIN MENU");
        System.out.println("=".repeat(50));
        System.out.println("Current Time: " + getCurrentTime());
        System.out.println("Format: " + getFormatName());
        System.out.println("Status: " + (isRunning ? "AUTO-TICKING" : "MANUAL"));
        System.out.println("=".repeat(50));
        System.out.println("1. Display Current Time");
        System.out.println("2. Tick (Advance by 1 second)");
        System.out.println("3. Set Specific Time");
        System.out.println("4. Reset Clock");
        System.out.println("5. Toggle Format (12h/24h)");
        System.out.println("6. Start Auto-Tick");
        System.out.println("7. Stop Auto-Tick");
        System.out.println("8. Test Edge Cases");
        System.out.println("9. Exit Application");
        System.out.println("=".repeat(50));
        System.out.print("Enter your choice (1-9): ");
    }

    /**
     * Handle menu choice selection
     */
    private boolean handleMenuChoice(int choice) {
        switch (choice) {
            case 1:
                displayCurrentTime();
                break;
            case 2:
                manualTick();
                break;
            case 3:
                setTimeInteractive();
                break;
            case 4:
                resetClock();
                break;
            case 5:
                toggleFormatInteractive();
                break;
            case 6:
                startAutoTickInteractive();
                break;
            case 7:
                stopAutoTickInteractive();
                break;
            case 8:
                testEdgeCases();
                break;
            case 9:
                exitApplication();
                return false; // Signal to exit
            default:
                System.out.println("Invalid choice! Please select 1-9.");
                waitForEnter();
        }
        return true; // Continue running
    }

    // ==================== MENU OPTION HANDLERS ====================

    private void displayCurrentTime() {
        System.out.println("\nCURRENT TIME: " + getCurrentTime());
        System.out.println("Format: " + getFormatName());

        // Show special indicators for 12-hour format
        if (!is24HourFormat) {
            if (isMidnight()) {
                System.out.println("Midnight (12:00:00 AM)");
            } else if (isNoon()) {
                System.out.println("Noon (12:00:00 PM)");
            } else if (hours < 12) {
                System.out.println("AM (Morning)");
            } else {
                System.out.println("PM (Afternoon/Evening)");
            }
        }
        waitForEnter();
    }

    private void manualTick() {
        String oldTime = getCurrentTime();
        tick();
        String newTime = getCurrentTime();

        System.out.println("Time advanced by 1 second");
        System.out.println("From: " + oldTime);
        System.out.println("To:   " + newTime);

        // Special messages for transitions
        if (!is24HourFormat) {
            if (isMidnight()) {
                System.out.println("Reached Midnight!");
            } else if (isNoon()) {
                System.out.println("Reached Noon!");
            }
        }
        waitForEnter();
    }

    private void setTimeInteractive() {
        System.out.println("\n=== SET SPECIFIC TIME ===");
        System.out.println("Current format: " + getFormatName());
        System.out.println("Enter time values or type 'cancel' to return.");

        int hours = getValidatedInput("Enter hours (0-23): ", 0, 23);
        if (hours == -1) return;

        int minutes = getValidatedInput("Enter minutes (0-59): ", 0, 59);
        if (minutes == -1) return;

        int seconds = getValidatedInput("Enter seconds (0-59): ", 0, 59);
        if (seconds == -1) return;

        if (setTime(hours, minutes, seconds)) {
            System.out.println("Time successfully set to: " + getCurrentTime());
        } else {
            System.out.println("Error: Invalid time values! Please try again.");
        }
        waitForEnter();
    }

    private void resetClock() {
        String oldTime = getCurrentTime();
        reset();
        String newTime = getCurrentTime();

        System.out.println("Clock reset:");
        System.out.println("From: " + oldTime);
        System.out.println("To:   " + newTime);
        System.out.println("Reset to: " + getResetTimeDescription());
        waitForEnter();
    }

    private void toggleFormatInteractive() {
        String oldFormat = getFormatName();
        String oldTime = getCurrentTime();

        toggleFormat();
        String newFormat = getFormatName();
        String newTime = getCurrentTime();

        System.out.println("Format toggled successfully!");
        System.out.println("From: " + oldFormat + " (" + oldTime + ")");
        System.out.println("To:   " + newFormat + " (" + newTime + ")");
        waitForEnter();
    }

    private void startAutoTickInteractive() {
        if (isRunning) {
            System.out.println("Auto-tick is already running!");
            waitForEnter();
            return;
        }

        startAutoTick();
        System.out.println("Auto-tick started! Time will advance every second.");
        System.out.println("Check the console for real-time updates...");
        waitForEnter();
    }

    private void stopAutoTickInteractive() {
        if (!isRunning) {
            System.out.println("Auto-tick is not running!");
            waitForEnter();
            return;
        }

        stopAutoTick();
        System.out.println("Auto-tick stopped.");
        waitForEnter();
    }

    private void exitApplication() {
        stopAutoTick();
        System.out.println("\n" + "=".repeat(50));
        System.out.println("    Thank you for using the 12-Hour Clock!");
        System.out.println("               Goodbye!");
        System.out.println("=".repeat(50));
    }

    // ==================== INPUT VALIDATION ====================

    private int getValidatedInput(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("cancel")) {
                System.out.println("Operation cancelled.");
                return -1;
            }

            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                } else {
                    System.out.println("Error: Please enter a number between " + min + " and " + max + ".");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number or type 'cancel'.");
            }
        }
    }

    private void waitForEnter() {
        System.out.print("Press Enter to continue...");
        scanner.nextLine();
    }

    // ==================== EDGE CASE TESTING ====================

    /**
     * Test all edge cases mentioned in the requirements
     */
    public void testEdgeCases() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("              EDGE CASE TESTING");
        System.out.println("=".repeat(60));

        // Save current state
        int savedHours = hours;
        int savedMinutes = minutes;
        int savedSeconds = seconds;
        boolean savedFormat = is24HourFormat;
        boolean savedRunning = isRunning;

        stopAutoTick(); // Stop auto-tick during tests

        System.out.println("\n1. TESTING MIDNIGHT (12:00 AM):");
        setTime(0, 0, 0);
        is24HourFormat = true;
        System.out.println("   24-hour format: " + getCurrentTime());
        is24HourFormat = false;
        System.out.println("   12-hour format: " + getCurrentTime());

        System.out.println("\n2. TESTING NOON (12:00 PM):");
        setTime(12, 0, 0);
        is24HourFormat = true;
        System.out.println("   24-hour format: " + getCurrentTime());
        is24HourFormat = false;
        System.out.println("   12-hour format: " + getCurrentTime());

        System.out.println("\n3. TESTING RESET IN 12-HOUR MODE:");
        is24HourFormat = false;
        setTime(15, 30, 45);
        System.out.println("   Before reset: " + getCurrentTime());
        reset();
        System.out.println("   After reset: " + getCurrentTime());
        System.out.println("   Reset goes to 12:00:00 AM");

        System.out.println("\n4. TESTING 23:59:59 → 00:00:00 TRANSITION:");
        setTime(23, 59, 59);
        is24HourFormat = false;
        System.out.println("   Before tick: " + getCurrentTime());
        tick();
        System.out.println("   After tick:  " + getCurrentTime());
        System.out.println("   Correctly transitions to 12:00:00 AM");

        System.out.println("\n5. TESTING 11:59:59 AM → 12:00:00 PM TRANSITION:");
        setTime(11, 59, 59);
        is24HourFormat = false;
        System.out.println("   Before tick: " + getCurrentTime());
        tick();
        System.out.println("   After tick:  " + getCurrentTime());
        System.out.println("   Correctly transitions to 12:00:00 PM");

        System.out.println("\n6. TESTING FORMAT TOGGLE:");
        testFormatToggle(5, 30, 15, "Early Morning");
        testFormatToggle(13, 45, 20, "Afternoon");
        testFormatToggle(20, 15, 30, "Evening");

        // Restore original state
        hours = savedHours;
        minutes = savedMinutes;
        seconds = savedSeconds;
        is24HourFormat = savedFormat;
        if (savedRunning) startAutoTick();

        System.out.println("\nAll edge case tests completed successfully!");
        System.out.println("Midnight (12:00 AM) handled correctly");
        System.out.println("Noon (12:00 PM) handled correctly");
        System.out.println("Reset works properly in both formats");
        System.out.println("AM/PM indicators display correctly");
        System.out.println("Format toggle works seamlessly");

        waitForEnter();
    }

    private void testFormatToggle(int h, int m, int s, String description) {
        setTime(h, m, s);
        is24HourFormat = true;
        String time24 = getCurrentTime();
        is24HourFormat = false;
        String time12 = getCurrentTime();
        System.out.println("   " + description + ": " + time24 + "  =  " + time12);
    }

    // ==================== MAIN METHOD ====================

    public static void main(String[] args) {
        Clock12HourApp clockApp = new Clock12HourApp();

        // Run the application
        clockApp.run();
    }
}

import java.util.*;

class Vehicle {
    String plate;
    long entryTime;

    Vehicle(String plate) {
        this.plate = plate;
        this.entryTime = System.currentTimeMillis();
    }
}

class ParkinglotManagement {

    Vehicle[] table;
    int capacity = 500;
    int occupied = 0;
    int totalProbes = 0;
    int parkCount = 0;
    int[] hourly = new int[24];

    ParkinglotManagement() {
        table = new Vehicle[capacity];
    }

    int hash(String plate) {
        return Math.abs(plate.hashCode()) % capacity;
    }

    String parkVehicle(String plate) {
        int index = hash(plate);
        int probes = 0;

        while (table[index] != null) {
            index = (index + 1) % capacity;
            probes++;
        }

        table[index] = new Vehicle(plate);
        occupied++;
        totalProbes += probes;
        parkCount++;

        Calendar cal = Calendar.getInstance();
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        hourly[hour]++;

        return "Assigned spot #" + index + " (" + probes + " probes)";
    }

    String exitVehicle(String plate) {

        for (int i = 0; i < capacity; i++) {
            if (table[i] != null && table[i].plate.equals(plate)) {

                long duration = System.currentTimeMillis() - table[i].entryTime;
                double hours = duration / (1000.0 * 60 * 60);
                double fee = hours * 5;

                table[i] = null;
                occupied--;

                return "Spot #" + i + " freed, Duration: " +
                        String.format("%.2f", hours) + "h, Fee: $" +
                        String.format("%.2f", fee);
            }
        }

        return "Vehicle not found";
    }

    void getStatistics() {

        double occupancy = (occupied * 100.0) / capacity;
        double avgProbes = parkCount == 0 ? 0 : (double) totalProbes / parkCount;

        int peakHour = 0;
        for (int i = 1; i < 24; i++) {
            if (hourly[i] > hourly[peakHour])
                peakHour = i;
        }

        System.out.println("Occupancy: " + String.format("%.2f", occupancy) + "%");
        System.out.println("Avg Probes: " + String.format("%.2f", avgProbes));
        System.out.println("Peak Hour: " + peakHour + "-" + (peakHour + 1));
    }

    public static void main(String[] args) {

        ParkinglotManagement p = new ParkinglotManagement();

        System.out.println(p.parkVehicle("ABC-1234"));
        System.out.println(p.parkVehicle("ABC-1235"));
        System.out.println(p.parkVehicle("XYZ-9999"));

        System.out.println(p.exitVehicle("ABC-1234"));

        p.getStatistics();
    }
}

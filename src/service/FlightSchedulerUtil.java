package service;

import dao.*;
import model.Flight;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

public class FlightSchedulerUtil {

    private static final String[] flightNames = {
            "Emirates Boeing 777", "Airbus", "Indigo 765",
            "Emirates Boeing 375", "Singapore Airlines"
    };
    private static final String[] cities = { "Delhi", "Mumbai", "Dubai", "Singapore", "USA" };

    public static void generateFlightsForWeek(Connection conn) {
        try {
            // --- 1. Check log table ---
            String query = "SELECT last_schedule_date, schedule_count FROM flight_schedule_log ORDER BY id DESC LIMIT 1";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            LocalDate lastScheduleDate = null;
            int scheduleCount = 0;

            if (rs.next()) {
                lastScheduleDate = rs.getDate("last_schedule_date").toLocalDate();
                scheduleCount = rs.getInt("schedule_count");
            }

            LocalDate today = LocalDate.now();

            // --- 2. If already 2 times in last 10 days → block ---
            if (scheduleCount >= 2 && !today.isAfter(lastScheduleDate.plusDays(10))) {
                System.out.println("❌ Max schedules reached. Next allowed on " + lastScheduleDate.plusDays(10));
                return;
            }

            // --- 3. Reset if cooldown passed ---
            if (lastScheduleDate == null || today.isAfter(lastScheduleDate.plusDays(10))) {
                scheduleCount = 0;
            }

            // --- 4. Your existing scheduling logic ---
            FlightDAO dao = new FlightDAO();
            Random rand = new Random();

            for (int d = 0; d < 7; d++) {
                LocalDate date = today.plusDays(d);

                try {
                    List<String> cityList = new ArrayList<>(Arrays.asList(cities));
                    Collections.shuffle(cityList);
                    List<String> flightList = new ArrayList<>(Arrays.asList(flightNames));
                    Collections.shuffle(flightList);

                    Set<Integer> usedGateways = new HashSet<>();
                    Map<Integer,Integer> runwayCount = new HashMap<>();

                    for (int i = 0; i < 4; i++) {
                        boolean isTakeoff = i < 2;
                        String from = isTakeoff ? "Ahmedabad" : cityList.get(i-2);
                        String to = isTakeoff ? cityList.get(i) : "Ahmedabad";
                        String flightName = flightList.get(i % flightList.size());

                        int hour;
                        do { hour = rand.nextInt(16) + 6; } while (runwayCount.getOrDefault(hour,0) >= 2);
                        runwayCount.put(hour, runwayCount.getOrDefault(hour,0)+1);

                        LocalDateTime takeoff = LocalDateTime.of(date, LocalTime.of(hour,0));
                        LocalDateTime landing = takeoff.plusHours(2);

                        int gateway;
                        do { gateway = rand.nextInt(5)+1; } while (usedGateways.contains(gateway));
                        usedGateways.add(gateway);

                        Flight f = new Flight();
                        f.setFlightName(flightName);
                        f.setFromCity(from);
                        f.setToCity(to);
                        f.setTakeoffTime(takeoff);
                        f.setLandingTime(landing);
                        f.setPrice(2500 + rand.nextInt(5500));
                        f.setMaxSeats(60);
                        f.setGatewayNo(gateway);

                        int fid = dao.addFlightReturnId(f);
                        if (fid > 0) new SeatDAO().generateSeatsForFlight(fid, 10, 6);

                        System.out.println("Scheduled flight " + flightName + " " + from + "->" + to + " at " + takeoff);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            // --- 5. Update log table ---
            String insert = "INSERT INTO flight_schedule_log (last_schedule_date, schedule_count) VALUES (?, ?)";
            PreparedStatement ps = conn.prepareStatement(insert);
            ps.setDate(1, java.sql.Date.valueOf(today));
            ps.setInt(2, scheduleCount + 1);
            ps.executeUpdate();

            System.out.println("✅ Flights scheduled successfully for 7 days!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

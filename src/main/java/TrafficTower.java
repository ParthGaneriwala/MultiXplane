import gov.nasa.xpc.XPlaneConnect;
import gov.nasa.xpc.ViewType;

public class TrafficTower {
    // Simple helper to convert nm/kt to meters & degrees per update
    static double nmToMeters(double nm) { return nm * 1852.0; }
    static double ktToMps(double kt) { return kt * 0.514444; }

    public static void main(String[] args) {
        // Center of the pattern (approx over KSFO bay)
        final double centerLat = 37.624;   // deg
        final double centerLon = -122.37;  // deg
        final double altMSL     = 900.0;   // meters (~3000 ft)
        final double speedKt    = 180.0;   // groundspeed for all traffic
        final double updateHz   = 10.0;    // update rate
        final double dt         = 1.0 / updateHz;

        // Three circular tracks with different radii
        final double[] radiusNm = { 2.0, 3.5, 5.0 }; // nm
        final double[] startDeg = {   0.0, 120.0, 240.0 }; // starting angles

        // optional: tune COM1 (player) to a "tower" freq (118.700)
        final String com1HzDref = "sim/cockpit2/radios/actuators/com1_frequency_hz"; // integer Hz
        final float   com1Hz    = 118700.0f; // 118.700 MHz => 118700 Hz

        try (XPlaneConnect xpc = new XPlaneConnect()) {
            // optional: set camera view (Windows only)
            // xpc.sendVIEW(ViewType.Chase);

            // Tell the user what’s happening
            xpc.sendTEXT("Tower: spawning 3 AI targets…", 80, -1); // left=80px, default Y
            // Set player COM1 (purely cosmetic for this demo)
            try {
                xpc.sendDREF(com1HzDref, new float[]{com1Hz});
            } catch (Exception ignored) { /* dataref may vary by XP version/aircraft */ }

            // Place three AI aircraft at initial positions
            for (int i = 0; i < 3; i++) {
                double thetaDeg = startDeg[i];
                double rMeters  = nmToMeters(radiusNm[i]);

                // Convert offset meters to lat/lon approx (small-distance equirectangular)
                double dLat = (rMeters * Math.cos(Math.toRadians(thetaDeg))) / 111_320.0; // deg/m
                double dLon = (rMeters * Math.sin(Math.toRadians(thetaDeg))) /
                        (111_320.0 * Math.cos(Math.toRadians(centerLat)));

                float[] posi = new float[] {
                        (float)(centerLat + dLat),     // lat (deg)
                        (float)(centerLon + dLon),     // lon (deg)
                        (float) altMSL,                // alt (m MSL)
                        0f, 0f,
                        (float)((thetaDeg + 90) % 360),// true heading tangent to circle
                        1f                              // gear down (shows well)
                };
                xpc.sendPOSI(posi, i + 1); // multiplayer aircraft index: 1..3
            }

            xpc.sendTEXT("Tower: cleared to circle—maintain 3000 ft, 180 kt.", 80, -1);

            // Animate for ~2 minutes
            final int steps = (int)(120 * updateHz);
            double[] theta = { Math.toRadians(startDeg[0]),
                    Math.toRadians(startDeg[1]),
                    Math.toRadians(startDeg[2]) };

            double speedMps = ktToMps(speedKt);
            for (int k = 0; k < steps; k++) {
                for (int i = 0; i < 3; i++) {
                    double rMeters = nmToMeters(radiusNm[i]);
                    // angular rate = v / r
                    double omega = speedMps / rMeters; // rad/s
                    theta[i] = (theta[i] + omega * dt) % (2 * Math.PI);

                    double dLat = (rMeters * Math.cos(theta[i])) / 111_320.0;
                    double dLon = (rMeters * Math.sin(theta[i])) /
                            (111_320.0 * Math.cos(Math.toRadians(centerLat)));
                    double hdg  = Math.toDegrees(theta[i]) + 90.0;

                    float[] posi = new float[] {
                            (float)(centerLat + dLat),
                            (float)(centerLon + dLon),
                            (float) altMSL,
                            0f, 0f,
                            (float)((hdg % 360 + 360) % 360),
                            1f
                    };
                    xpc.sendPOSI(posi, i + 1); // keep driving AI slots 1..3
                }

                // simple “ATC” callouts
                if (k == (int)(10 * updateHz)) {
                    xpc.sendTEXT("Tower: Traffic 12 o’clock, 3 miles.", 80, -1);
                }
                if (k == (int)(60 * updateHz)) {
                    xpc.sendTEXT("Tower: All traffic report abeam.", 80, -1);
                }

                try { Thread.sleep((long)(dt * 1000)); } catch (InterruptedException ignored) {}
            }

            xpc.sendTEXT("Tower: demo complete—traffic terminating.", 80, -1);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}

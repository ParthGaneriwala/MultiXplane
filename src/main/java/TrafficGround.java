import gov.nasa.xpc.XPlaneConnect;

public class TrafficGround {
    static double mPerDegLat(double latDeg) { return 111_320.0; }
    static double mPerDegLon(double latDeg) { return 111_320.0 * Math.cos(Math.toRadians(latDeg)); }

    // place one AI aircraft "forward" meters straight ahead of the player's heading
    static void placeAhead(XPlaneConnect xpc, float[] posi0, double forwardMeters, int aiIndex) throws Exception {
        double lat = posi0[0];
        double lon = posi0[1];
        double alt = posi0[2];   // meters MSL; assumes roughly same runway elevation ahead
        double hdg = posi0[5];   // degrees true

        double rad = Math.toRadians(hdg);
        double dLat = (forwardMeters * Math.cos(rad)) / mPerDegLat(lat);
        double dLon = (forwardMeters * Math.sin(rad)) / mPerDegLon(lat);

        float[] ai = new float[] {
                (float)(lat + dLat),
                (float)(lon + dLon),
                (float)alt,  // keep on ground at same MSL as player
                0f, 0f,
                (float)hdg,  // same heading as player
                1f           // gear down
        };
        xpc.sendPOSI(ai, aiIndex);
    }

    public static void main(String[] args) {
        // tweak these if you want a different spacing or count
        final double[] spacings = { 100.0, 200.0, 300.0 }; // meters ahead of you for AI #1..#3
        final double hz = 10.0;    // keep them held in place
        final double seconds = 30; // how long to keep updating

        try (XPlaneConnect xpc = new XPlaneConnect()) {
            // read player position/heading
            float[] posi0 = xpc.getPOSI(0);

            // initial placement
            for (int i = 0; i < spacings.length; i++) {
                placeAhead(xpc, posi0, spacings[i], i + 1); // AI indices 1..3
            }
            xpc.sendTEXT("Queued 3 AI ahead on the runway", 80, -1);

            // hold them steady for a while (prevents physics drift)
            int steps = (int)(seconds * hz);
            long sleepMs = (long)(1000.0 / hz);
            for (int k = 0; k < steps; k++) {
                // refresh player pose in case you’ve slewed/turned
                posi0 = xpc.getPOSI(0);
                for (int i = 0; i < spacings.length; i++) {
                    placeAhead(xpc, posi0, spacings[i], i + 1);
                }
                Thread.sleep(sleepMs);
            }

            xpc.sendTEXT("Lineup hold complete", 80, -1);
            System.out.println("Done. You should see 3 AI in front of you.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

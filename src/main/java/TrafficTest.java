import gov.nasa.xpc.XPlaneConnect;

public class TrafficTest {
    public static void main(String[] args) {
        try (XPlaneConnect xpc = new XPlaneConnect()) {
            // 1. Read your own aircraft position (slot 0)
            float[] posi0 = xpc.getPOSI(0);
            double lat = posi0[0];
            double lon = posi0[1];
            double alt = 1000.0; // meters MSL (~3300 ft)

            // 2. Define offsets (in degrees ~0.01 ≈ 1 km)
            double offset = 0.01;

            // AI 1: ~1 km north
            float[] ai1 = new float[]{
                    (float)(lat + offset), (float)lon, (float)alt,
                    0f, 0f, 0f, 1f
            };
            xpc.sendPOSI(ai1, 1);

            // AI 2: ~1 km east
            float[] ai2 = new float[]{
                    (float)lat, (float)(lon + offset), (float)alt,
                    0f, 0f, 90f, 1f
            };
            xpc.sendPOSI(ai2, 2);

            // AI 3: ~1 km south
            float[] ai3 = new float[]{
                    (float)(lat - offset), (float)lon, (float)alt,
                    0f, 0f, 180f, 1f
            };
            xpc.sendPOSI(ai3, 3);

            // Optional: message
            xpc.sendTEXT("Spawned 3 test AI aircraft at 3300 ft", 80, -1);

            System.out.println("Done. Use Shift+5 to cycle views and spot AI planes.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

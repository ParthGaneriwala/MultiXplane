# MultiXplane

Small Java programs that add AI traffic to [X-Plane](https://www.x-plane.com/) through NASA's [XPlaneConnect](https://github.com/nasa/XPlaneConnect). They are meant for testing multi aircraft scenarios.

## Programs

| Class | What it does |
|---|---|
| `TrafficTest` | Places three AI aircraft about 1 km north, east and south of you at 3,300 ft |
| `TrafficGround` | Places three AI aircraft 100, 200 and 300 m ahead of you on the runway and holds them there for 30 seconds |
| `TrafficTower` | Flies three AI aircraft in circles of 2, 3.5 and 5 nm at 180 kt around KSFO, and tunes COM1 to 118.700 |

## Requirements

- Java 15 or later
- X-Plane with the XPlaneConnect plugin installed
- The XPlaneConnect jar on the classpath. The `pom.xml` does not declare it, so add it yourself.

## Running

Start X-Plane, load a flight, then run one of the classes with the XPlaneConnect jar on the classpath. Positions come from your own aircraft (slot 0), and AI aircraft use slots 1 to 3.

## License

MIT. See [LICENSE](LICENSE).

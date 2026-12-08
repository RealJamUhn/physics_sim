# Gravity Ball: an N-body orbit simulator in Java

A small Java Swing program that simulates any number of bodies attracting each other under Newtonian gravity. You set each body's mass, position, velocity, size, image and trail color, then watch the orbits.

## How it works

- Every pair of bodies attracts with F = G·m1·m2 / r², with G = 6.674e-11.
- Each timer tick advances the simulation by a fixed 5 seconds of simulated time. The net force on each body at the start of the tick updates its velocity, and the updated velocity then moves the body (semi-implicit Euler). All forces are computed before any body moves.
- Bodies that touch merge into one. Mass and momentum are conserved, so the merged body moves at the combined velocity.
- Arithmetic on masses and velocities uses `BigDecimal` because masses can be as large as 1e30 kg.

Units: mass in kg, velocity in m/s, and position and diameter in pixels. One pixel is treated as 1 km, so the window is 600 x 600 km.

## Run it

Needs a JDK (tested with Java 21). From the repository root:

    cd PhysicsSimulator
    javac -d bin src/*.java
    java -cp bin GravityBall

Run it from inside `PhysicsSimulator`, because the images (`earth.png`, `moon.png`, `sun.png`) are loaded by relative path.

A series of dialog boxes asks for the number of bodies, then for each body its mass, x and y position, x and y velocity, diameter, object name and trail color.

## Example: a planet orbiting a star

Enter 2 objects, then:

| | Object 1 | Object 2 |
|---|---|---|
| Mass | 500000000000000000000 | 1000000000000000 |
| X position | 300 | 500 |
| Y position | 300 | 300 |
| X velocity | 0 | 0 |
| Y velocity | 0 | 408 |
| Diameter | 70 | 30 |
| Object | sun | earth |
| Trail color | yellow | cyan |

Object 2 starts 200 km from object 1 at close to the circular-orbit speed, so it should orbit with a radius that stays near 200 km.

## Limitations

- Positions, velocities and diameters are whole numbers.
- "Object" must be `sun`, `earth` or `moon`, the only images included. Any other name draws nothing.
- Trail color must be a name from `java.awt.Color` (for example `yellow` or `cyan`).
- The speed on screen depends on your computer, because each tick advances a fixed 5 seconds regardless of how long it takes to draw.
- The window size is fixed. A body that leaves the 600 x 600 area is still simulated but not visible.
- There is no input validation. A blank or non-numeric entry crashes the program.

Claude wrote this README, and I verified its accuracy.

License: MIT.

package de.niclasl.teamwar.worldgen.density;

public final class IslandDensity {

    private IslandDensity() {}

    public static double calculate(
            double x,
            double z,
            double centerX,
            double centerZ,
            double radius
    ) {
        double dx = x - centerX;
        double dz = z - centerZ;

        double distance = Math.sqrt(dx * dx + dz * dz);
        double density = 1.0 - (distance / radius);

        return Math.max(-1.0, density);
    }

    public static boolean isInside(
            double x,
            double z,
            double centerX,
            double centerZ,
            double radius,
            double surfaceThreshold
    ) {
        double dx = x - centerX;
        double dz = z - centerZ;

        double distance = Math.sqrt(dx * dx + dz * dz);
        double density = 1.0 - (distance / radius);

        return density > surfaceThreshold;
    }
}
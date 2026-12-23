package me.camm.productions.fortressguns.Core.Explosion.Explosions.Functional;

import me.camm.productions.fortressguns.Core.Explosion.Abstract.ExplosionFunctional;
import me.camm.productions.fortressguns.Core.Explosion.Effect.EffectArson;
import me.camm.productions.fortressguns.Util.Math.Tuple2;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.Fire;
import org.bukkit.entity.Entity;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;
import me.camm.productions.fortressguns.FortressGuns;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public class ExplosionArson extends ExplosionFunctional {

    private boolean penetrate;
    public ExplosionArson (double x, double y, double z, World world, float radius, Entity source, boolean destructive, boolean penetrate) {
        super(x, y, z, world, radius, destructive, source);
        this.penetrate = penetrate;
    }

    private boolean hasLineOfSight(Location from, Location to) {
        Vector direction = to.toVector().subtract(from.toVector());
        double distance = direction.length();

        if (distance < 1.0E-6)
            return true;

        RayTraceResult result = world.rayTraceBlocks(
                from,
                direction.normalize(),
                distance,
                FluidCollisionMode.ALWAYS,
                true
        );

        return result == null || result.getHitBlock() == null;
    }

    @Override
    public void perform() {
        Location impact = new Location(world, x, y, z);
        Block origin = impact.getBlock();

        double radiusSquared = radius * radius;
        int range = (int) Math.ceil(radius) + 1;
        int size = range * 2 + 1;

        List<int[]> temporaryFires = new ArrayList<>();

        // Explosion VFX + sound
        EffectArson effect = new EffectArson();
        Vector effectDir = source == null ? null : source.getVelocity();
        effect.preMutation(this, new Tuple2<>(1.0, effectDir));

        // BFS setup
        Queue<int[]> queue = new ArrayDeque<>();
        boolean[][][] visited = new boolean[size][size][size];

        int ox = origin.getX();
        int oy = origin.getY();
        int oz = origin.getZ();

        double ix = impact.getX();
        double iy = impact.getY();
        double iz = impact.getZ();

        // Neighbor directions: NORTH, SOUTH, EAST, WEST, UP, DOWN.
        int[] dx = {0, 0, 1, -1, 0, 0};
        int[] dy = {0, 0, 0, 0, 1, -1};
        int[] dz = {-1, 1, 0, 0, 0, 0};

        // Faces used for fire attachment.
        BlockFace[] fireFaces = {
                BlockFace.NORTH,
                BlockFace.SOUTH,
                BlockFace.EAST,
                BlockFace.WEST,
                BlockFace.UP
        };

        // Seed BFS.
        if (origin.getType().isAir()) {
            visited[range][range][range] = true;
            queue.add(new int[]{ox, oy, oz});
        } else {
            // if explosion starts inside solid, check neighbouring blocks instead
            for (int i = 0; i < 6; i++) {
                int nx = ox + dx[i];
                int ny = oy + dy[i];
                int nz = oz + dz[i];

                double rx = nx + 0.5 - ix;
                double ry = ny + 0.5 - iy;
                double rz = nz + 0.5 - iz;

                if (rx * rx + ry * ry + rz * rz > radiusSquared)
                    continue;

                int vx = nx - ox + range;
                int vy = ny - oy + range;
                int vz = nz - oz + range;

                if (visited[vx][vy][vz])
                    continue;

                visited[vx][vy][vz] = true;

                if (world.getBlockAt(nx, ny, nz).getType().isAir()) {
                    queue.add(new int[]{nx, ny, nz});
                }
            }
        }

        // BFS traversal
        while (!queue.isEmpty()) {
            int[] current = queue.poll();

            int bx = current[0];
            int by = current[1];
            int bz = current[2];

            Block fireBlock = world.getBlockAt(bx, by, bz);

            if (!fireBlock.getType().isAir())
                continue;

            double rx = bx + 0.5 - ix;
            double ry = by + 0.5 - iy;
            double rz = bz + 0.5 - iz;

            // only attempt to place fire within radius
            if (rx * rx + ry * ry + rz * rz <= radiusSquared) {
                Location fireCenter = new Location(
                        world,
                        bx + 0.5,
                        by + 0.5,
                        bz + 0.5
                );

                // respect line of sight
                if (penetrate || hasLineOfSight(impact, fireCenter)) {
                    Fire fireData = (Fire) Bukkit.createBlockData(Material.FIRE);

                    boolean hasSide = false;

                    for (BlockFace face : fireFaces) {
                        boolean touching = fireBlock.getRelative(face).getType().isSolid();

                        fireData.setFace(face, touching);

                        if (touching)
                            hasSide = true;
                    }

                    if (hasSide) {
                        fireData.setAge(0);
                        fireBlock.setBlockData(fireData, false);
                        temporaryFires.add(new int[]{bx, by, bz});

                    } else if (fireBlock.getRelative(BlockFace.DOWN).getType().isSolid()) {
                        fireBlock.setType(Material.FIRE);
                    }
                }
            }

            // Explore neighbours
            for (int i = 0; i < 6; i++) {
                int nx = bx + dx[i];
                int ny = by + dy[i];
                int nz = bz + dz[i];

                int vx = nx - ox + range;
                int vy = ny - oy + range;
                int vz = nz - oz + range;

                // Stay within the cube
                if (vx < 0 || vx >= size ||
                        vy < 0 || vy >= size ||
                        vz < 0 || vz >= size)
                    continue;

                // Enforce radius
                double nxr = nx + 0.5 - ix;
                double nyr = ny + 0.5 - iy;
                double nzr = nz + 0.5 - iz;

                if (nxr * nxr + nyr * nyr + nzr * nzr > radiusSquared)
                    continue;

                if (visited[vx][vy][vz]) // check if visited
                    continue;

                visited[vx][vy][vz] = true;

                if (world.getBlockAt(nx, ny, nz).getType().isAir()) {
                    queue.add(new int[]{nx, ny, nz});
                }
            }
        }

        // set entities on fire
        for (Entity entity : world.getNearbyEntities(impact, radius, radius, radius)) {
            if (entity.isDead())
                continue;

            Location entityCenter = entity.getLocation().clone()
                    .add(0, entity.getHeight() / 2.0, 0);

            if (entityCenter.distanceSquared(impact) > radiusSquared)
                continue;

            if (!penetrate && !hasLineOfSight(impact, entityCenter))
                continue;

            entity.setFireTicks(Math.max(entity.getFireTicks(), 200));
        }

        Bukkit.getScheduler().runTaskLater(
                FortressGuns.getInstance(),
                () -> effect.postMutation(this),
                5L
        );

        // Remove temporary (wall) fires after 15 seconds (they were problematic)
        Bukkit.getScheduler().runTaskLater(
                FortressGuns.getInstance(),
                () -> {
                    for (int[] coords : temporaryFires) {
                        Block block = world.getBlockAt(
                                coords[0],
                                coords[1],
                                coords[2]
                        );

                        if (block.getType() == Material.FIRE) {
                            block.setType(Material.AIR);
                        }
                    }
                },
                20L * 15
        );
    }

    @Override
    public double getMaxDamage() {
        return 25;
    }


    @Override
    public double damageFalloff(double distanceSquared) {
        if (distanceSquared >= radius * radius) return 0;

        double max = getMaxDamage();
        if (max == 0)
            return 0;

        double scale = Math.pow(getRadius(),2) / max;
        return Math.max(0, (-1/scale * distanceSquared) + max);


        ///okay you need to get your y scaling in check.
        // the variable max is what controls this.
        //also the damage isn't consistent- especially for the ender dragon.
    }


}

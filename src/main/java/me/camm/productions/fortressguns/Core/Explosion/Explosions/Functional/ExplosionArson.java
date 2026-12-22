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

import java.util.ArrayList;
import java.util.List;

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
        int range = (int) Math.ceil(radius) + 1;
        Block origin = impact.getBlock();
        List<Block> temporaryFires = new ArrayList<>();

        // Explosion vfx + sound, mirroring the HE shell.
        EffectArson effect = new EffectArson();
        Vector effectDir = source == null ? null : source.getVelocity();
        effect.preMutation(this, new Tuple2<>(1.0, effectDir));

        for (int dx = -range; dx <= range; dx++) {
            for (int dy = -range; dy <= range; dy++) {
                for (int dz = -range; dz <= range; dz++) {
                    Block fireBlock = world.getBlockAt(
                            origin.getX() + dx,
                            origin.getY() + dy,
                            origin.getZ() + dz
                    );

                    if (!fireBlock.getType().isAir())
                        continue;

                    // Use the centre of the candidate block.
                    Location fireCenter = fireBlock.getLocation().add(0.5, 0.5, 0.5);

                    // Enforce spherical radius.
                    if (fireCenter.distanceSquared(impact) > radius * radius)
                        continue;

                    // Blocks obstruct the fire from reaching this position.
                    if (!penetrate && !hasLineOfSight(impact, fireCenter))
                        continue;

//                    if (Math.random() < 0.01) {
//                        world.spawnParticle(
//                                Particle.CAMPFIRE_COSY_SMOKE,
//                                fireCenter,
//                                1,
//                                0.15, 0.15, 0.15,
//                                0.01
//                        );
//                    }

                    if (!fireBlock.getType().isAir())
                        continue;

                    Fire fireData = (Fire) Bukkit.createBlockData(Material.FIRE);

                    BlockFace[] faces = {BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST, BlockFace.UP};

                    boolean hasSide = false;

                    for (BlockFace face : faces) {
                        boolean touching = fireBlock.getRelative(face).getType().isSolid();

                        fireData.setFace(face, touching);

                        if (touching)
                            hasSide = true;
                    }

                    if (hasSide) {
                        fireData.setAge(0);
                        fireBlock.setBlockData(fireData, false);
                        temporaryFires.add(fireBlock);
                    } else if (fireBlock.getRelative(BlockFace.DOWN).getType().isSolid()) {
                        fireBlock.setType(Material.FIRE);
                    }
                }
            }
        }
        // entity check
        for (Entity entity : world.getNearbyEntities(impact, radius, radius, radius)) {
            if (entity.isDead())
                continue;
            Location entityCenter = entity.getLocation().clone()
                    .add(0, entity.getHeight() / 2.0, 0);

            // Enforce spherical radius
            if (entityCenter.distanceSquared(impact) > radius * radius)
                continue;

            // Respect line of sight
            if (!penetrate && !hasLineOfSight(impact, entityCenter))
                continue;

            // Ignite for at least 10 seconds
            entity.setFireTicks(Math.max(entity.getFireTicks(), 200));
        }

        Bukkit.getScheduler().runTaskLater(
                FortressGuns.getInstance(),
                () -> effect.postMutation(this),
                5L
        );

        Bukkit.getScheduler().runTaskLater(
                FortressGuns.getInstance(),
                () -> {
                    for (Block block : temporaryFires) {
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

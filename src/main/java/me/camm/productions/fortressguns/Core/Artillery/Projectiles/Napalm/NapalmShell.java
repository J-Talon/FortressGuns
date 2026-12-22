package me.camm.productions.fortressguns.Core.Artillery.Projectiles.Napalm;


import me.camm.productions.fortressguns.Core.Artillery.Entities.Abstract.Artillery;
import me.camm.productions.fortressguns.Core.Artillery.Projectiles.Abstract.ProjectileExplosive;
import me.camm.productions.fortressguns.Core.Artillery.Projectiles.Abstract.ProjectileType;
import me.camm.productions.fortressguns.Core.Explosion.ExplosionFactory;
import me.camm.productions.fortressguns.Util.Config.ConfigManager;
import me.camm.productions.fortressguns.Util.Config.Wrapper.Projectile.SectionHeatMissile;
import me.camm.productions.fortressguns.Util.Config.Wrapper.Projectile.SectionShellNapalm;
import org.bukkit.entity.Entity;
import org.bukkit.World;
import net.minecraft.world.phys.Vec3D;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;


import javax.annotation.Nullable;


public class NapalmShell extends AbstractNapalm implements ProjectileType.INapalmShell, ProjectileExplosive {


    protected Artillery source;
    private World world;
    private Player shooter;
    private float radius;

    public NapalmShell(World world, double locX, double locY, double locZ, @Nullable Player shooter, Artillery source) {
        super(world, locX, locY, locZ, shooter, source);
        this.source = source;
        this.world = world;
        this.shooter = shooter;
        ConfigManager manager = ConfigManager.getInstance();
        setCritical(true);
        setStaticDefaults(manager.getShellNapalm());
    }

    private static final float DEFAULT_RADIUS = 15F;

    private void setStaticDefaults(@Nullable SectionShellNapalm shellNapalm) {
        radius = DEFAULT_RADIUS;
        if (shellNapalm == null) {return;}
        Double explosionRadius = shellNapalm.getExplosionRadius();
        if (explosionRadius == null) {return;}
        radius = explosionRadius.floatValue();
    }

    @Override
    public void tick() {
        super.tick();
    }


    // I stole this from lightshell and have no idea what it does
//    @Override
//    protected boolean a(Entity entity) {
//
//        if (!entity.isSpectator() && entity.isAlive() && !(entity.getEntityType() == EntityTypes.w)) {
//            Entity entity1 = shooter;
//            return entity1 == null || !entity1.isSameVehicle(entity);
//        } else {
//            return false;
//        }
//    }

    @Override
    public boolean onEntityHit(Entity hitEntity, Vector entityPosition) {
        explode(null);
        return false;
    }

    @Override
    public boolean onBlockHit(Vector exactHitPosition, BlockFace blockFace, Block hitBlock) {
        explode(null);
        return false;
    }


    @Override
    public void onWaterEnter() {
        Vec3D motion = getMot();
        ExplosionFactory.get().largeSplashExplosion(world, locX()-(0.25* motion.getX()), locY()-(0.25*motion.getY()), locZ()-(0.25*motion.getZ()));
        remove();
    }

    @Override
    public void remove() {
        this.die();
    }

    @Override
    public float getHitDamage() {
        return 0;
    }

    @Override
    public void inactiveTick() {
        remove();
    }

    @Override
    public float getWeight() {
        return 0.1F;
    }

    @Override
    public void explode(@Nullable Vector hit) {
        Location loc = this.getBukkitEntity().getLocation();
        ExplosionFactory.get().napalmExplosion(world, shooter, loc.getX(), loc.getY(), loc.getZ(), radius);
        remove();
    }

    @Override
    public float getExplosionPower() { // yes im scaling radius to explosionPower
        return radius;
    }
}

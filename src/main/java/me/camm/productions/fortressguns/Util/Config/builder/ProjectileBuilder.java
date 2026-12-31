package me.camm.productions.fortressguns.Util.Config.builder;

import me.camm.productions.fortressguns.Util.Config.Wrapper.Projectile.*;
import org.tomlj.TomlInvalidTypeException;
import org.tomlj.TomlParseResult;



public class ProjectileBuilder {
    
    static class FlakBuilder implements SectionBuilder<SectionFlak> {
        
        @Override
        public SectionFlak build(TomlParseResult result, String key) throws IllegalArgumentException, NullPointerException, TomlInvalidTypeException {
            Double ep = SectionBuilder.getDoubleOrInt(result, ConfigField.EP.build(key));
            Double ed = SectionBuilder.getDoubleOrInt(result, ConfigField.ED.build(key));
            Double dam = SectionBuilder.getDoubleOrInt(result, ConfigField.DAM.build(key));
            return new SectionFlak(ep, ed, dam, key);

        }
    }

    static class HeatMissileBuilder implements SectionBuilder<SectionHeatMissile> {
        @Override
        public SectionHeatMissile build(TomlParseResult result, String key) throws IllegalArgumentException, NullPointerException, TomlInvalidTypeException {
            Double ep = SectionBuilder.getDoubleOrInt(result, ConfigField.EP.build(key));
            Double ed = SectionBuilder.getDoubleOrInt(result, ConfigField.ED.build(key));
            Double orb = SectionBuilder.getDoubleOrInt(result, ConfigField.ORBIT.build(key));
            Double prox = SectionBuilder.getDoubleOrInt(result, ConfigField.PROX.build(key));
            Long fuel = result.getLong(ConfigField.FUEL.build(key));
            Double maxSpd = SectionBuilder.getDoubleOrInt(result, ConfigField.MAX_SPD.build(key));
            Double acc = SectionBuilder.getDoubleOrInt(result, ConfigField.ACC.build(key));
            Double maxAcc = SectionBuilder.getDoubleOrInt(result, ConfigField.MAX_ACC.build(key));
            return new SectionHeatMissile(ep,ed,orb,prox,fuel, maxSpd, acc,maxAcc, key);
        }
    }


    static class HMGBulletBuilder implements SectionBuilder<SectionHMGBullet> {

        @Override
        public SectionHMGBullet build(TomlParseResult result, String key) throws IllegalArgumentException, NullPointerException, TomlInvalidTypeException {
            Double weight = SectionBuilder.getDoubleOrInt(result, ConfigField.WEIGHT.build(key));
            Double dam = SectionBuilder.getDoubleOrInt(result, ConfigField.DAM.build(key));
            return new SectionHMGBullet(weight, dam, key);
        }
    }



    static class LightFlakBulletBuilder implements SectionBuilder<SectionLightFlakBullet> {

        @Override
        public SectionLightFlakBullet build(TomlParseResult result, String key) throws IllegalArgumentException, NullPointerException, TomlInvalidTypeException {
            Double weight = SectionBuilder.getDoubleOrInt(result, ConfigField.WEIGHT.build(key));
            Double dam = SectionBuilder.getDoubleOrInt(result, ConfigField.DAM.build(key));
            return new SectionLightFlakBullet(weight, dam, key);
        }
    }


    static class ShellHeBuilder implements SectionBuilder<SectionShellHE> {

        @Override
        public SectionShellHE build(TomlParseResult result, String key) throws IllegalArgumentException, NullPointerException, TomlInvalidTypeException {
            Double ep = SectionBuilder.getDoubleOrInt(result, ConfigField.EP.build(key));
            Double ed = SectionBuilder.getDoubleOrInt(result, ConfigField.ED.build(key));
            Double dam = SectionBuilder.getDoubleOrInt(result, ConfigField.DAM.build(key));
            return new SectionShellHE(ep, ed, dam, key);

        }
    }

    static class ShellSolidBuilder implements SectionBuilder<SectionShellSolid> {

        /*
        explosionDamage = 20
explosionRadius = 1
angle = 0
         */
        @Override
        public SectionShellSolid build(TomlParseResult result, String key) throws IllegalArgumentException, NullPointerException, TomlInvalidTypeException {
            Double weight = SectionBuilder.getDoubleOrInt(result, ConfigField.WEIGHT.build(key));
            Double dam = SectionBuilder.getDoubleOrInt(result, ConfigField.DAM.build(key));
            Double expDam = SectionBuilder.getDoubleOrInt(result, ConfigField.ED.build(key));
            Double expRad = SectionBuilder.getDoubleOrInt(result, ConfigField.EP.build(key));
            Double ang = SectionBuilder.getDoubleOrInt(result, ConfigField.ANGLE.build(key));
            Double pen = SectionBuilder.getDoubleOrInt(result, ConfigField.PEN.build(key));
            return new SectionShellSolid(weight, dam, expDam, expRad, ang, pen, key);

        }
    }


    static class FlareSectionBuilder implements SectionBuilder<SectionFlare> {

        public SectionFlare build(TomlParseResult result, String key) throws IllegalArgumentException, NullPointerException {
            Boolean en = result.getBoolean(ConfigField.FLARE_ENABLE.build(key));
            Double success = SectionBuilder.getDoubleOrInt(result, ConfigField.FLARE_SUCCESS.build(key));
            Double range = SectionBuilder.getDoubleOrInt(result, ConfigField.FLARE_RANGE.build(key));
            Long life = result.getLong(ConfigField.FLARE_LIFE.build(key));
            Double var = SectionBuilder.getDoubleOrInt(result, ConfigField.FLARE_VAR.build(key));
            return new SectionFlare(key, en, success, range, life, var);

        }
    }

    static class ShellNapalmBuilder implements  SectionBuilder<SectionShellNapalm> {
        @Override
        public SectionShellNapalm build(TomlParseResult result, String key) {
            Double expRad = SectionBuilder.getDoubleOrInt(result, ConfigField.EP.build(key));
            return new SectionShellNapalm(expRad, key);
        }
    }
}

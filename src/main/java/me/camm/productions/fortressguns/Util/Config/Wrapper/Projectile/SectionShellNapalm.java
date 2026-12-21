package me.camm.productions.fortressguns.Util.Config.Wrapper.Projectile;

import me.camm.productions.fortressguns.Util.Config.ConfigSection;
import me.camm.productions.fortressguns.Util.Config.builder.ConfigField;
import me.camm.productions.fortressguns.Util.Config.builder.Validator;
import org.jetbrains.annotations.NotNull;

import java.util.logging.Logger;

/*
[shellNapalm]
explosionPower = 4
explosionDamage = 25
damage = 10

 */
public class SectionShellNapalm extends ConfigSection {

    private Double explosionPower;
    public SectionShellNapalm(Double explosionPower, String key) {
        super(key);
        this.explosionPower = explosionPower;
    }

    @Override
    public boolean isValid(Logger logger) {
        try {

            new Validator<SectionShellNapalm>() {
                @Override
                public void validate(@NotNull SectionShellNapalm in) {
                    atLeast(0, explosionPower, ConfigField.EP);
                }
            }.validate(this);

        } catch (IllegalArgumentException e) {
            super.log(e.getMessage(), key, logger);
            return false;
        }
        return true;
    }

    public Double getExplosionPower() {
        return explosionPower;
    }
}

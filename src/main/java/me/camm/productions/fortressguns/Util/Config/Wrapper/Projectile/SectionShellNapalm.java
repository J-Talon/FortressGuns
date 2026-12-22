package me.camm.productions.fortressguns.Util.Config.Wrapper.Projectile;

import me.camm.productions.fortressguns.Util.Config.ConfigSection;
import me.camm.productions.fortressguns.Util.Config.builder.ConfigField;
import me.camm.productions.fortressguns.Util.Config.builder.Validator;
import org.jetbrains.annotations.NotNull;

import java.util.logging.Logger;

/*
[shellNapalm]
explosionRadius = 25

 */
public class SectionShellNapalm extends ConfigSection {

    private Double explosionRadius;
    public SectionShellNapalm(Double explosionRadius, String key) {
        super(key);
        this.explosionRadius = explosionRadius;
    }

    @Override
    public boolean isValid(Logger logger) {
        try {

            new Validator<SectionShellNapalm>() {
                @Override
                public void validate(@NotNull SectionShellNapalm in) {
                    atLeast(0, explosionRadius, ConfigField.EP);
                }
            }.validate(this);

        } catch (IllegalArgumentException e) {
            super.log(e.getMessage(), key, logger);
            return false;
        }
        return true;
    }

    public Double getExplosionRadius() {
        return explosionRadius;
    }
}

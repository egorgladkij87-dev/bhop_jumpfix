package online.beanish.bhop;

import org.bukkit.Location;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;

/**
 * Optional Residence integration implemented through reflection so BHop can
 * compile and run when Residence is not installed.
 */
final class ResidenceHook {
    private ResidenceHook() {
    }

    static ClaimRules.Rule create(Plugin residencePlugin) throws ReflectiveOperationException {
        ClassLoader loader = residencePlugin.getClass().getClassLoader();

        Class<?> residenceClass = Class.forName(
                "com.bekvon.bukkit.residence.Residence", true, loader);
        Class<?> flagPermissionsClass = Class.forName(
                "com.bekvon.bukkit.residence.protection.FlagPermissions", true, loader);

        // Register BHop's optional Residence flag, defaulting to allowed.
        flagPermissionsClass.getMethod("addFlag", String.class).invoke(null, "bhop");

        Object residence = residenceClass.getMethod("getInstance").invoke(null);
        if (residence == null) {
            throw new IllegalStateException("Residence.getInstance() returned null");
        }

        Method getResidenceManager = residenceClass.getMethod("getResidenceManager");
        Object manager = getResidenceManager.invoke(residence);
        if (manager == null) {
            throw new IllegalStateException("Residence manager is unavailable");
        }

        Class<?> managerClass = getResidenceManager.getReturnType();
        Method getByLoc = managerClass.getMethod("getByLoc", Location.class);
        Class<?> claimClass = getByLoc.getReturnType();
        Method getPermissions = claimClass.getMethod("getPermissions");
        Class<?> permissionsClass = getPermissions.getReturnType();
        Method hasFlag = permissionsClass.getMethod("has", String.class, boolean.class);

        return location -> {
            Object claim = getByLoc.invoke(manager, location);
            if (claim == null) {
                return true;
            }
            Object permissions = getPermissions.invoke(claim);
            return Boolean.TRUE.equals(hasFlag.invoke(permissions, "bhop", true));
        };
    }
}

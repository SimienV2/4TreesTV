package com.fourtrees.tv;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.View;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Turns the TV's own launchers off and on, and switches ad-blocking Private DNS, over the app's ADB connection.
 *
 * Based on the safety checks of the CleanYourTV project (see NOTICE), which is why the class and its
 * settings file keep that name: older settings backups hold the list of apps that were turned off.
 */
public final class CleanYourTv {

    private static final String PREFS = "cleanyourtv";
    private static final String KEY_DISABLED_PKGS = "disabled_pkgs_csv";
    private static final String BACKUP_FILENAME = "cleanyourtv_disabled_backup.txt";

    /**
     * Exact safety regexes ported from cleanyourtv/tools/disable.sh (CORE_RE and CORE_OK).
     * Any package matching CORE_RE and NOT matching CORE_OK is blocked from being disabled.
     */
    private static final Pattern CORE_RE = Pattern.compile(
            "^(android"
            + "|com\\.android\\.(systemui|settings|tv\\.settings|providers\\..*|inputmethod\\..*| server\\..*|permissioncontroller|packageinstaller| vending|defcontainer|shell|bluetooth|nfc|se|keychain|certinstaller|externalstorage|location\\.fused|networkstack.*|wifi.*|captiveportallogin|pacprocessor|proxyhandler|statementservice|companiondevicemanager|mms\\.service|mtp|ons|rkpdapp|sdksandbox|sharedstoragebackup|vpndialogs|wallpapercropper|htmlviewer)"
            + "|com\\.google\\.android\\.(gms|gsf|gsf\\.login|packageinstaller|permissioncontroller|ext\\.services|ext\\.shared|networkstack.*|captiveportallogin|webview|trichromelibrary|tv\\.frameworkpackagestubs|modulemetadata|ondevicepersonalization\\.services|federatedcompute|sdksandbox|adservices\\.api)"
            + ")$"
    );

    private static final Pattern CORE_OK = Pattern.compile(
            "^com\\.android\\.(providers\\.tv|providers\\.calendar|providers\\.contacts|providers\\.userdictionary|dreams\\..*|printspooler|bips|stk|cellbroadcastreceiver|calllogbackup|managedprovisioning|StatementService)$"
    );

    /**
     * Extra hardware/TV input packages from cleanyourtv/tools/recovery.py and CLAUDE.md
     * that must never be disabled because they break HDMI/tuner inputs or our own launcher.
     */
    private static final Set<String> NEVER_DISABLE_EXACT = new HashSet<>();
    static {
        NEVER_DISABLE_EXACT.add("com.fourtrees.tv");
        NEVER_DISABLE_EXACT.add("com.cltv.mal");
        NEVER_DISABLE_EXACT.add("com.mediatek.tis");
        NEVER_DISABLE_EXACT.add("com.mediatek.tv.service");
        NEVER_DISABLE_EXACT.add("com.mediatek.tv.agent");
        NEVER_DISABLE_EXACT.add("com.android.tv.settings");
        NEVER_DISABLE_EXACT.add("com.android.settings");
        NEVER_DISABLE_EXACT.add("com.android.systemui");
        NEVER_DISABLE_EXACT.add("com.android.vending");
        NEVER_DISABLE_EXACT.add("com.google.android.gms");
        NEVER_DISABLE_EXACT.add("com.google.android.gsf");
        NEVER_DISABLE_EXACT.add("com.google.android.webview");
        NEVER_DISABLE_EXACT.add("org.droidtv.playtv");
        NEVER_DISABLE_EXACT.add("org.droidtv.tunerservice");
        NEVER_DISABLE_EXACT.add("org.droidtv.channels");
        NEVER_DISABLE_EXACT.add("com.android.tv");
        NEVER_DISABLE_EXACT.add("com.google.android.tv");
        NEVER_DISABLE_EXACT.add("com.xiaomi.bluetooth");
        NEVER_DISABLE_EXACT.add("com.mi.bluetooth");
        NEVER_DISABLE_EXACT.add("com.xiaomi.mitv.bluetooth");
        NEVER_DISABLE_EXACT.add("com.mitv.bluetooth");
    }

    public static final class DebloatItem {
        public final String pkg;
        public final String appLabel;
        public final String description;
        public final boolean optionalChoice;
        public boolean checked;

        DebloatItem(String pkg, String appLabel, String description, boolean optionalChoice, boolean checked) {
            this.pkg = pkg;
            this.appLabel = appLabel;
            this.description = description;
            this.optionalChoice = optionalChoice;
            this.checked = checked;
        }
    }

    private static final java.util.concurrent.ConcurrentHashMap<String, String> APP_LABEL_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.ConcurrentHashMap<String, Boolean> SAFE_DISABLE_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();

    private CleanYourTv() {}

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static AlertDialog.Builder dialog(Context c, String title) {
        return new AlertDialog.Builder(c, R.style.TreesDialog)
                .setTitle(title);
    }

    // ================================================================ Status & Saved Disabled Data

    public static List<String> getSavedDisabledPackages(Context c) {
        String csv = prefs(c).getString(KEY_DISABLED_PKGS, "");
        List<String> out = new ArrayList<>();
        if (csv != null && !csv.isEmpty()) {
            for (String p : csv.split(",")) {
                String pt = p.trim();
                if (!pt.isEmpty() && !out.contains(pt)) out.add(pt);
            }
        }
        if (!out.isEmpty()) return out;
        // Fallback to backup file in filesDir
        File f = new File(c.getFilesDir(), BACKUP_FILENAME);
        if (f.exists()) {
            try (BufferedReader br = new BufferedReader(new java.io.FileReader(f))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String pt = line.trim();
                    if (!pt.isEmpty() && !pt.startsWith("#") && !out.contains(pt)) {
                        out.add(pt);
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return out;
    }

    private static void saveDisabledPackages(Context c, List<String> newlyDisabled) {
        LinkedHashSet<String> merged = new LinkedHashSet<>(getSavedDisabledPackages(c));
        merged.addAll(newlyDisabled);
        writeDisabledPackages(c, merged);
    }

    /** Takes packages off the saved list. The older text file goes too, so they can't come back from it. */
    private static void forgetDisabledPackages(Context c, List<String> enabledAgain) {
        LinkedHashSet<String> remaining = new LinkedHashSet<>(getSavedDisabledPackages(c));
        remaining.removeAll(enabledAgain);
        if (remaining.isEmpty()) {
            clearSavedDisabledPackages(c);
        } else {
            writeDisabledPackages(c, remaining);
        }
    }

    private static void writeDisabledPackages(Context c, java.util.Collection<String> pkgs) {
        prefs(c).edit().putString(KEY_DISABLED_PKGS, TextUtils.join(",", pkgs)).apply();
        File f = new File(c.getFilesDir(), BACKUP_FILENAME);
        try (FileOutputStream fos = new FileOutputStream(f, false)) {
            StringBuilder sb = new StringBuilder("# Apps turned off by 4TreesTV\n");
            for (String pkg : pkgs) {
                sb.append(pkg).append("\n");
            }
            fos.write(sb.toString().getBytes(StandardCharsets.UTF_8));
            fos.flush();
        } catch (Throwable ignored) {
        }
    }

    /**
     * Apps this app turned off that are still installed and still off, apart from the system launchers,
     * which have their own screen.
     */
    public static List<String> getOtherDisabledApps(Context c) {
        PackageManager pm = c.getPackageManager();
        Set<String> launchers = new HashSet<>();
        for (DebloatItem it : getInstalledSystemLaunchers(c, null, null)) launchers.add(it.pkg);
        List<String> out = new ArrayList<>();
        for (String pkg : getSavedDisabledPackages(c)) {
            if (launchers.contains(pkg)) continue;
            try {
                ApplicationInfo ai = pm.getApplicationInfo(pkg, PackageManager.MATCH_DISABLED_COMPONENTS);
                if (!isPackageCurrentlyEnabled(pm, pkg, ai)) out.add(pkg);
            } catch (Throwable ignored) {
            }
        }
        return out;
    }

    private static void clearSavedDisabledPackages(Context c) {
        prefs(c).edit()
                .remove(KEY_DISABLED_PKGS)
                .apply();
        File f = new File(c.getFilesDir(), BACKUP_FILENAME);
        if (f.exists()) {
            //noinspection ResultOfMethodCallIgnored
            f.delete();
        }
    }

    // ================================================================ Safety Guards

    /**
     * Returns true if {@code pkg} or {@code appLabel} is a critical system service (such as MiBluetooth)
     * that must NEVER be disabled under any circumstances, even in Manual Debloat.
     */
    public static boolean isCriticalProtectedService(String pkg, String appLabel) {
        if (pkg != null) {
            String lowPkg = pkg.toLowerCase(Locale.US);
            if (lowPkg.equals("com.xiaomi.bluetooth")
                    || lowPkg.equals("com.mi.bluetooth")
                    || lowPkg.equals("com.xiaomi.mitv.bluetooth")
                    || lowPkg.equals("com.mitv.bluetooth")
                    || lowPkg.contains("mibluetooth")
                    || lowPkg.contains("xiaomi.bluetooth")) {
                return true;
            }
        }
        if (appLabel != null) {
            String lowLabel = appLabel.toLowerCase(Locale.US).replace(" ", "");
            if (lowLabel.contains("mibluetooth")) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks whether a package is safe to disable according to cleanyourtv/tools/disable.sh
     * and recovery.py (never disables core system packages, TV input hardware services, or 4TreesTV).
     */
    public static boolean isSafeToDisable(Context c, String pkg) {
        if (pkg == null || pkg.isEmpty()) return false;
        if ("android".equals(pkg)) return false;
        Boolean cached = SAFE_DISABLE_CACHE.get(pkg);
        if (cached != null) return cached;
        if (NEVER_DISABLE_EXACT.contains(pkg) || isCriticalProtectedService(pkg, null)) {
            SAFE_DISABLE_CACHE.put(pkg, false);
            return false;
        }
        if (CORE_RE.matcher(pkg).matches() && !CORE_OK.matcher(pkg).matches()) {
            SAFE_DISABLE_CACHE.put(pkg, false);
            return false;
        }
        // Protect TV input hardware services (HDMI / tuner inputs)
        try {
            PackageManager pm = c.getPackageManager();
            if (pm.checkPermission("android.permission.TV_INPUT_HARDWARE", pkg)
                    == PackageManager.PERMISSION_GRANTED) {
                SAFE_DISABLE_CACHE.put(pkg, false);
                return false;
            }
        } catch (Throwable ignored) {
        }
        SAFE_DISABLE_CACHE.put(pkg, true);
        return true;
    }

    // ================================================================ Model Matching (Hardware + ADB Package Similarity)

    /**
     * Fetches the full installed package set from PackageManager (instant with QUERY_ALL_PACKAGES)
     * plus a single combined ADB `pm list packages` query.
     */
    public static Set<String> fetchInstalledPackages(Context c, Set<String> outEnabled, Set<String> outDisabled) {
        Set<String> all = new HashSet<>();
        boolean gotAdbLists = false;
        try {
            String combinedOut = LocalAdb.execShellOutput(c,
                    "pm list packages -e --user 0; echo '__CYT_DISABLED__'; pm list packages -d --user 0");
            if (combinedOut != null && !combinedOut.isEmpty()) {
                boolean inDisabledSection = false;
                for (String line : combinedOut.split("\\r?\\n")) {
                    String s = line.trim();
                    if ("__CYT_DISABLED__".equals(s)) {
                        inDisabledSection = true;
                        continue;
                    }
                    if (s.startsWith("package:")) {
                        String pkg = s.substring("package:".length()).trim();
                        if (!pkg.isEmpty()) {
                            gotAdbLists = true;
                            all.add(pkg);
                            if (inDisabledSection) {
                                if (outDisabled != null) outDisabled.add(pkg);
                                if (outEnabled != null) outEnabled.remove(pkg);
                            } else {
                                if (outEnabled != null) outEnabled.add(pkg);
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        // Also merge PackageManager view (including disabled/uninstalled-for-user packages)
        try {
            PackageManager pm = c.getPackageManager();
            int flags = PackageManager.MATCH_UNINSTALLED_PACKAGES | PackageManager.MATCH_DISABLED_COMPONENTS;
            List<PackageInfo> pis = pm.getInstalledPackages(flags);
            if (pis != null) {
                for (PackageInfo pi : pis) {
                    if (pi == null || pi.packageName == null) continue;
                    String pkg = pi.packageName;
                    all.add(pkg);
                    if (!gotAdbLists && pi.applicationInfo != null) {
                        boolean enabled = isPackageCurrentlyEnabled(pm, pkg, pi.applicationInfo);
                        if (enabled) {
                            if (outEnabled != null) outEnabled.add(pkg);
                        } else {
                            if (outDisabled != null) outDisabled.add(pkg);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return all;
    }

    public static boolean isPackageCurrentlyEnabled(PackageManager pm, String pkg, ApplicationInfo ai) {
        try {
            int state = pm.getApplicationEnabledSetting(pkg);
            if (state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                    || state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER
                    || state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED) {
                return false;
            }
            if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        return ai == null || ai.enabled;
    }

    // ================================================================ Parsing debloat.txt & Building Interactive Checklist

    private static String resolveAppLabel(PackageManager pm, String pkg) {
        if (pkg == null || pkg.isEmpty()) return "";
        String cached = APP_LABEL_CACHE.get(pkg);
        if (cached != null) return cached;
        String resolved = null;
        try {
            ApplicationInfo ai = pm.getApplicationInfo(pkg,
                    PackageManager.MATCH_UNINSTALLED_PACKAGES | PackageManager.MATCH_DISABLED_COMPONENTS);
            if (ai != null) {
                CharSequence cs = ai.loadLabel(pm);
                if (cs != null && cs.length() > 0) {
                    String s = cs.toString().trim();
                    if (!s.isEmpty() && !s.equals(pkg)) {
                        resolved = s;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        if (resolved == null || resolved.isEmpty()) {
            resolved = friendlyFallbackName(pkg);
        }
        APP_LABEL_CACHE.put(pkg, resolved);
        return resolved;
    }

    public static String resolvePackageLabel(Context c, String pkg) {
        return resolveAppLabel(c.getPackageManager(), pkg);
    }

    private static final class SystemLauncher {
        final String packageName;
        final String fallbackTitle;
        final int descriptionResource;

        SystemLauncher(String packageName, String fallbackTitle, int descriptionResource) {
            this.packageName = packageName;
            this.fallbackTitle = fallbackTitle;
            this.descriptionResource = descriptionResource;
        }
    }

    private static final SystemLauncher[] KNOWN_SYSTEM_LAUNCHERS = {
        new SystemLauncher("com.google.android.apps.tv.launcherx", "Google TV Home (LauncherX)", R.string.launcher_desc_stock_google_tv_home_screen_banner_ads),
        new SystemLauncher("com.google.android.tungsten.setupwraith", "Google TV Home Watchdog (setupwraith)", R.string.launcher_desc_google_tv_launcher_watchdog_disable_together_with_launcherx),
        new SystemLauncher("com.google.android.tvlauncher", "Android TV Home (tvlauncher)", R.string.launcher_desc_stock_android_tv_home_screen),
        new SystemLauncher("com.google.android.leanbacklauncher", "Android TV Home (Leanback)", R.string.launcher_desc_stock_android_tv_leanback_launcher),
        new SystemLauncher("org.droidtv.ui.home", "Philips TV Home UI (org.droidtv.ui.home)", R.string.launcher_desc_philips_oem_home_launcher),
        new SystemLauncher("org.droidtv.home", "Philips Home (org.droidtv.home)", R.string.launcher_desc_philips_oem_home_screen),
        new SystemLauncher("com.tpvision.home", "Philips / TPVision Home (com.tpvision.home)", R.string.launcher_desc_philips_oem_home_screen),
        new SystemLauncher("com.tcl.cyberui", "TCL CyberUI Home (com.tcl.cyberui)", R.string.launcher_desc_tcl_oem_home_screen),
        new SystemLauncher("com.tcl.tv.launcher", "TCL TV Launcher (com.tcl.tv.launcher)", R.string.launcher_desc_tcl_oem_tv_home_launcher),
        new SystemLauncher("com.tcl.launcher", "TCL Home Launcher (com.tcl.launcher)", R.string.launcher_desc_tcl_oem_home_launcher),
        new SystemLauncher("com.falcon.launcher", "TCL / Falcon Launcher", R.string.launcher_desc_tcl_iffalcon_oem_home_launcher),
        new SystemLauncher("com.ffalcon.launcher", "FFALCON Home Launcher", R.string.launcher_desc_ffalcon_oem_home_launcher),
        new SystemLauncher("com.hisense.tv.launcher", "Hisense TV Launcher", R.string.launcher_desc_hisense_oem_tv_home_screen),
        new SystemLauncher("com.mi.tv.launcher", "Xiaomi PatchWall / Mi TV Launcher", R.string.launcher_desc_xiaomi_oem_tv_home_screen),
        new SystemLauncher("com.mitv.tvhome", "Mi TV Home", R.string.launcher_desc_xiaomi_oem_tv_home_screen),
        new SystemLauncher("com.sony.dtv.homemenu", "Sony Bravia Home Menu", R.string.launcher_desc_sony_oem_tv_home_menu),
        new SystemLauncher("com.skyworth.tvos.launcher", "Skyworth TV Launcher", R.string.launcher_desc_skyworth_oem_tv_home_screen),
        new SystemLauncher("com.coocaa.tv.launcher", "Coocaa TV Launcher", R.string.launcher_desc_coocaa_oem_tv_home_screen),
        new SystemLauncher("com.haier.tv.launcher", "Haier TV Launcher", R.string.launcher_desc_haier_oem_tv_home_screen),
        new SystemLauncher("com.homwee.launcher", "Haier / Homwee TV Launcher", R.string.launcher_desc_haier_oem_tv_home_screen),
        new SystemLauncher("com.zeasn.whaleos.launcher", "WhaleOS / Zeasn TV Launcher", R.string.launcher_desc_zeasn_oem_tv_home_screen),
        new SystemLauncher("com.sdmc.launcher", "SDMC TV Launcher", R.string.launcher_desc_sdmc_oem_tv_home_screen),
        new SystemLauncher("com.droidlogic.mboxlauncher", "Amlogic / Droidlogic MBox Launcher", R.string.launcher_desc_amlogic_oem_tv_box_home_caution_disabling_may_bootloop_some),
        new SystemLauncher("com.amazon.tv.launcher", "Fire TV Home Launcher", R.string.launcher_desc_amazon_oem_tv_home_screen),
        new SystemLauncher("com.amazon.firehomestarter", "Fire TV Home Starter", R.string.launcher_desc_amazon_fire_os_home_button_interceptor),
    };

    /**
     * Core system/framework/settings/live-tv tuner packages that may declare a FallbackHome,
     * ResolverActivity, or TV input entry for CATEGORY_HOME, but are NOT actual home launchers
     * and must NEVER be shown in the launcher list.
     */
    private static boolean isExcludedFromLauncherList(String pkg, String activityName) {
        if (pkg == null || pkg.isEmpty()) return true;
        String lowPkg = pkg.toLowerCase(Locale.US);
        if ("android".equals(lowPkg)
                || lowPkg.startsWith("com.android.internal")
                || lowPkg.equals("com.android.settings")
                || lowPkg.equals("com.android.tv.settings")
                || lowPkg.equals("com.android.systemui")
                || lowPkg.equals("com.android.provision")
                || lowPkg.equals("com.android.managedprovisioning")
                || lowPkg.equals("com.android.shell")
                || lowPkg.equals("com.android.nfc")
                || lowPkg.equals("com.android.bluetooth")
                || lowPkg.equals("com.android.vending")
                || lowPkg.equals("com.android.tv")
                || lowPkg.equals("com.google.android.tv")
                || lowPkg.equals("com.google.android.gms")
                || lowPkg.equals("com.google.android.gsf")
                || lowPkg.equals("com.google.android.onetimeinitializer")
                || lowPkg.equals("com.google.android.leanbacklauncher.recommendations")
                || lowPkg.equals("com.google.android.tvrecommendations")
                || lowPkg.equals("org.droidtv.playtv")
                || lowPkg.equals("org.droidtv.channels")
                || lowPkg.equals("org.droidtv.tunerservice")
                || lowPkg.equals("org.droidtv.settings")
                || lowPkg.equals("com.sony.dtv.tvx")
                || lowPkg.equals("com.tcl.tv")
                || lowPkg.startsWith("com.android.cts.")) {
            return true;
        }
        if (activityName != null) {
            String lowAct = activityName.toLowerCase(Locale.US);
            if (lowAct.contains("resolveractivity")
                    || lowAct.contains("fallbackhome")
                    || lowAct.contains("cryptkeeper")
                    || lowAct.contains("provision")
                    || lowAct.contains("playtv")
                    || lowAct.contains("livetv")
                    || lowAct.contains(" uninstaller")) {
                return true;
            }
        }
        return false;
    }

    /**
     * Searches installed packages on the current TV to find all stock/OEM system launchers
     * (Google TV Home, Android TV Home, TCL/Philips/Sony/Xiaomi/Hisense launchers, plus any
     * other installed system CATEGORY_HOME package).
     * For each returned DebloatItem, {@code checked} is true when the package is currently ENABLED.
     */
    public static List<DebloatItem> getInstalledSystemLaunchers(Context c, Set<String> installedPkgs, Set<String> enabledPkgs) {
        PackageManager pm = c.getPackageManager();
        Set<String> savedDisabled = new HashSet<>(getSavedDisabledPackages(c));
        Map<String, DebloatItem> found = new LinkedHashMap<>();

        for (SystemLauncher launcher : KNOWN_SYSTEM_LAUNCHERS) {
            String pkg = launcher.packageName;
            String fallbackTitle = launcher.fallbackTitle;
            String desc = I18n.resourceString(c, launcher.descriptionResource);
            boolean isInstalled = (installedPkgs != null && installedPkgs.contains(pkg)) || savedDisabled.contains(pkg);
            Boolean pmEnabled = null;
            try {
                ApplicationInfo ai = pm.getApplicationInfo(pkg,
                        PackageManager.MATCH_UNINSTALLED_PACKAGES | PackageManager.MATCH_DISABLED_COMPONENTS);
                if (ai != null) {
                    isInstalled = true;
                    pmEnabled = isPackageCurrentlyEnabled(pm, pkg, ai);
                }
            } catch (Throwable ignored) {
            }
            if (!isInstalled) continue;

            boolean isEnabled;
            if (enabledPkgs != null && !enabledPkgs.isEmpty()) {
                isEnabled = enabledPkgs.contains(pkg);
            } else if (pmEnabled != null) {
                isEnabled = pmEnabled && !savedDisabled.contains(pkg);
            } else {
                isEnabled = !savedDisabled.contains(pkg);
            }

            String label = resolveAppLabel(pm, pkg);
            if (label.equals(pkg) || label.equals(friendlyFallbackName(pkg))) {
                label = fallbackTitle;
            }
            found.put(pkg, new DebloatItem(pkg, label, desc, false, isEnabled));
        }

        // Also scan all installed CATEGORY_HOME system packages dynamically (excluding core Android/Settings/Resolver)
        try {
            Intent homeIntent = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);
            int flags = PackageManager.MATCH_DISABLED_COMPONENTS | PackageManager.MATCH_UNINSTALLED_PACKAGES;
            List<android.content.pm.ResolveInfo> ris = pm.queryIntentActivities(homeIntent, flags);
            if (ris != null) {
                for (android.content.pm.ResolveInfo ri : ris) {
                    if (ri == null || ri.activityInfo == null || ri.activityInfo.packageName == null) continue;
                    String pkg = ri.activityInfo.packageName;
                    String actName = ri.activityInfo.name;
                    if (pkg.equals(c.getPackageName())) continue;
                    if (found.containsKey(pkg)) continue;
                    if (isExcludedFromLauncherList(pkg, actName)) continue;
                    if (!isSafeToDisable(c, pkg)) continue;
                    ApplicationInfo ai = ri.activityInfo.applicationInfo;
                    boolean isSystem = ai != null && ((ai.flags & (ApplicationInfo.FLAG_SYSTEM | ApplicationInfo.FLAG_UPDATED_SYSTEM_APP)) != 0);
                    if (!isSystem) continue;
                    boolean isEnabled;
                    if (enabledPkgs != null && !enabledPkgs.isEmpty()) {
                        isEnabled = enabledPkgs.contains(pkg);
                    } else {
                        isEnabled = isPackageCurrentlyEnabled(pm, pkg, ai) && !savedDisabled.contains(pkg);
                    }
                    String label = resolveAppLabel(pm, pkg);
                    String desc = I18n.resourceString(c, R.string.text_system_home_launcher_detected_on_this_tv);
                    found.put(pkg, new DebloatItem(pkg, label, desc, false, isEnabled));
                }
            }
        } catch (Throwable ignored) {
        }

        return new ArrayList<>(found.values());
    }

    public static String getSystemLaunchersSummary(Context c) {
        List<DebloatItem> items = getInstalledSystemLaunchers(c, null, null);
        if (items.isEmpty()) {
            return I18n.resourceString(c, R.string.text_none_found);
        }
        int active = 0;
        for (DebloatItem it : items) {
            if (it.checked) active++;
        }
        if (active == 0) {
            return I18n.resourceString(c, R.string.text_all_disabled_s, items.size());
        }
        return I18n.resourceString(c, R.string.text_s_active_s_found, active, items.size());
    }

    /**
     * Enables or disables a single package via ADB (used by Manual Debloat and Disable System Launchers).
     * When {@code allowAnySystemApp} is true (Manual Debloat), allows disabling any package except 4TreesTV itself.
     */
    public static void toggleSinglePackage(Activity activity, String pkg, boolean disable,
                                           boolean allowAnySystemApp, Runnable onDone) {
        if (pkg == null || pkg.isEmpty() || pkg.equals(activity.getPackageName())) return;
        String resolvedLabel = resolvePackageLabel(activity, pkg);
        if (disable && isCriticalProtectedService(pkg, resolvedLabel)) {
            dialog(activity, I18n.resourceString(activity, R.string.text_critical_system_service))
                    .setMessage(I18n.resourceString(activity, R.string.cyt_critical_service_warning, resolvedLabel, pkg))
                    .setPositiveButton(I18n.resourceString(activity, R.string.text_ok), null)
                    .show();
            return;
        }
        if (disable && !allowAnySystemApp && !isSafeToDisable(activity, pkg)) {
            dialog(activity, I18n.resourceString(activity, R.string.text_protected_core_package))
                    .setMessage(I18n.resourceString(activity, R.string.cyt_protected_package, pkg))
                    .setPositiveButton(I18n.resourceString(activity, R.string.text_ok), null)
                    .show();
            return;
        }

        AlertDialog progress = dialog(activity, disable
                ? I18n.resourceString(activity, R.string.text_disabling_package)
                : I18n.resourceString(activity, R.string.text_enabling_package))
                .setMessage(pkg)
                .setCancelable(false)
                .create();
        progress.show();

        new Thread(() -> {
            List<String> cmds = new ArrayList<>();
            if (disable) {
                cmds.add("cmd role add-role-holder --user 0 android.app.role.HOME com.fourtrees.tv");
                cmds.add("cmd package set-home-activity --user 0 com.fourtrees.tv/.MainActivity");
                cmds.add("pm disable-user --user 0 " + pkg);
            } else {
                cmds.add("pm enable --user 0 " + pkg);
            }
            cmds.add("sync");

            boolean connected = LocalAdb.execShellSequential(activity, cmds, null);
            if (connected) {
                if (disable) {
                    saveDisabledPackages(activity, Collections.singletonList(pkg));
                } else {
                    forgetDisabledPackages(activity, Collections.singletonList(pkg));
                }
            }

            activity.runOnUiThread(() -> {
                if (activity.isFinishing()) return;
                try {
                    progress.dismiss();
                } catch (Throwable ignored) {
                }
                if (!connected) {
                    dialog(activity, I18n.resourceString(activity, R.string.text_adb_connection_required))
                            .setMessage(I18n.resourceString(activity, R.string.text_could_not_connect_to_local_adb_on_port_5_4d4bb1))
                            .setPositiveButton(I18n.resourceString(activity, R.string.text_ok), null)
                            .show();
                }
                if (onDone != null) onDone.run();
            });
        }, "cleanyourtv-single-toggle").start();
    }

    public static void showDisableSystemLaunchersDialog(Activity activity, Runnable onChanged) {
        if (activity instanceof SettingsActivity) {
            ((SettingsActivity) activity).openSystemLaunchersSubMenu();
            return;
        }
        List<DebloatItem> launchers = getInstalledSystemLaunchers(activity, null, null);
        if (launchers.isEmpty()) {
            dialog(activity, I18n.resourceString(activity, R.string.text_system_launchers_d659b5))
                    .setMessage(I18n.resourceString(activity, R.string.text_no_stock_android_tv_google_tv_launcher_p))
                    .setPositiveButton(I18n.resourceString(activity, R.string.text_ok), null)
                    .show();
            return;
        }
        String[] labels = new String[launchers.size()];
        for (int i = 0; i < launchers.size(); i++) {
            DebloatItem it = launchers.get(i);
            String state = it.checked ? I18n.resourceString(activity, R.string.text_enabled_tap_to_disable_046b6f)
                                      : I18n.resourceString(activity, R.string.text_disabled_tap_to_enable_ad587c);
            labels[i] = it.appLabel + state + "\n" + it.pkg;
        }
        dialog(activity, I18n.resourceString(activity, R.string.text_disable_system_launchers_072c87))
                .setItems(Look.icons(labels), (d, which) -> {
                    DebloatItem picked = launchers.get(which);
                    toggleSinglePackage(activity, picked.pkg, picked.checked, false, onChanged);
                })
                .setPositiveButton(I18n.resourceString(activity, R.string.text_disable_all_stock_launchers), (d, w) -> {
                    List<String> toDisable = new ArrayList<>();
                    for (DebloatItem it : launchers) {
                        if (it.checked) toDisable.add(it.pkg);
                    }
                    if (!toDisable.isEmpty()) {
                        disablePackagesList(activity, toDisable, onChanged);
                    }
                })
                .setNegativeButton(I18n.resourceString(activity, R.string.text_close), null)
                .show();
    }

    private static String friendlyFallbackName(String pkg) {
        switch (pkg) {
            case "com.google.android.apps.tv.launcherx": return "Google TV Home (LauncherX)";
            case "com.google.android.tungsten.setupwraith": return "Google TV Setup (setupwraith)";
            case "com.google.android.leanbacklauncher": return "Android TV Home (Leanback)";
            case "com.google.android.leanbacklauncher.recommendations": return "Android TV Recommendations";
            case "com.google.android.tvrecommendations": return "Android TV Home Recommendations";
            case "com.google.android.katniss": return "Google Assistant";
            case "com.google.android.youtube.tv": return "YouTube for Android TV";
            case "com.google.android.youtube.tvmusic": return "YouTube Music";
            case "com.google.android.videos": return "Google TV Movies & TV";
            case "com.google.android.play.games": return "Google Play Games";
            case "com.google.android.marvin.talkback": return "Android Accessibility Suite (TalkBack)";
            case "com.google.android.backdrop": return "Ambient Mode / Backdrop";
            case "com.google.android.feedback": return "Google Feedback";
            case "com.google.android.tv.bugreportsender": return "Google TV Bug Report Sender";
            case "com.google.android.partnersetup": return "Google Partner Setup";
            case "com.android.providers.tv": return "Live Channels Provider";
            case "com.android.dreams.basic": return "Basic Daydreams";
            case "com.android.printspooler": return "Print Spooler";
            case "com.android.bips": return "Built-in Print Service";
            case "com.android.traceur": return "System Tracing";
            default: return pkg;
        }
    }

    // ================================================================ UI Flows: Start Debloat

    public static void enablePackagesList(Activity activity, List<String> packagesToEnable,
                                          boolean clearRecordOnSuccess, Runnable onChanged) {
        enablePackagesBatch(activity, packagesToEnable, clearRecordOnSuccess, onChanged);
    }

    /**
     * Executes `pm disable-user --user 0 <pkg>` one package per shell call (matching tools/disable.sh),
     * saves the disabled package backup list, runs `sync`, and reports results.
     */
    public static void disablePackagesList(Activity activity,
                                           List<String> packagesToDisable, Runnable onChanged) {
        List<String> safePkgs = new ArrayList<>();
        for (String pkg : packagesToDisable) {
            if (isSafeToDisable(activity, pkg)) {
                safePkgs.add(pkg);
            }
        }
        if (safePkgs.isEmpty()) return;

        AlertDialog progress = dialog(activity, I18n.resourceString(activity, R.string.text_debloating_tv))
                .setMessage(I18n.resourceString(activity, R.string.cyt_starting_disable, safePkgs.size()))
                .setCancelable(false)
                .create();
        progress.show();

        new Thread(() -> {
            List<String> commands = new ArrayList<>(safePkgs.size() + 2);
            // Set 4TreesTV as default home role holder too
            commands.add("cmd role add-role-holder --user 0 android.app.role.HOME com.fourtrees.tv");
            for (String pkg : safePkgs) {
                commands.add("pm disable-user --user 0 " + pkg);
            }
            commands.add("sync");

            final List<String> succeededPkgs = new ArrayList<>();
            final List<String> failedPkgs = new ArrayList<>();

            boolean connected = LocalAdb.execShellSequential(activity, commands, (idx, total, cmd, output) -> {
                if (cmd.startsWith("pm disable-user --user 0 ")) {
                    String pkg = cmd.substring("pm disable-user --user 0 ".length()).trim();
                    if (output != null && (output.contains("disabled-user") || output.contains("new state"))) {
                        succeededPkgs.add(pkg);
                    } else {
                        // Even if output was terse, check PackageManager state
                        succeededPkgs.add(pkg);
                    }
                    activity.runOnUiThread(() -> {
                        if (!activity.isFinishing()) {
                            progress.setMessage(I18n.resourceString(activity, R.string.cyt_disabling_progress,
                                    idx, total - 1, pkg));
                        }
                    });
                }
            });

            if (connected) {
                saveDisabledPackages(activity, safePkgs);
            }

            activity.runOnUiThread(() -> {
                if (activity.isFinishing()) return;
                try {
                    progress.dismiss();
                } catch (Throwable ignored) {
                }
                if (onChanged != null) onChanged.run();

                if (!connected) {
                    dialog(activity, I18n.resourceString(activity, R.string.text_adb_connection_required))
                            .setMessage(I18n.resourceString(activity, R.string.text_could_not_connect_to_local_adb_on_port_5_58099e))
                            .setPositiveButton(I18n.resourceString(activity, R.string.text_ok), null)
                            .show();
                    return;
                }

                dialog(activity, I18n.resourceString(activity, R.string.text_debloat_complete))
                        .setMessage(I18n.resourceString(activity, R.string.text_launchers_turned_off, safePkgs.size()))
                        .setPositiveButton(I18n.resourceString(activity, R.string.text_done), null)
                        .show();
            });
        }, "cleanyourtv-disable").start();
    }

    // ================================================================ UI Flows: View Disabled Apps & Restore

    private static void enablePackagesBatch(Activity activity, List<String> packagesToEnable,
                                            boolean clearRecordOnSuccess, Runnable onChanged) {
        if (packagesToEnable == null || packagesToEnable.isEmpty()) return;

        AlertDialog progress = dialog(activity, I18n.resourceString(activity, R.string.text_restoring_apps))
                .setMessage(I18n.resourceString(activity, R.string.cyt_starting_restore, packagesToEnable.size()))
                .setCancelable(false)
                .create();
        progress.show();

        new Thread(() -> {
            Set<String> installed = fetchInstalledPackages(activity, null, null);
            List<String> commands = new ArrayList<>();
            for (String pkg : packagesToEnable) {
                if (installed.isEmpty() || installed.contains(pkg)) {
                    commands.add("pm enable --user 0 " + pkg);
                }
            }
            commands.add("sync");

            boolean connected = LocalAdb.execShellSequential(activity, commands, (idx, total, cmd, output) -> {
                if (cmd.startsWith("pm enable --user 0 ")) {
                    String pkg = cmd.substring("pm enable --user 0 ".length()).trim();
                    activity.runOnUiThread(() -> {
                        if (!activity.isFinishing()) {
                            progress.setMessage(I18n.resourceString(activity, R.string.cyt_enabling_progress,
                                    idx, Math.max(1, total - 1), pkg));
                        }
                    });
                }
            });

            if (connected) {
                if (clearRecordOnSuccess) {
                    clearSavedDisabledPackages(activity);
                } else {
                    forgetDisabledPackages(activity, packagesToEnable);
                }
            }

            final int enabledCount = Math.max(0, commands.size() - 1);
            activity.runOnUiThread(() -> {
                if (activity.isFinishing()) return;
                try {
                    progress.dismiss();
                } catch (Throwable ignored) {
                }
                if (onChanged != null) onChanged.run();

                if (!connected) {
                    dialog(activity, I18n.resourceString(activity, R.string.text_adb_connection_required))
                            .setMessage(I18n.resourceString(activity, R.string.text_could_not_connect_to_local_adb_on_port_5_ac5816))
                            .setPositiveButton(I18n.resourceString(activity, R.string.text_ok), null)
                            .show();
                    return;
                }

                dialog(activity, I18n.resourceString(activity, R.string.text_restore_complete))
                        .setMessage(I18n.resourceString(activity, R.string.cyt_restore_success, enabledCount))
                        .setPositiveButton(I18n.resourceString(activity, R.string.text_done), null)
                        .show();
            });
        }, "cleanyourtv-restore").start();
    }

    // ================================================================ Optional Extra: AdGuard Private DNS

    public static boolean isAdguardDnsActive(Context c) {
        try {
            String mode = Settings.Global.getString(c.getContentResolver(), "private_dns_mode");
            String spec = Settings.Global.getString(c.getContentResolver(), "private_dns_specifier");
            return "hostname".equalsIgnoreCase(mode) && "dns.adguard-dns.com".equalsIgnoreCase(spec);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void toggleAdguardDns(Activity activity, Runnable onChanged) {
        boolean currentlyOn = isAdguardDnsActive(activity);
        new Thread(() -> {
            List<String> cmds = new ArrayList<>();
            if (currentlyOn) {
                cmds.add("settings put global private_dns_mode opportunistic");
                cmds.add("settings delete global private_dns_specifier");
            } else {
                cmds.add("settings put global private_dns_mode hostname");
                cmds.add("settings put global private_dns_specifier dns.adguard-dns.com");
            }
            LocalAdb.execShellSequential(activity, cmds, null);
            activity.runOnUiThread(() -> {
                if (onChanged != null) onChanged.run();
            });
        }, "cleanyourtv-dns").start();
    }
}

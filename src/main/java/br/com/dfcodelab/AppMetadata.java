package br.com.dfcodelab;

import java.io.InputStream;
import java.util.jar.Attributes;
import java.util.jar.Manifest;

/**
 * Versão e metadados do artefato, lidos do {@code MANIFEST.MF} no JAR empacotado.
 */
public final class AppMetadata {

    public static final String VENDOR_LINE = "Developed by DFCODELAB";

    private static final String VERSION = loadVersion();

    private AppMetadata() {}

    public static String version() {
        return VERSION;
    }

    private static String loadVersion() {
        try (InputStream in = openManifest()) {
            if (in != null) {
                Manifest manifest = new Manifest(in);
                Attributes attrs = manifest.getMainAttributes();
                String v = attrs.getValue(Attributes.Name.IMPLEMENTATION_VERSION);
                if (v != null && !v.isBlank()) {
                    return v.trim();
                }
            }
        } catch (Exception ignored) {
            // fallback below
        }
        Package p = DFCodeLabApp.class.getPackage();
        if (p != null) {
            String v = p.getImplementationVersion();
            if (v != null && !v.isBlank()) {
                return v;
            }
        }
        return "dev";
    }

    private static InputStream openManifest() {
        ClassLoader cl = DFCodeLabApp.class.getClassLoader();
        if (cl != null) {
            return cl.getResourceAsStream("META-INF/MANIFEST.MF");
        }
        return null;
    }
}

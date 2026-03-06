package nnu.wyz.geo.infrastructure.utils;

import org.geotools.coverage.grid.GridCoverage2D;
import org.geotools.coverage.grid.io.AbstractGridFormat;
import org.geotools.coverage.grid.io.GridCoverage2DReader;
import org.geotools.coverage.grid.io.GridFormatFinder;
import org.geotools.coverage.processing.Operations;
import org.geotools.geometry.Envelope2D;
import org.geotools.referencing.ReferencingFactoryFinder;
import org.geotools.util.factory.Hints;
import org.opengis.coverage.grid.GridCoverageWriter;
import org.opengis.referencing.FactoryException;
import org.opengis.referencing.crs.CRSAuthorityFactory;
import org.opengis.referencing.crs.CoordinateReferenceSystem;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * GeoTools Utility class
 * Refactored to be stateless
 */
public class GeoToolsUtil {

    public static String getTiffEpsgCode(File file) throws IOException {
        if (!file.exists()) {
            throw new IllegalArgumentException("File does not exist: " + file.getPath());
        }
        AbstractGridFormat format = GridFormatFinder.findFormat(file);
        GridCoverage2DReader reader = format.getReader(file);
        GridCoverage2D coverage;
        synchronized (reader) {
            coverage = reader.read(null);
        }
        CoordinateReferenceSystem crs = coverage.getCoordinateReferenceSystem2D();
        return extractEPSG(crs.toWKT()).get("EPSG");
    }

    public static void transformTiffCRS(File inputFile, String outputPath, String EPSGCode) throws IOException, FactoryException {
        if (!inputFile.exists()) {
            throw new IllegalArgumentException("File does not exist: " + inputFile.getPath());
        }
        AbstractGridFormat format = GridFormatFinder.findFormat(inputFile);
        GridCoverage2DReader reader = format.getReader(inputFile);
        GridCoverage2D coverage;
        synchronized (reader) {
            coverage = reader.read(null);
        }
        CoordinateReferenceSystem crs = coverage.getCoordinateReferenceSystem2D();
        Hints hints = new Hints(Hints.FORCE_LONGITUDE_FIRST_AXIS_ORDER, Boolean.TRUE);
        CRSAuthorityFactory factory = ReferencingFactoryFinder.getCRSAuthorityFactory("EPSG", hints);
        CoordinateReferenceSystem new_crs = factory.createCoordinateReferenceSystem("EPSG:" + EPSGCode);
        GridCoverage2D newCoverage2D = (GridCoverage2D) Operations.DEFAULT.resample(coverage, new_crs);
        final File writeFile = new File(outputPath);
        final GridCoverageWriter writer = format.getWriter(writeFile);
        try {
            writer.write(newCoverage2D, null);
        } catch (IOException ignored) {
        } finally {
            try {
                writer.dispose();
            } catch (Throwable ignored) {
            }
        }
    }

    public static List<Double> getTiffBbox(File file) throws IOException {
        if (!file.exists()) {
            throw new IllegalArgumentException("File does not exist: " + file.getPath());
        }
        AbstractGridFormat format = GridFormatFinder.findFormat(file);
        GridCoverage2DReader reader = format.getReader(file);
        GridCoverage2D coverage;
        synchronized (reader) {
            coverage = reader.read(null);
        }
        CoordinateReferenceSystem crs = coverage.getCoordinateReferenceSystem2D();
        Envelope2D envelope2D = coverage.getEnvelope2D();
        double maxX = envelope2D.getMaxX();
        double minX = envelope2D.getMinX();
        double maxY = envelope2D.getMaxY();
        double minY = envelope2D.getMinY();
        return Arrays.asList(minX, minY, maxX, maxY);
    }

    public static Map<String, String> extractEPSG(String crsWKTStr) {
        Map<String, String> map = new HashMap<>();
        String pattern = "AUTHORITY\\[\"(\\w+)\",\"(\\d+)\"\\]";
        Pattern regex = Pattern.compile(pattern);
        Matcher matcher = regex.matcher(crsWKTStr);
        while (matcher.find()) {
            String key = matcher.group(1);
            String value = matcher.group(2);
            map.put(key, value);
        }
        return map;
    }
}

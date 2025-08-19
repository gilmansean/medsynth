package org.medsynth.backend;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class TestUtils {

    private static String patientJson = null;
    private static String atomicBundleJson = null;
    private static String nonAtomicBundleJson = null;

    public static String getPatientHL7() {
        return """
                MSH|^~\\&|SendingSystem|SendingFacility|ReceivingSystem|ReceivingFacility|202310151020||ADT^A01|12345|P|2.6
                PID|||12345^^^http://hospital.org/mrn||Doe^John^A||19800512|M|||123 Main St^^Anytown^NY^12345^USA""";
    }

    public static String getPatientJson() {
        if (patientJson == null) {
            try {
                patientJson = loadTestFile("patient.json");
            } catch (IOException e) {
                //TODO this is a bad way to handle it but I am tired and don't care
                patientJson = "unable to load file";
            }
        }
        return patientJson;
    }

    public static String loadTestFile(String fileName) throws IOException {
        // Open the file as a stream from the classpath
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        try (InputStream inputStream = classLoader.getResourceAsStream(fileName)) {
            if (inputStream == null) {
                throw new IllegalArgumentException("File not found in resources: " + fileName);
            }

            // Read the input stream into a String
            return new Scanner(inputStream, StandardCharsets.UTF_8)
                    .useDelimiter("\\A") // Matches the whole file
                    .next();
        }
    }

    public static String getAtomicBundleJson() {
        if (atomicBundleJson == null) {
            try {
                atomicBundleJson = loadTestFile("atomicbundle.json");
            } catch (IOException e) {
                //TODO this is a bad way to handle it but I am tired and don't care
                atomicBundleJson = "unable to load file";
            }
        }
        return atomicBundleJson;
    }

    public static String getNonAtomicBundleJson() {
        if (nonAtomicBundleJson == null) {
            try {
                nonAtomicBundleJson = loadTestFile("nonatomicbundle.json");
            } catch (IOException e) {
                //TODO this is a bad way to handle it but I am tired and don't care
                nonAtomicBundleJson = "unable to load file";
            }
        }
        return nonAtomicBundleJson;
    }

    public static String getObservationHL7() {
        return """
                MSH|^~\\&|SendingSystem|SendingFacility|ReceivingSystem|ReceivingFacility|202310151030||ORU^R01|12346|P|2.6
                PID|||12345^^^http://hospital.org/mrn||Doe^John^A||19800512|M
                OBR|1|||1234^Blood Pressure^L||202310151000|202310151010
                OBX|1|NM|8480-6^Systolic Blood Pressure^LOINC|1|120|mmHg||N|||F
                OBX|2|NM|8462-4^Diastolic Blood Pressure^LOINC|1|80|mmHg||N|||F""";
    }

    public static String getEmptyBundleHL7() {
        return """
                MSH|^~\\&|SendingSystem|SendingFacility|ReceivingSystem|ReceivingFacility|202310151040||ADT^A01|12347|P|2.6""";
    }
}

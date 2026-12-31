package pt.codeforge.toolertools.zip;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BaseZipBuilderTest {

    private static final String TARGET_PATH = "src/test/resources/output/my.zip";

    @BeforeEach
    void setup() throws IOException {
        Files.deleteIfExists(Paths.get(TARGET_PATH));
    }

    @Test
    void givenNoTargetPath_testCreateZip_shouldThrowIllegalStateException() {
        BaseZipBuilder baseZipBuilder = new BaseZipBuilder();

        assertThrows(IllegalStateException.class, baseZipBuilder::createZip,
            "should throw IllegalStateException when createZip is called without setting target path");
    }

    @Test
    void givenMultipleValidFiles_testAddToZipAndCreateZip_shouldCreateZipWithAllValidFiles() {
        BaseZipBuilder zipBuilder = new BaseZipBuilder().setTargetPath(TARGET_PATH);

        File file1 = new File("src/test/resources/test_resource_1.xml");
        File file2 = new File("src/test/resources/test_resource_2.xml");

        zipBuilder.addToZip(file1);
        zipBuilder.addToZip(file2);

        assertDoesNotThrow(zipBuilder::createZip);
        assertTrue(new File(TARGET_PATH).exists(), "zip output file should exist");
    }

    @Test
    void givenNullTargetPath_testBaseZipBuilder_shouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> new BaseZipBuilder((Path) null),
            "should throw NullPointerException when Path is null");

        assertThrows(NullPointerException.class, () -> new BaseZipBuilder((String) null),
            "should throw NullPointerException when String is null");
    }

    @Test
    void givenEmptyTargetPath_testBaseZipBuilder_shouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new BaseZipBuilder(""),
            "should throw IllegalArgumentException when String is empty");

        Path emptyPath = Paths.get("");
        assertThrows(IllegalArgumentException.class, () -> new BaseZipBuilder(emptyPath),
            "should throw IllegalArgumentException when Path is empty");
    }

    @Test
    void givenSetterNullTargetPath_testBaseZipBuilder_shouldThrowNullPointerException() {
        BaseZipBuilder baseZipBuilder = new BaseZipBuilder();

        assertThrows(NullPointerException.class, () -> baseZipBuilder.setTargetPath((Path) null),
            "should throw NullPointerException when Path is null");

        assertThrows(NullPointerException.class, () -> baseZipBuilder.setTargetPath((String) null),
            "should throw NullPointerException when String is null");
    }

    @Test
    void givenSetterEmptyTargetPath_testBaseZipBuilder_shouldThrowIllegalArgumentException() {
        BaseZipBuilder baseZipBuilder = new BaseZipBuilder();

        assertThrows(IllegalArgumentException.class, () -> baseZipBuilder.setTargetPath(""),
            "should throw IllegalArgumentException when String is empty");

        Path emptyPath = Paths.get("");
        assertThrows(IllegalArgumentException.class, () -> baseZipBuilder.setTargetPath(emptyPath),
            "should throw IllegalArgumentException when Path is empty");
    }

    @Test
    void givenIncorrectPath_testCreateZip_shouldThrowZipBuilderException() {
        BaseZipBuilder baseZipBuilder = new BaseZipBuilder("src/test/resources/output");

        assertThrows(ZipBuilderException.class, baseZipBuilder::createZip);
    }

    @Test
    void givenValidPathAndNoFile_testCreateZip_shouldCreateEmptyZip() throws IOException {
        BaseZipBuilder baseZipBuilder = new BaseZipBuilder(TARGET_PATH);

        baseZipBuilder.createZip();

        assertTrue(ZipHelper.isEmptyZip(TARGET_PATH), "zip output file should be empty");
    }

    @Test
    void givenNonExistentDirAndFilesAndExistentFile_testCreateZip_shouldThrowZipBuilderExceptionAndZipFileNotExist() {
        BaseZipBuilder baseZipBuilder = new BaseZipBuilder(TARGET_PATH);
        List<File> files = Arrays.asList(
            new File("src/test/resources/iDontExist.xml"),
            new File("src/test/resources/nonExistentDir/"),
            new File("src/test/resources/test_resource_1.xml"),
            new File("src/test/resources/whatIsMy.properties")
        );

        baseZipBuilder.addAllToZip(files);

        assertThrows(ZipBuilderException.class, baseZipBuilder::createZip);
        assertFalse(new File(TARGET_PATH).exists(), "zip output file should not exist");
    }

    @Test
    void givenValidSingleFile_testAddToZipAndCreateZip_shouldCreateZipWithTheOneValidFile() {
        BaseZipBuilder zipBuilder = new BaseZipBuilder().setTargetPath(TARGET_PATH);

        File file = new File("src/test/resources/test_resource_1.xml");

        zipBuilder.addToZip(file);

        assertDoesNotThrow(zipBuilder::createZip);
        assertTrue(new File(TARGET_PATH).exists(), "zip output file should exist");
    }

    @Test
    void givenNonExistentFile_testAddToZipAndCreateZip_shouldThrowZipBuilderExceptionAndNotCreateOutputZip() {
        BaseZipBuilder zipBuilder = new BaseZipBuilder().setTargetPath(TARGET_PATH);

        File file = new File("src/test/resources/test_non_existent_resource.xml");

        zipBuilder.addToZip(file);

        assertThrows(ZipBuilderException.class, zipBuilder::createZip);
        assertFalse(new File(TARGET_PATH).exists(), "zip output file should not exist");
    }

    @Test
    void givenInvalidPaths_testAddToZip_shouldThrowZipBuilderException() {
        BaseZipBuilder zipBuilder = new BaseZipBuilder().setTargetPath(TARGET_PATH);

        assertThrows(IllegalArgumentException.class, () -> zipBuilder.addToZip(""),
            "should throw IllegalArgumentException when empty");
        assertThrows(NullPointerException.class, () -> zipBuilder.addToZip((String) null),
            "should throw NullPointerException when null");
        assertThrows(NullPointerException.class, () -> zipBuilder.addToZip((File) null),
            "should throw IllegalArgumentException when empty");
    }

    @Test
    void givenNestedDirectory_testCreateZip_shouldPreservePathsAndContents(@TempDir Path temp) throws IOException {
        Path root = Files.createDirectory(temp.resolve("reports"));
        Path nested = Files.createDirectory(root.resolve("archive"));
        Files.createDirectory(root.resolve("empty"));
        Files.write(root.resolve("data.bin"), new byte[]{1});
        Files.write(nested.resolve("data.bin"), new byte[]{2});

        Path target = temp.resolve("reports.zip");
        BaseZipBuilder builder = new BaseZipBuilder(target);
        builder.addToZip(root.toFile());
        builder.createZip();

        try (ZipFile zip = new ZipFile(target.toFile())) {
            assertEquals(5, zip.size());
            assertTrue(zip.getEntry("reports/").isDirectory());
            assertTrue(zip.getEntry("reports/archive/").isDirectory());
            assertTrue(zip.getEntry("reports/empty/").isDirectory());
            assertSingleByteEntry(zip, "reports/data.bin", 1);
            assertSingleByteEntry(zip, "reports/archive/data.bin", 2);
        }
    }

    private static void assertSingleByteEntry(ZipFile zip, String name, int expected) throws IOException {
        ZipEntry entry = zip.getEntry(name);
        assertNotNull(entry, name);
        try (InputStream input = zip.getInputStream(entry)) {
            assertEquals(expected, input.read(), name);
            assertEquals(-1, input.read(), name);
        }
    }

    @Test
    void givenMissingInput_testCreateZip_shouldPreserveExistingArchive(@TempDir Path temp) throws IOException {
        Path target = temp.resolve("backup.zip");
        BaseZipBuilder builder = new BaseZipBuilder(target);
        builder.addToZip(Files.createFile(temp.resolve("first.txt")).toFile());
        builder.createZip();
        byte[] original = Files.readAllBytes(target);

        builder.addToZip(temp.resolve("missing.txt").toString());
        assertThrows(ZipBuilderException.class, builder::createZip);
        assertArrayEquals(original, Files.readAllBytes(target));
    }
}

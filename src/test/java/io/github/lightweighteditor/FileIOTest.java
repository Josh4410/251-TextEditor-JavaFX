package io.github.lightweighteditor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Test Class for fileIO class. Tests that the methods to read and write plain text (including source)
 * code is functional. Covers edige cases like unicode text (emojis, accents), and source code with tabs.
 * PLEASE DO NOT EDIT test files (eg adding extra spaces etc) as it will cause tests to fail (unless you
 * manually change the Strings that are used for comparision in the class).
 */

public class FileIOTest {

    @TempDir
    public static  Path tempDir; //used for writing to file tests.

    // Strings that are used for tests.

    private static final String nonStandardString =  """
Hello. This is a test to test whether the file IO can read non standard unicode texts.
This includes emojis and accents. 
The 🐶 tried to 🍽️ the 🐱!
Test accents:
JavaFX ist äußerst umständlich zu verwenden und ziemlich ätzend.
""";

    private static final String standardString = """
Hello World!
This is just testing standard text input from a standard text file.
Even though this is a .txt file although the program should be able to be able
to read sourcecode files as well.
""";

    private static final String code = """
#include <iostream>
#include <cstdlib>

// This program uses tabs to indent than spaces!


int main(){
\tstd::cout << "Hello World\\n";

\treturn 0;

}
""";

    // tests standard text file. No accents/emojis etc
    @Test
    public void testSimpleTextFileInput() throws Exception {
        FileIO fileIO = new FileIO();
        Path temp = Files.createTempFile("textfile_", ".txt");
        InputStream in = getClass().getResourceAsStream("/textfile_.txt");
        assertNotNull(in);
        Files.copy(in, temp, StandardCopyOption.REPLACE_EXISTING);
        String input = fileIO.openTextOrSourceCode(temp.toFile());
        assertEquals(standardString, input);
    }

    // tests file with emojis or accents can be read without the program crashing.
    // note RSyntaxArea is not able to render emojis although the program should still be able to read
    // text (or source code) files without crashing.
    @Test
    public void testNonStandardTextFileInput() throws Exception {
        FileIO fileIO = new FileIO();
        Path temp = Files.createTempFile("nonstandard", "txt");
        InputStream inputStream = getClass().getResourceAsStream("/nonstandard.txt");
        Files.copy(inputStream, temp, StandardCopyOption.REPLACE_EXISTING);
        assertNotNull(inputStream, "inputStream is null");
        String input = fileIO.openTextOrSourceCode(temp.toFile());
        assertEquals(nonStandardString, input);
    }

    //tests empty file
    @Test
    public void testEmptyTextFileInput() throws Exception {
        FileIO fileIO = new FileIO();
        InputStream inputStream = getClass().getResourceAsStream("/empty.txt");
        Path temp = Files.createTempFile("empty", ".txt");
        Files.copy(inputStream, temp, StandardCopyOption.REPLACE_EXISTING);
        String input = fileIO.openTextOrSourceCode(temp.toFile());
        assertEquals("",input);
    }

    // tests able to read source code with tabs properly (rather than converting to new spaces)
    @Test
    public void testSourceCodeFileInput() throws Exception {
        FileIO fileIO = new FileIO();
        Path temp = Files.createTempFile("test", ".cpp");
        InputStream inputStream = getClass().getResourceAsStream("/test.cpp");
        assertNotNull(inputStream, "InputStream is null");
        Files.copy(inputStream, temp, StandardCopyOption.REPLACE_EXISTING);
        String input = fileIO.openTextOrSourceCode(temp.toFile());
        assertEquals(code, input);
    }

    // Tests ability for saveToFile to write simple test to a file
    @Test
    public void testWriteSimpleText() throws Exception {
        Path output = tempDir.resolve("output.txt");
        FileIO fileIO = new FileIO();
        fileIO.saveToFile(output.toFile(), standardString);
        // using indepedent method rather than existing FileIO read file method as wanting to test saving only.
        String input = Files.readString(output, StandardCharsets.UTF_8);
        assertEquals(standardString, input);
    }

    //Tests saveToFile method can write more complex unicode text to a file
    @Test
    public void testWriteNonStandardText() throws Exception {
        Path output = tempDir.resolve("output2.txt");
        FileIO fileIO = new FileIO();
        fileIO.saveToFile(output.toFile(), nonStandardString);
        String input = Files.readString(output, StandardCharsets.UTF_8);
        assertEquals(nonStandardString, input);
    }

    //Tests that saveToFile method writes and formats source code properly.
    @Test
    public void testWriteSourceCode() throws Exception {
        Path output = tempDir.resolve("output3.cpp");
        FileIO fileIO = new FileIO();
        fileIO.saveToFile(output.toFile(), code);
        String input = Files.readString(output, StandardCharsets.UTF_8);
        assertEquals(code, input);
    }

    //Tests that the saveToFile method will successfully overwrite a text file rather than append (desired function)
    @Test
    public void testOverWriteSimpleText() throws Exception {
        Path output = tempDir.resolve("output4.txt");
        Files.writeString(output, "Hello World!");
        FileIO fileIO = new FileIO();
        fileIO.saveToFile(output.toFile(), standardString);
        String input = Files.readString(output, StandardCharsets.UTF_8);
        assertEquals(standardString, input);
    }

    //Tests that saveToFile will correctly save empty string.
    @Test
    public void testWriteEmptyText() throws Exception {
        Path output = tempDir.resolve("output5.txt");;
        FileIO fileIO = new FileIO();
        fileIO.saveToFile(output.toFile(), "");
        String input = Files.readString(output, StandardCharsets.UTF_8);
        assertEquals("",input);


    }


}

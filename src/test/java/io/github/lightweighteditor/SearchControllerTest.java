package io.github.lightweighteditor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import static org.junit.jupiter.api.Assertions.*;

public class SearchControllerTest {
    
    private TestableSearchController testableController;
    private RSyntaxTextArea textArea;
    
    //search controller only no javafx components
    static class TestableSearchController {
        private RSyntaxTextArea textArea;
        private String currentSearchTerm = "";
        private int lastFoundIndex = -1;
        
        public TestableSearchController(RSyntaxTextArea textArea) {
            this.textArea = textArea;
        }
        
        // search method
        public int findText(String text, String searchTerm, int startPos, boolean caseSensitive) {
            if (searchTerm == null || searchTerm.isEmpty()) return -1;
            if (text == null || text.isEmpty()) return -1;
            
            String searchIn = caseSensitive ? text : text.toLowerCase();
            String searchFor = caseSensitive ? searchTerm : searchTerm.toLowerCase();
            return searchIn.indexOf(searchFor, startPos);
        }
        
        // Find next occurrence
        public int findNext(String searchTerm, boolean caseSensitive) {
            String text = textArea.getText();
            int startPos = lastFoundIndex + 1;
            
            if (startPos >= text.length()) {
                startPos = 0; // Wrap around
            }
            
            int found = findText(text, searchTerm, startPos, caseSensitive);
            
            // If not found from current position, try from beginning
            if (found == -1 && startPos > 0) {
                found = findText(text, searchTerm, 0, caseSensitive);
            }
            
            if (found != -1) {
                lastFoundIndex = found;
            }
            
            return found;
        }
//Getter/setter methods        
        public RSyntaxTextArea getTextArea() {
            return textArea;
        }
        
        public void setCurrentSearchTerm(String term) {
            this.currentSearchTerm = term;
        }
        
        public String getCurrentSearchTerm() {
            return currentSearchTerm;
        }
        
        public void setLastFoundIndex(int index) {
            this.lastFoundIndex = index;
        }
        
        public int getLastFoundIndex() {
            return lastFoundIndex;
        }
        
        public void resetSearch() {
            this.lastFoundIndex = -1;
        }
    }
//setup for testing    
    @BeforeEach
    void setUp() {
        //create just the text area
        textArea = new RSyntaxTextArea();
        testableController = new TestableSearchController(textArea);
    }
//Tests!    
    @Test
    void testControllerCreation() {
        assertNotNull(testableController); // Checl TestableSearchController(textArea); is not null
    }
//Find text basic valid search where 
//search term IN text field     
    @Test
    void testFindTextBasic() {
        String text = "Basic text search for Vader";
        int result = testableController.findText(text, "vader", 0, false);
        assertEquals(22, result);
    }
//Find text basic invalid search
//search term NOT IN text field       
    @Test
    void testFindTextNotFound() {
        String text = "Basic text search for Vader";
        int result = testableController.findText(text, "Darth", 0, false);
        assertEquals(-1, result);
    }
//Case Sensitive invalid search
//search term NOT IN text field (v != V)     
    @Test
    void testFindTextCaseSensitive() {
        String text = "Basic text search for Vader";
        int result = testableController.findText(text, "vader", 0, true); //set case to true
        assertEquals(-1, result); // Should not find due to case
    }
//Case Sensitive valid search
//search term IN text field (v != V but caseSensitive = False)     
    @Test
    void testFindTextCaseInsensitive() {
        String text = "Basic text search for Vader";
        int result = testableController.findText(text, "vader", 0, false);
        assertEquals(22, result); // Should find despite case difference
    }
//Find twice valid search
//search term IN text field twice    
    @Test
    void testFindTextFromPosition() {
        String text = "Darth Vader, Darth Vader, Darth Vader";
        int first = testableController.findText(text, "vader", 0, false);
        assertEquals(6, first);
        
        int second = testableController.findText(text, "vader", first + 1, false);
        assertEquals(19, second);

        //should include a 3rd where assersEquals(-1);
    }
//When search term is nothing return -1     
    @Test
    void testEmptySearchTerm() {
        String text = "Anakin Skywalker";
        int result = testableController.findText(text, "", 0, false);
        assertEquals(-1, result); // return nothing since search term is empty
    }
//update search term = text field, Getter/Setter    
    @Test
    void testSearchTermState() {
        testableController.setCurrentSearchTerm("Skywalker");
        assertEquals("Skywalker", testableController.getCurrentSearchTerm()); //
    }    
    @Test
    void testLastFoundIndexState() {
        testableController.setLastFoundIndex(42);
        assertEquals(42, testableController.getLastFoundIndex());
    }
//Testing Find Next x3, with one case sensitive search    
    @Test
    void testFindNextWithTextArea() {
        textArea.setText("Darth Vader is Anakin Skywalker, Darth Vader is Anakin Skywalker, Darth Vader");
        testableController.resetSearch();
        
        int first = testableController.findNext("Darth", false);
        assertEquals(0, first);
        
        int second = testableController.findNext("Darth", true);
        assertEquals(33, second);
        
        int third = testableController.findNext("Darth", false);
        assertEquals(66, third);
    }
//Testing when search is reset, lastFoundIndex is also reset    
    @Test
    void testResetSearch() {
        testableController.setLastFoundIndex(10);
        testableController.resetSearch();
        assertEquals(-1, testableController.getLastFoundIndex());
    }
}
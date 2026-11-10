package io.github.lightweighteditor;


import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rsyntaxtextarea.SyntaxConstants;
import org.yaml.snakeyaml.Yaml;

import javax.swing.*;
import java.awt.Font;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Map;

/***
 * Holds all UI based configuration details for the MainWindow (namely the RSyntaxArea).
 * Responsible for reading .yaml files containing UI information.

 */
public class Configurations {
    private int fontSize;
    private Font font;
    private String backgroundColor;
    private String foregroundColor;
    private boolean enableHighLightCurrentLine;
    private String HighLightColour;
    private String caretColour;
    private String syntaxStyle;

    //Configurations constructor using hard coded values
    public Configurations(int fontSize, String fontFamily, String backGroundColor, String foregroundColor,
                          boolean enableHighLightCurrentLine, String HighLightColour,
                          String caretColour) {
        this.fontSize = fontSize;
        this.font = new Font(fontFamily, Font.PLAIN, fontSize);
        this.backgroundColor = backGroundColor;
        this.foregroundColor = foregroundColor;
        this.enableHighLightCurrentLine = enableHighLightCurrentLine;
        this.HighLightColour = HighLightColour;
        this.caretColour = caretColour;
        this.syntaxStyle = SyntaxConstants.SYNTAX_STYLE_NONE;
    }

    //Configurations object constructor using configuration yaml file. Throws Exception if file not
    // able to be successfully opened or read.
    public Configurations() throws FileNotFoundException {
        readConfig("config.yml");
    }


    /***
     * Reads yaml file to get configuration settings.
     * @param filename
     * @throws FileNotFoundException
     */

    public void readConfig(String filename) throws FileNotFoundException {
        InputStream in = Configurations.class.getClassLoader().getResourceAsStream(filename);
        if (in == null) {
            throw new FileNotFoundException("Configuration/Theme file not found");
        }
        Yaml yaml = new Yaml();
        Map<String, Object> data = yaml.load(in);

        if (data == null) {
            throw new FileNotFoundException("Configuration file unreadable or empty");
        }

        this.fontSize = ((Number) data.get("fontSize")).intValue();
        this.font = new Font((String) data.get("fontFamily"), Font.PLAIN, fontSize);
        this.backgroundColor = (String) data.get("backgroundColour");
        this.foregroundColor = (String) data.get("foregroundColour");
        this.enableHighLightCurrentLine = (Boolean) data.get("enableHighLightCurrentLine");
        this.HighLightColour = (String) data.get("HighLightColour");
        this.caretColour = (String) data.get("caretColour");
    }


    /**
     * Applies configuration settings to the RSyntaxArea.
     * Runs on the swing EDT
     * @param textArea
     */

    public void setConfigurations(RSyntaxTextArea textArea) {
        SwingUtilities.invokeLater(() -> { // must run on swing EDT
            textArea.setCodeFoldingEnabled(true);
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);

            try {

                textArea.setBackground(java.awt.Color.decode(backgroundColor));
                textArea.setForeground(java.awt.Color.decode(foregroundColor));
                textArea.setHighlightCurrentLine(enableHighLightCurrentLine);
                textArea.setCurrentLineHighlightColor(java.awt.Color.decode(HighLightColour));
                textArea.setCaretColor(java.awt.Color.decode(caretColour));

              /*
              * Needed to add try/catch block as when new windows are open getGraphics2D() was returning
              * null causing error.  If window isn't shown prior to setFont being applied exception
              * will be thrown.
              * */
                try {
                    textArea.setFont(font);
                    textArea.revalidate();
                    textArea.repaint();
                } catch (Exception e) {
                    // ignore - safe to do so/will not cause errors with program.
                }

            } catch (Exception e) {
                // if there is any issues in the selected or default config yaml file revert to defaults
                // this prevents the programming crashing due to invalid data, missing files or file corruption
                // only needed when user trys to change theme - as defaults hard coded in MainWindows
                // createAndSetSwingContent method if initial yaml/config file fails to load.
                System.err.println(e.getMessage());
                System.err.println("Invalid configurations, revert to default ");
                textArea.setFont(new java.awt.Font("Consolas", Font.PLAIN, fontSize));
                textArea.setBackground(java.awt.Color.decode("#FAFAFA"));
                textArea.setForeground(java.awt.Color.decode("#2E2E2E"));
                textArea.setHighlightCurrentLine(true);
                textArea.setCurrentLineHighlightColor(java.awt.Color.decode("#E6F2FA"));
                textArea.setCaretColor(java.awt.Color.decode("#007ACC"));

            }
        });

    }


}

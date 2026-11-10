package io.github.lightweighteditor;

import org.fife.ui.rsyntaxtextarea.SyntaxConstants;

import java.io.File;

/***
 * Class is responsible for storing all the RSyntaxArea rules for different file types.
 */
public class SyntaxHighlight {

    public static String syntaxConstant(File file) {
        String path = file.getAbsolutePath();
        String syntaxConst = null;
        if (path.endsWith(".java")) {
            syntaxConst = SyntaxConstants.SYNTAX_STYLE_JAVA;
        } else if (path.endsWith(".css")) {
            syntaxConst = SyntaxConstants.SYNTAX_STYLE_CSS;
        } else if (path.endsWith(".js")) {
            syntaxConst = SyntaxConstants.SYNTAX_STYLE_JAVASCRIPT;
        } else  if (path.endsWith(".html")) {
            syntaxConst = SyntaxConstants.SYNTAX_STYLE_HTML;
        } else if (path.endsWith(".cpp")) {
            syntaxConst = SyntaxConstants.SYNTAX_STYLE_CPLUSPLUS;
        }else if (path.endsWith(".c")){
            syntaxConst = SyntaxConstants.SYNTAX_STYLE_C;
        } else if (path.endsWith(".py")) {
            syntaxConst = SyntaxConstants.SYNTAX_STYLE_PYTHON;
        } else if (path.endsWith(".xml")) {
            syntaxConst = SyntaxConstants.SYNTAX_STYLE_XML;
        } else if (path.endsWith(".md")) {
            syntaxConst = SyntaxConstants.SYNTAX_STYLE_MARKDOWN;
        } else if (path.endsWith(".cs")) {
            syntaxConst = SyntaxConstants.SYNTAX_STYLE_CSHARP;
        } else if (path.endsWith(".yml") || path.endsWith(".yaml")) {
            syntaxConst = SyntaxConstants.SYNTAX_STYLE_YAML;
        } else if (path.endsWith(".h")) {
            syntaxConst = SyntaxConstants.SYNTAX_STYLE_C;
        } else if (path.endsWith(".hpp")) {
            syntaxConst = SyntaxConstants.SYNTAX_STYLE_CPLUSPLUS;
        } else if (path.endsWith(".rs")) {
            syntaxConst = SyntaxConstants.SYNTAX_STYLE_RUST;
        }
        else {
            syntaxConst = SyntaxConstants.SYNTAX_STYLE_NONE;
        }

        return syntaxConst;
    }

}

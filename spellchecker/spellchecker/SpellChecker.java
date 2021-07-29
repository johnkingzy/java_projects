/**
 * 
 */
package spellchecker;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.*;

import javax.swing.JFileChooser;

/**
 * @author Kingsley Solomon
 *
 */
public class SpellChecker {
	
	static HashSet<String> wordList = new HashSet();

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		saveWordList();
		File selectedFile = getInputFileNameFromUser();
		checkDictionary(selectedFile);
//	    Iterator<String> i = wordList.iterator();
//	    while (i.hasNext()) {
//	      System.out.println(i.next());
//	    }
	}
	
	
	static void saveWordList() {
	    File f = new File("words.txt");
	    try (Scanner sc = new Scanner(f)) {
            while (sc.hasNext()) {
                String tk = sc.nextLine();
                if (!wordList.contains(tk))
       	         wordList.add(tk.toLowerCase());
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
	  }
	
	static void checkDictionary(File selectedFile)
	{
		try (Scanner sc = new Scanner(selectedFile)) {
            while (sc.hasNext()) {
                String tk = sc.nextLine();
                if (!wordList.contains(tk.toLowerCase()))
       	         System.out.println(tk.toLowerCase());
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
	}
	
	 /**
     * Lets the user select an input file using a standard file
     * selection dialog box.  If the user cancels the dialog
     * without selecting a file, the return value is null.
     */
    static File getInputFileNameFromUser() {
       JFileChooser fileDialog = new JFileChooser();
       fileDialog.setDialogTitle("Select File for Input");
       int option = fileDialog.showOpenDialog(null);
       if (option != JFileChooser.APPROVE_OPTION)
          return null;
       else
          return fileDialog.getSelectedFile();
    }

}

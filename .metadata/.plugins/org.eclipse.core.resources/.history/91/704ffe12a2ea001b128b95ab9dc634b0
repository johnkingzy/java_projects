import java.io.File;
import java.util.*;

public class SpellChecker {

  static HashSet<String> wordList = new HashSet();

  public static void main(String[] args) {
    saveWordList();
    Iterator<String> i = wordList.iterator();
    while (i.hasNext()) {
      System.out.println(i.next());
    }
  }

  static void saveWordList() {
    String userDirectory = System.getProperty("user.dir");
    // Scanner filein = new Scanner(f);
    try {
      File f = new File("words.txt")
      System.out.println(f);
  } catch (IOException e) {
      e.printStackTrace();
  }
    // while (filein.hasNext()) {
    //   String tk = filein.next();
    //   if (!wordList.contains(tk))
    //     wordList.add(tk);
    // }
  }
}

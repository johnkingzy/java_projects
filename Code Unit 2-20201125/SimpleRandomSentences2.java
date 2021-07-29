public class SimpleRandomSentences2 {

   static final String[] conjunction = { "and", "or", "but", "because" };
   static final String[] proper_noun = { "Fred", "Jane", "Richard Nixon", "Miss America" };
   static final String[] common_noun = { "man", "woman", "fish", "elephant", "unicorn" };
   static final String[] determiner = { "a", "the", "every", "some" };
   static final String[] adjective = { "big", "tiny", "pretty", "bald" };
   static final String[] intransitive_verb = { "runs", "jumps", "talks", "sleep" };
   static final String[] transitive_verb = { "loves", "hates", "sees", "knows", "looks for", "finds" };

   public static void main(String[] args) {
      while (true) {
         System.out.println(randomSentence());
         System.out.println(".\n\n");
         try {
            Thread.sleep(3000);
         } catch (InterruptedException e) {
         }
      }
   }

   static String randomSentence() {
      String simpleSentence = "";
      simpleSentence += randomSimpleSentence();
      if (Math.random() > 0.5) {
         simpleSentence += " " + randomItem(conjunction) + " ";
         simpleSentence += randomSentence();
      }
      return simpleSentence;
   }

   static String randomSimpleSentence() {
      return randomNounPhrase() + " " + randomVerbPhrase();
   }

   static String randomNounPhrase() {
      String nounPhrase = "";
      if (Math.random() < 0.5) {
         nounPhrase += randomItem(proper_noun);
      } else {
         nounPhrase += randomItem(determiner);
      }

      if (Math.random() > 0.5) {
         nounPhrase += " " + randomItem(adjective);
      }

      nounPhrase += " " + randomItem(common_noun);

      if (Math.random() > 0.5) {
         nounPhrase += " " + "who " + randomVerbPhrase();
      }
      return nounPhrase;
   }

   static String randomVerbPhrase() {
      String verbPhrase = "";
      Double randNo = Math.random();
      if (randNo < 0.2) {
         verbPhrase += randomItem(intransitive_verb);
      } else if (randNo < 0.5) {
         verbPhrase += randomItem(transitive_verb) + " " + randomNounPhrase();
      } else if (randNo < 0.75) {
         verbPhrase += "is " + randomItem(adjective);
      } else if (randNo < 1.0) {
         verbPhrase += "believes that " + randomSimpleSentence();
      }
      return verbPhrase;
   }

   static String randomItem(String[] listOfStrings) {
      int randomNo = (int) (Math.random() * listOfStrings.length);
      return listOfStrings[randomNo];
   }

}
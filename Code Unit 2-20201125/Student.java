class Students { public void talk(){} }
public class Student{
          public static void main(String args[]){
                    Students t = null;
                    try {
                           t.talk();
                           } catch(NullPointerException e){
                                   System.out.print("There is a NullPointerException. ");
                           } catch(Exception e){
                                   System.out.print("There is an Exception. ");
                           }
                           System.out.print("Everything ran fine. ");
          }
}


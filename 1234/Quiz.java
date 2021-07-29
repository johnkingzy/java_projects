class Quiz {

  public static Double findSquareRoot(Double number) {
    return Math.sqrt(number);
  }

  public static void main(String[] args) {
    double value = 144;
    double result = findSquareRoot(value);
    System.out.println(result);
  }
}